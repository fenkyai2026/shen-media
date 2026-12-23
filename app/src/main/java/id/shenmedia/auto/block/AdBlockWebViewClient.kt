package id.shenmedia.auto.block

import android.content.Context
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import java.io.ByteArrayInputStream

/**
 * Minimal host-based ad blocker: the blocklist ships bundled as an asset for
 * v1. A later version can refresh it remotely without an app update.
 */
open class AdBlockWebViewClient(context: Context) : WebViewClient() {

    private val blockedHosts: Set<String> = loadBlockedHosts(context)

    override fun shouldInterceptRequest(
        view: WebView,
        request: WebResourceRequest
    ): WebResourceResponse? {
        val host = request.url.host
        if (host != null && blockedHosts.any { host == it || host.endsWith(".$it") }) {
            return WebResourceResponse("text/plain", "UTF-8", ByteArrayInputStream(ByteArray(0)))
        }
        return super.shouldInterceptRequest(view, request)
    }

    companion object {
        private fun loadBlockedHosts(context: Context): Set<String> =
            context.assets.open("adblock_hosts.txt").bufferedReader().useLines { lines ->
                lines.map { it.trim() }.filter { it.isNotEmpty() && !it.startsWith("#") }.toSet()
            }
    }
}
