package jp.tlex.roomnotify

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import org.json.JSONArray
import org.json.JSONObject

class NotificationCaptureService : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName == packageName) return
        val extras = sbn.notification.extras
        val title = extras.getCharSequence("android.title")?.toString()?.take(120).orEmpty()
        val body = (extras.getCharSequence("android.text")
            ?: extras.getCharSequence("android.bigText"))?.toString()?.take(500).orEmpty()
        if (title.isBlank() && body.isBlank()) return

        val prefs = getSharedPreferences("room_notify", MODE_PRIVATE)
        val old = try { JSONArray(prefs.getString("history", "[]")) } catch (_: Exception) { JSONArray() }
        val item = JSONObject().apply {
            put("app", sbn.packageName)
            put("title", title)
            put("body", body)
            put("time", System.currentTimeMillis())
        }
        val updated = JSONArray().put(item)
        for (i in 0 until minOf(old.length(), 99)) {
            val previous = old.optJSONObject(i) ?: continue
            updated.put(previous)
        }
        prefs.edit().putString("history", updated.toString()).apply()
    }
}
