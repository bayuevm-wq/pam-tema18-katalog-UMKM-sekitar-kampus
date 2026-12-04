package id.ac.itera.katalogumkm.ai

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.timeout
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json

const val GEMINI_BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models"
const val GEMINI_MODEL = "gemini-flash-latest"
const val URL_GEMINI = "$GEMINI_BASE_URL/$GEMINI_MODEL:generateContent"

class AsistenGemini(
    private val client: HttpClient,     // client yang sama dengan ProdukApi
    private val kunci: String           // dari BuildConfig, diberikan lewat constructor
) : AsistenProduk {

    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun sarankan(kebutuhan: String): Result<SaranProduk> = try {
        val jawab: GeminiResponse = client.post(URL_GEMINI) {
            parameter("key", kunci)
            contentType(ContentType.Application.Json)
            setBody(permintaan(susunPrompt(kebutuhan)))
            timeout { requestTimeoutMillis = 20_000 }
        }.body()

        // Amplop luar: candidates -> content -> parts -> text
        val teks = jawab.candidates?.firstOrNull()
            ?.content?.parts?.firstNotNullOfOrNull { it.text }
            ?: error("Gemini tidak memberi jawaban")

        // Amplop dalam: teks JSON -> SaranProduk
        Result.success(json.decodeFromString<SaranProduk>(teks))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        // Catat JENIS error saja agar API key di URL tidak ikut tercetak ke Logcat
        println("[Asisten] gagal: ${e::class.simpleName}")
        Result.failure(e)
    }
}