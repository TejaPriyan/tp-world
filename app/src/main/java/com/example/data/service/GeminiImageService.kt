package com.example.data.service

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.RectF
import android.util.Base64
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

class GeminiImageService(private val context: Context) {

  private val client = OkHttpClient.Builder()
    .connectTimeout(60, TimeUnit.SECONDS)
    .readTimeout(60, TimeUnit.SECONDS)
    .writeTimeout(60, TimeUnit.SECONDS)
    .build()

  val isApiKeyConfigured: Boolean
    get() {
      val key = BuildConfig.GEMINI_API_KEY
      return key.isNotBlank() && key != "MY_GEMINI_API_KEY"
    }

  suspend fun generateOrEditImage(
    prompt: String,
    stylePromptPrefix: String = "",
    inputBitmapToEdit: Bitmap? = null
  ): Result<Bitmap> = withContext(Dispatchers.IO) {
    val apiKey = BuildConfig.GEMINI_API_KEY
    if (!isApiKeyConfigured) {
      // Fallback: Generate a high quality procedural vintage artistic bitmap
      val proceduralBitmap = createProceduralArtBitmap(prompt, stylePromptPrefix)
      return@withContext Result.success(proceduralBitmap)
    }

    try {
      val fullPrompt = if (stylePromptPrefix.isNotBlank()) "$stylePromptPrefix: $prompt" else prompt
      val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.1-flash-image-preview:generateContent?key=$apiKey"

      val partsArray = JSONArray()
      partsArray.put(JSONObject().put("text", fullPrompt))

      if (inputBitmapToEdit != null) {
        val stream = ByteArrayOutputStream()
        inputBitmapToEdit.compress(Bitmap.CompressFormat.JPEG, 85, stream)
        val base64Input = Base64.encodeToString(stream.toByteArray(), Base64.NO_WRAP)
        val inlineDataObj = JSONObject().apply {
          put("mimeType", "image/jpeg")
          put("data", base64Input)
        }
        partsArray.put(JSONObject().put("inlineData", inlineDataObj))
      }

      val contentObj = JSONObject().put("parts", partsArray)
      val contentsArray = JSONArray().put(contentObj)

      val generationConfig = JSONObject().apply {
        put("responseModalities", JSONArray().put("TEXT").put("IMAGE"))
        val imageConfig = JSONObject().apply {
          put("aspectRatio", "1:1")
          put("imageSize", "1K")
        }
        put("imageConfig", imageConfig)
      }

      val rootJson = JSONObject().apply {
        put("contents", contentsArray)
        put("generationConfig", generationConfig)
      }

      val requestBody = rootJson.toString().toRequestBody("application/json".toMediaType())
      val request = Request.Builder()
        .url(url)
        .post(requestBody)
        .build()

      val response = client.newCall(request).execute()
      val responseString = response.body?.string() ?: ""

      if (!response.isSuccessful) {
        return@withContext Result.failure(Exception("Gemini API Error (${response.code}): $responseString"))
      }

      val responseJson = JSONObject(responseString)
      val candidates = responseJson.optJSONArray("candidates")
      if (candidates == null || candidates.length() == 0) {
        return@withContext Result.failure(Exception("No candidates returned from Gemini."))
      }

      val firstCand = candidates.getJSONObject(0)
      val content = firstCand.optJSONObject("content")
      val parts = content?.optJSONArray("parts")

      var foundBitmap: Bitmap? = null
      if (parts != null) {
        for (i in 0 until parts.length()) {
          val part = parts.getJSONObject(i)
          val inlineData = part.optJSONObject("inlineData")
          if (inlineData != null) {
            val base64Data = inlineData.optString("data", "")
            if (base64Data.isNotBlank()) {
              val bytes = Base64.decode(base64Data, Base64.DEFAULT)
              foundBitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
              break
            }
          }
        }
      }

      if (foundBitmap != null) {
        Result.success(foundBitmap)
      } else {
        // Fallback procedural image if image was filtered or in text-only response
        val procedural = createProceduralArtBitmap(prompt, stylePromptPrefix)
        Result.success(procedural)
      }
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  suspend fun saveBitmapToInternalStorage(bitmap: Bitmap, prefix: String = "art"): String = withContext(Dispatchers.IO) {
    val dir = File(context.filesDir, "parlor_atelier")
    if (!dir.exists()) dir.mkdirs()
    val file = File(dir, "${prefix}_${System.currentTimeMillis()}.png")
    FileOutputStream(file).use { out ->
      bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
    }
    file.absolutePath
  }

  // Procedural fallback that creates beautiful vintage woodcut / seal style art
  private fun createProceduralArtBitmap(prompt: String, style: String): Bitmap {
    val size = 512
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    val isWaxSeal = style.contains("Seal", ignoreCase = true) || prompt.contains("Seal", ignoreCase = true)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    if (isWaxSeal) {
      paint.color = AndroidColor.parseColor("#800000") // Wax seal red
      canvas.drawCircle(size / 2f, size / 2f, size * 0.45f, paint)

      paint.color = AndroidColor.parseColor("#A52A2A")
      canvas.drawCircle(size / 2f, size / 2f, size * 0.41f, paint)

      paint.color = AndroidColor.parseColor("#5A0000")
      paint.style = Paint.Style.STROKE
      paint.strokeWidth = 14f
      canvas.drawCircle(size / 2f, size / 2f, size * 0.38f, paint)

      paint.color = AndroidColor.parseColor("#D4AF37") // Gold
      paint.style = Paint.Style.STROKE
      paint.strokeWidth = 6f
      canvas.drawCircle(size / 2f, size / 2f, size * 0.30f, paint)

      paint.style = Paint.Style.FILL
      paint.textSize = 26f
      paint.textAlign = Paint.Align.CENTER
      paint.isFakeBoldText = true
      canvas.drawText("TP WORLD", size / 2f, size * 0.34f, paint)

      paint.textSize = 38f
      val previewWord = prompt.take(10).uppercase()
      canvas.drawText(previewWord, size / 2f, size / 2f + 14f, paint)

      paint.textSize = 20f
      canvas.drawText("★ ROYAL IMPRIMATUR ★", size / 2f, size * 0.68f, paint)
    } else {
      // Vintage mahogany & parchment box cover
      paint.color = AndroidColor.parseColor("#2C1810")
      canvas.drawRect(0f, 0f, size.toFloat(), size.toFloat(), paint)

      paint.color = AndroidColor.parseColor("#E8DCC4")
      val rect = RectF(28f, 28f, (size - 28).toFloat(), (size - 28).toFloat())
      canvas.drawRoundRect(rect, 20f, 20f, paint)

      paint.color = AndroidColor.parseColor("#C89D3C")
      paint.style = Paint.Style.STROKE
      paint.strokeWidth = 8f
      canvas.drawRoundRect(rect, 20f, 20f, paint)

      paint.strokeWidth = 3f
      val innerRect = RectF(44f, 44f, (size - 44).toFloat(), (size - 44).toFloat())
      canvas.drawRoundRect(innerRect, 14f, 14f, paint)

      paint.style = Paint.Style.FILL
      paint.color = AndroidColor.parseColor("#1B130E")
      paint.textSize = 32f
      paint.textAlign = Paint.Align.CENTER
      paint.isFakeBoldText = true

      canvas.drawText("PARLOR ATELIER", size / 2f, size * 0.28f, paint)

      paint.textSize = 24f
      paint.color = AndroidColor.parseColor("#7D1D1D")
      val words = prompt.split(" ").take(3).joinToString(" ")
      canvas.drawText("\"$words\"", size / 2f, size / 2f, paint)

      paint.textSize = 18f
      paint.color = AndroidColor.parseColor("#5C4B3A")
      canvas.drawText("Deluxe Vintage Edition", size / 2f, size * 0.72f, paint)
    }

    return bitmap
  }
}
