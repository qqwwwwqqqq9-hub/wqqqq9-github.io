package com.accord.carhub

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** المساعد الذكي: يحتاج إنترنت ومفتاح API يحطه المستخدم في الإعدادات */
object Ai {
    private const val SYSTEM =
        "أنت مساعد سيارة لهوندا أكورد موديل 2011. جاوب بالعربية بلهجة بسيطة وقصيرة (٣ إلى ٥ جمل). " +
        "اشرح أكواد الأعطال OBD2 واقترح الحلول من الأسهل للأصعب، ونبّه إذا كان العطل خطير ويستدعي التوقف أو زيارة الورشة."

    suspend fun ask(ctx: Context, question: String): String = withContext(Dispatchers.IO) {
        val key = Prefs(ctx).apiKey.trim()
        if (key.isEmpty()) return@withContext "أضف مفتاح API للمساعد من الإعدادات أولاً."
        try {
            val body = JSONObject()
                .put("model", "claude-haiku-5-5")
                .put("max_tokens", 500)
                .put("system", SYSTEM)
                .put("messages", JSONArray().put(JSONObject().put("role", "user").put("content", question)))
            val c = URL("https://api.anthropic.com/v1/messages").openConnection() as HttpURLConnection
            c.requestMethod = "POST"
            c.connectTimeout = 15000
            c.readTimeout = 30000
            c.setRequestProperty("content-type", "application/json")
            c.setRequestProperty("x-api-key", key)
            c.setRequestProperty("anthropic-version", "2023-06-01")
            c.doOutput = true
            c.outputStream.use { it.write(body.toString().toByteArray()) }
            val code = c.responseCode
            val stream = if (code in 200..299) c.inputStream else c.errorStream
            val txt = stream.bufferedReader().use { it.readText() }
            if (code !in 200..299) return@withContext "تعذر الحصول على رد ($code). تأكد من المفتاح والإنترنت."
            JSONObject(txt).getJSONArray("content").getJSONObject(0).getString("text")
        } catch (e: Exception) {
            "تعذر الاتصال بالإنترنت."
        }
    }
}
