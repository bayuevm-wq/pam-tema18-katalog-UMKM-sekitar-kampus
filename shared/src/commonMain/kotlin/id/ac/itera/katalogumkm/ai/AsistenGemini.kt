package id.ac.itera.katalogumkm.ai

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.ResponseException
import io.ktor.client.plugins.timeout
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.serialization.json.Json

const val GEMINI_BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models"
// gemini-flash-latest sering 503 (server penuh), jadi dipakai versi lite
const val GEMINI_MODEL = "gemini-flash-lite-latest"
const val URL_GEMINI = "$GEMINI_BASE_URL/$GEMINI_MODEL:generateContent"

class AsistenGemini(
    private val client: HttpClient,     // client yang sama dengan ProdukApi
    private val kunci: String           // dari BuildConfig, diberikan lewat constructor
) : AsistenProduk {

    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun sarankan(kebutuhan: String): Result<SaranProduk> = try {
        val jawab = kirimDenganUlang(kebutuhan)

        // Amplop luar: candidates -> content -> parts -> text
        val teks = jawab.candidates?.firstOrNull()
            ?.content?.parts?.firstNotNullOfOrNull { it.text }
            ?: error("Gemini tidak memberi jawaban")

        // Amplop dalam: teks JSON -> SaranProduk
        Result.success(json.decodeFromString<SaranProduk>(teks))
    } catch (e: CancellationException) {
        throw e                                          // pembatalan jangan ditelan
    } catch (e: Exception) {
        // Catat JENIS error dan KODE STATUS saja, jangan e.message
        val status = (e as? ResponseException)?.response?.status
        println("[Asisten] gagal: ${e::class.simpleName} status=$status")
        Result.failure(e)
    }

    // Server penuh (503) atau terlalu banyak permintaan (429) biasanya sementara.
    // Coba lagi maksimal 3 kali, dengan jeda 2 lalu 4 detik.
    private suspend fun kirimDenganUlang(kebutuhan: String): GeminiResponse {
        var jeda = 2_000L
        repeat(2) { percobaan ->
            try {
                return kirim(kebutuhan)
            } catch (e: ResponseException) {
                val kode = e.response.status.value
                if (kode != 503 && kode != 429) throw e  // error lain tidak diulang
                println("[Asisten] status=$kode, coba lagi ke-${percobaan + 2} dalam ${jeda / 1000} detik")
                delay(jeda)
                jeda *= 2
            }
        }
        return kirim(kebutuhan)                          // percobaan terakhir, gagal = dilempar
    }

    private suspend fun kirim(kebutuhan: String): GeminiResponse =
        client.post(URL_GEMINI) {
            // Kunci lewat header, bukan ?key= di URL, supaya tidak ikut tercatat
            header("x-goog-api-key", kunci)
            contentType(ContentType.Application.Json)
            setBody(permintaan(susunPrompt(kebutuhan)))
            timeout { requestTimeoutMillis = 20_000 }   // model butuh waktu, lebih longgar dari API biasa
        }.body()
}