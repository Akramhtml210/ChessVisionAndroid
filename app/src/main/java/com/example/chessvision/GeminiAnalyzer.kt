package com.example.chessvision

import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL

object GeminiAnalyzer {
    private const val MODEL = "gemini-3.5-flash-lite"
    private const val CONNECT_TIMEOUT_MS = 20_000
    private const val READ_TIMEOUT_MS = 60_000

    fun analyzeChessScreenshot(imageFile: File): String {
        val apiKey = BuildConfig.GEMINI_API_KEY.trim()
        if (apiKey.isEmpty()) {
            return "Gemini API key is missing. Check the GEMINI_API_KEY Actions secret and rebuild."
        }
        if (!imageFile.isFile || imageFile.length() == 0L || !imageFile.canRead()) {
            return "The screenshot file is missing, empty, or unreadable."
        }

        var connection: HttpURLConnection? = null
        return try {
            val encodedImage = Base64.encodeToString(imageFile.readBytes(), Base64.NO_WRAP)
            val prompt = """
                Inspect the screenshot and identify the chessboard, every visible piece, and the side to move.
                If the entire position, side to move, or relevant legal-move information is unclear, do not guess:
                explain what is unclear and request a clearer screenshot.

                When the position is clear, recommend the best legal move you can determine.
                Return the move in SAN and, if possible, coordinate notation (UCI, such as e2e4).
                Give one short explanation. Do not claim engine-level certainty if you cannot verify legality.

                Format:
                Best move: [SAN] ([UCI if known])
                Explanation: [one short sentence]
            """.trimIndent()

            val parts = JSONArray()
                .put(JSONObject().put("text", prompt))
                .put(
                    JSONObject().put(
                        "inlineData",
                        JSONObject()
                            .put("mimeType", "image/jpeg")
                            .put("data", encodedImage)
                    )
                )
            val requestBody = JSONObject()
                .put(
                    "contents",
                    JSONArray().put(
                        JSONObject()
                            .put("role", "user")
                            .put("parts", parts)
                    )
                )
                .put(
                    "generationConfig",
                    JSONObject()
                        .put("temperature", 0.2)
                        .put("maxOutputTokens", 500)
                )

            val endpoint = URL(
                "https://generativelanguage.googleapis.com/v1beta/models/$MODEL:generateContent"
            )
            connection = (endpoint.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
                setRequestProperty("x-goog-api-key", apiKey)
            }

            connection.outputStream.use {
                it.write(requestBody.toString().toByteArray(Charsets.UTF_8))
            }

            val statusCode = connection.responseCode
            val responseStream = if (statusCode in 200..299) {
                connection.inputStream
            } else {
                connection.errorStream
            } ?: return "Gemini returned HTTP $statusCode without an error response."
            val responseText = responseStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            if (statusCode !in 200..299) {
                val detail = try {
                    JSONObject(responseText).optJSONObject("error")?.optString("message")
                        ?.takeIf { it.isNotBlank() }
                } catch (_: Exception) {
                    null
                }
                "Gemini request failed (HTTP $statusCode): ${detail ?: responseText.take(500)}"
            } else {
                extractText(responseText)
            }
        } catch (_: SocketTimeoutException) {
            "Gemini request timed out. Check your connection and try again."
        } catch (error: IOException) {
            "Could not connect to Gemini: ${error.message ?: "network error"}"
        } catch (error: Exception) {
            "Gemini analysis failed: ${error.message ?: error.javaClass.simpleName}"
        } finally {
            connection?.disconnect()
        }
    }

    private fun extractText(responseText: String): String {
        if (responseText.isBlank()) return "Gemini returned an empty response."
        val response = JSONObject(responseText)
        val parts = response.optJSONArray("candidates")
            ?.optJSONObject(0)
            ?.optJSONObject("content")
            ?.optJSONArray("parts")
            ?: return "Gemini returned no analysis text. The response may have been blocked or empty."
        val answer = buildString {
            for (index in 0 until parts.length()) {
                val text = parts.optJSONObject(index)?.optString("text").orEmpty()
                if (text.isNotBlank()) {
                    if (isNotEmpty()) append('\n')
                    append(text)
                }
            }
        }.trim()
        return answer.ifBlank { "Gemini returned no analysis text. The board may be unclear." }
    }
}
