package cl.lucas.app

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import org.json.JSONArray
import org.json.JSONObject

class NotifService : NotificationListenerService() {
    private val money = Regex("\\$\\s?[\\d.]+")
    private val skip = Regex("rechaz|insuficiente|entre mis cuentas|c[oó]digo", RegexOption.IGNORE_CASE)
    private val words = Regex("compra|abono|transferencia|cargo|pago|giro|retiro|dep[oó]sito", RegexOption.IGNORE_CASE)

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName == packageName) return
        if (sbn.notification.flags and Notification.FLAG_GROUP_SUMMARY != 0) return
        val e = sbn.notification.extras
        val title = e.getCharSequence("android.title")?.toString() ?: ""
        val body = (e.getCharSequence("android.bigText") ?: e.getCharSequence("android.text"))?.toString() ?: ""
        val txt = "$title $body"
        if (!money.containsMatchIn(txt) || !words.containsMatchIn(txt) || skip.containsMatchIn(txt)) return
        synchronized(NotifService::class.java) {
            val sp = getSharedPreferences("n", 0)
            val q = JSONArray(sp.getString("q", "[]"))
            q.put(JSONObject().put("p", sbn.packageName).put("t", txt).put("ts", sbn.postTime))
            sp.edit().putString("q", q.toString()).apply()
        }
    }
}
