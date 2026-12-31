package com.example.data.ai

import android.util.Log
import com.example.BuildConfig
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

private const val TAG = "GrokClient"
private const val XAI_CHAT_COMPLETIONS_URL = "https://api.x.ai/v1/chat/completions"
private const val GROK_MODEL = "grok-4.7"
private const val PLACEHOLDER_API_KEY = "MY_XAI_API_KEY"
private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

object GrokClient {

  const val MODEL_NAME: String = GROK_MODEL

  private val httpClient: OkHttpClient by lazy {
    OkHttpClient.Builder()
      .connectTimeout(25L, TimeUnit.SECONDS)
      .readTimeout(45L, TimeUnit.SECONDS)
      .writeTimeout(25L, TimeUnit.SECONDS)
      .build()
  }

  private fun currentApiKey(): String = BuildConfig.XAI_API_KEY.trim()

  fun isConfigured(): Boolean {
    val key = currentApiKey()
    return key.isNotEmpty() && key != PLACEHOLDER_API_KEY
  }

  fun missingKeyMessage(): String =
    "Grok requires XAI_API_KEY to be set in the AI Studio Secrets panel. Switch to Presence (Gemini) for keyless grounded briefings."

  suspend fun sendChat(
    systemPrompt: String,
    userMessage: String,
    recentHistory: List<Pair<String, String>> = emptyList()
  ): Result<String> = withContext(Dispatchers.IO) {
    if (!isConfigured()) {
      Log.w(TAG, "XAI_API_KEY is missing or still set to placeholder.")
      return@withContext Result.failure(IllegalStateException(missingKeyMessage()))
    }

    val apiKey = currentApiKey()

    try {
      val messagesArray = JSONArray().apply {
        put(
          JSONObject().apply {
            put("role", "system")
            put("content", systemPrompt)
          }
        )
        recentHistory.forEach { (role, text) ->
          if (text.isNotBlank()) {
            put(
              JSONObject().apply {
                put("role", if (role == "user") "user" else "assistant")
                put("content", text)
              }
            )
          }
        }
        put(
          JSONObject().apply {
            put("role", "user")
            put("content", userMessage)
          }
        )
      }

      val payload = JSONObject().apply {
        put("model", GROK_MODEL)
        put("messages", messagesArray)
        put("temperature", 0.4)
        put("stream", false)
      }

      val request = Request.Builder()
        .url(XAI_CHAT_COMPLETIONS_URL)
        .addHeader("Authorization", "Bearer $apiKey")
        .addHeader("Content-Type", "application/json")
        .post(payload.toString().toRequestBody(JSON_MEDIA_TYPE))
        .build()

      httpClient.newCall(request).execute().use { response ->
        val rawBody = response.body?.string().orEmpty()

        if (!response.isSuccessful) {
          val detail = parseErrorMessage(rawBody)
            ?: "HTTP ${response.code} from xAI Grok."
          Log.e(TAG, "xAI Grok request failed with HTTP ${response.code}")
          return@withContext Result.failure(IOException(detail))
        }

        val json = JSONObject(rawBody)
        val content = json.optJSONArray("choices")
          ?.optJSONObject(0)
          ?.optJSONObject("message")
          ?.optString("content")
          ?.trim()
          .orEmpty()

        if (content.isBlank()) {
          Result.failure(IOException("Grok returned an empty response."))
        } else {
          Result.success(content)
        }
      }
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Log.e(TAG, "xAI Grok communication error: ${e.javaClass.simpleName}")
      Result.failure(e)
    }
  }

  private fun parseErrorMessage(rawBody: String): String? {
    if (rawBody.isBlank()) return null
    return try {
      val json = JSONObject(rawBody)
      when (val err = json.opt("error")) {
        is JSONObject -> err.optString("message").takeIf { it.isNotBlank() }
        is String -> err.takeIf { it.isNotBlank() }
        else -> json.optString("message").takeIf { it.isNotBlank() }
      }
    } catch (_: Exception) {
      null
    }
  }
}
