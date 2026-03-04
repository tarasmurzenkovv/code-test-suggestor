import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.json

class GeminiExecutor(val model: String, val apiKey: String): AutoCloseable {
    private val client = HttpClient(CIO) {
        install(ContentNegotiation) {
            json()
        }
    }

    suspend fun call(prompt: String): String {
        val response = client.post("https://gemini.googleapis.com/v1alpha/generate") {
            contentType(ContentType.Application.Json)
            setBody(
                mapOf(
                    "model" to model,
                    "prompt" to prompt,
                    "maxOutputTokens" to 1000
                )
            )
            headers { append("Authorization", "Bearer $apiKey") }
        }
        return response.body<String>()
    }

    override fun close() {
        client.close()
    }
}