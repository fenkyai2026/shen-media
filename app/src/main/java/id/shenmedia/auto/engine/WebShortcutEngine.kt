package id.shenmedia.auto.engine

import android.content.Context
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebSettings
import android.webkit.WebView
import id.shenmedia.auto.block.AdBlockWebViewClient

/**
 * Keeps a small cache of configured WebViews per shortcut id so switching
 * back to a shortcut that was already opened doesn't reload it from scratch.
 * CookieManager is a process-wide singleton, so a session started from the
 * phone's login WebView is already available here without extra wiring.
 */
class WebShortcutEngine(private val context: Context) {

    private val cache = LinkedHashMap<String, WebView>()

    fun get(shortcutId: String, url: String): WebView {
        cache[shortcutId]?.let { return it }
        if (cache.size >= MAX_CACHED) {
            val oldestKey = cache.keys.first()
            cache.remove(oldestKey)?.destroy()
        }
        val webView = createWebView().apply { loadUrl(url) }
        cache[shortcutId] = webView
        return webView
    }

    fun releaseAll() {
        cache.values.forEach { webView ->
            (webView.parent as? ViewGroup)?.removeView(webView)
            webView.destroy()
        }
        cache.clear()
    }

    private fun createWebView(): WebView {
        CookieManager.getInstance().setAcceptCookie(true)
        val webView = WebView(context.applicationContext)
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            mediaPlaybackRequiresUserGesture = false
            mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
            cacheMode = WebSettings.LOAD_DEFAULT
        }
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true)
        webView.webViewClient = AdBlockWebViewClient(context.applicationContext)
        return webView
    }

    companion object {
        private const val MAX_CACHED = 3
    }
}
