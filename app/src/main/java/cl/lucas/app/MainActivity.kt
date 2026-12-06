package cl.lucas.app

import android.Manifest
import android.app.Activity
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.webkit.*
import androidx.webkit.WebViewAssetLoader

class MainActivity : Activity() {
    private lateinit var web: WebView

    inner class Bridge {
        @JavascriptInterface fun pull(): String = synchronized(NotifService::class.java) {
            val sp = getSharedPreferences("n", 0)
            val s = sp.getString("q", "[]") ?: "[]"
            sp.edit().putString("q", "[]").apply(); s
        }
        @JavascriptInterface fun hasAccess(): Boolean =
            Settings.Secure.getString(contentResolver, "enabled_notification_listeners")?.contains(packageName) == true
        @JavascriptInterface fun alertar(t: String, x: String) {
            val nm = getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(NotificationChannel("a", "Alertas de Lucas", NotificationManager.IMPORTANCE_DEFAULT))
            val n = Notification.Builder(this@MainActivity, "a").setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(t).setContentText(x).setStyle(Notification.BigTextStyle().bigText(x)).setAutoCancel(true).build()
            nm.notify(System.currentTimeMillis().toInt(), n)
        }
        @JavascriptInterface fun fijar(t: String, x: String) {
            val nm = getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(NotificationChannel("f", "Resumen diario", NotificationManager.IMPORTANCE_LOW))
            val n = Notification.Builder(this@MainActivity, "f").setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(t).setContentText(x).setOngoing(true).setOnlyAlertOnce(true).build()
            nm.notify(1, n)
        }
        @JavascriptInterface fun openAccess() { startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        web.evaluateJavascript("window.__back&&window.__back()") { if (it != "true") super@MainActivity.onBackPressed() }
    }

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        requestPermissions(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, "android.permission.POST_NOTIFICATIONS"), 1)
        val loader = WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(this)).build()
        web = WebView(this)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.settings.setGeolocationEnabled(true)
        web.webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(v: WebView, r: WebResourceRequest) = loader.shouldInterceptRequest(r.url)
        }
        web.webChromeClient = object : WebChromeClient() {
            override fun onGeolocationPermissionsShowPrompt(o: String, cb: GeolocationPermissions.Callback) { cb.invoke(o, true, false) }
        }
        web.addJavascriptInterface(Bridge(), "Android")
        web.loadUrl("https://appassets.androidplatform.net/assets/index.html")
        setContentView(web)
    }
}
