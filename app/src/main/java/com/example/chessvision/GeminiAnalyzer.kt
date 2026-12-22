package com.example.chessvision

import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

object GeminiAnalyzer {

    private const val MODEL = "gemini-3.5-flash-lite"

    fun analyzeChessScreenshot(imageFile: File): String {
        var connection: HttpURLConnection? = null

        try {
            val apiKey = BuildConfig.GEMINI_API_KEY

            if (apiKey.isBlank()) {
                return "Хато: GEMINI_API_KEY ёфт нашуд."
            }

            if (!imageFile.exists()) {
                return "Хато: Скриншот ёфт нашуд."
            }

            val imageBytes = imageFile.readBytes()
            val encodedImage = Base64.encodeToString(
                imageBytes,
                Base64.NO_WRAP
            )

            val prompt = """
    Ту муҳаррики касбии таҳлили шоҳмот ҳастӣ.

    Скриншоти тахтаро таҳлил кун ва беҳтарин ҳаракатро муайян намо.

    ҚОИДАҲО:
    - Танҳо беҳтарин ҳаракати қонунӣ пешниҳод кун.
    - Ҳаракатро бо аломати SAN навис.
    - Агар имкон бошад, ҳаракати ҷавобии рақибро низ нишон деҳ.
    - Шарҳи дароз нанавис.
    - Салом, муқаддима ва гапҳои беҳуда нанавис.
    - Агар мавқеъ норавшан бошад, тахмин накун.

    ФОРМАТИ ҶАВОБ:

    БЕҲТАРИН ҲАРАКАТ: [ҳаракат]

    ҶАВОБИ ЭҲТИМОЛИИ РАҚИБ: [ҳаракат]

    БАҲО: [афзалият ё баробарӣ]

    ШАРҲ: [танҳо як ҷумла]
""".trimIndent()

            val parts = JSONArray()
                .put(
                    JSONObject()
                        .put("text", prompt)
                )
                .put(
                    JSONObject()
                        .put(
                            "inline_data",
                            JSONObject()
                                .put("mime_type", "image/jpeg")
                                .put("data", encodedImage)
                        )
                )

            val requestBody = JSONObject()
                .put(
                    "contents",
                    JSONArray().put(
                        JSONObject().put("parts", parts)
                    )
                )

            val url = URL(
                "https://generativelanguage.googleapis.com/v1beta/models/" +
                    "$MODEL:generateContent"
            )

            connection = url.openConnection() as HttpURLConnection

            connection.requestMethod = "POST"
            connection.connectTimeout = 30000
            connection.readTimeout = 60000
            connection.doOutput = true

            connection.setRequestProperty(
                "Content-Type",
                "application/json"
            )

            connection.setRequestProperty(
                "x-goog-api-key",
                apiKey
            )

            connection.outputStream.use { output ->
                output.write(requestBody.toString().toByteArray(Charsets.UTF_8))
            }

            val responseCode = connection.responseCode

            val responseText = if (responseCode in 200..299) {
                connection.inputStream.bufferedReader().use {
                    it.readText()
                }
            } else {
                connection.errorStream?.bufferedReader()?.use {
                    it.readText()
                } ?: "Ҷавоби номаълум аз сервер."
            }

            if (responseCode !in 200..299) {
                return "Хатои Gemini ($responseCode): $responseText"
            }

            val json = JSONObject(responseText)

            val text = json
                .optJSONArray("candidates")
                ?.optJSONObject(0)
                ?.optJSONObject("content")
                ?.optJSONArray("parts")
                ?.optJSONObject(0)
                ?.optString("text")

            return if (!text.isNullOrBlank()) {
                text
            } else {
                "Gemini ҷавоби таҳлилро барнагардонд."
            }

        } catch (e: Exception) {
            return "Хатои таҳлил: ${e.message}"
        } finally {
            connection?.disconnect()
        }
    }
}
