package id.shenmedia.auto.ui.phone

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.webkit.CookieManager
import android.webkit.WebView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import id.shenmedia.auto.R

/**
 * Lets the user log in to a shortcut's site from the phone's own keyboard.
 * CookieManager is a process-wide singleton, so the session saved here is
 * already available to WebShortcutEngine on the car display.
 */
class LoginWebViewActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login_webview)

        val toolbar = findViewById<Toolbar>(R.id.loginToolbar)
        val title = intent.getStringExtra(EXTRA_TITLE).orEmpty()
        val url = intent.getStringExtra(EXTRA_URL).orEmpty()
        toolbar.title = getString(R.string.login_to, title)
        setSupportActionBar(toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        CookieManager.getInstance().setAcceptCookie(true)
        val webView = findViewById<WebView>(R.id.loginWebView)
        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.loadUrl(url)
    }

    companion object {
        private const val EXTRA_TITLE = "title"
        private const val EXTRA_URL = "url"

        fun start(context: Context, title: String, url: String) {
            context.startActivity(
                Intent(context, LoginWebViewActivity::class.java)
                    .putExtra(EXTRA_TITLE, title)
                    .putExtra(EXTRA_URL, url)
            )
        }
    }
}
