package id.shenmedia.auto.car

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import id.shenmedia.auto.R
import id.shenmedia.auto.content.Shortcut
import id.shenmedia.auto.content.ShortcutCatalog
import id.shenmedia.auto.content.ShortcutType
import id.shenmedia.auto.engine.WebShortcutEngine
import id.shenmedia.auto.parked.ParkedStateMonitor
import id.shenmedia.auto.radio.RadioPlayerService

/**
 * Full-screen dock shown on the car's display. Only ever started internally
 * by MainActivity once it detects it is running in Android Auto's car mode
 * (see CarDisplayDetector) — it has no launcher intent-filter of its own.
 * Playback of any shortcut is gated behind parked state.
 */
class CarDisplayActivity : AppCompatActivity() {

    private lateinit var catalog: ShortcutCatalog
    private lateinit var engine: WebShortcutEngine
    private lateinit var parkedMonitor: ParkedStateMonitor
    private lateinit var dockRecycler: RecyclerView
    private lateinit var contentContainer: FrameLayout
    private lateinit var parkedOverlay: View
    private lateinit var parkedOverlayText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_car_display)

        catalog = ShortcutCatalog(this)
        engine = WebShortcutEngine(this)
        parkedMonitor = ParkedStateMonitor(this)

        dockRecycler = findViewById(R.id.dockRecycler)
        contentContainer = findViewById(R.id.contentContainer)
        parkedOverlay = findViewById(R.id.parkedOverlay)
        parkedOverlayText = findViewById(R.id.parkedOverlayText)

        val shortcuts: List<Shortcut> = catalog.load().filter { it.enabled }
        dockRecycler.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        dockRecycler.adapter = DockAdapter(shortcuts) { shortcut -> onShortcutTapped(shortcut) }

        val hasLocationPermission = ContextCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (hasLocationPermission) {
            updateParkedUi(parkedMonitor.isParked())
            parkedMonitor.start { parked -> runOnUiThread { updateParkedUi(parked) } }
        } else {
            parkedOverlayText.text = getString(R.string.grant_location_from_phone)
            updateParkedUi(false)
        }
    }

    private fun updateParkedUi(parked: Boolean) {
        parkedOverlay.visibility = if (parked) View.GONE else View.VISIBLE
    }

    private fun onShortcutTapped(shortcut: Shortcut) {
        if (!parkedMonitor.isParked()) return
        when (shortcut.type) {
            ShortcutType.WEB -> showWebShortcut(shortcut)
            ShortcutType.STREAM -> playStream(shortcut)
        }
    }

    private fun showWebShortcut(shortcut: Shortcut) {
        contentContainer.removeAllViews()
        val webView = engine.get(shortcut.id, shortcut.url)
        (webView.parent as? ViewGroup)?.removeView(webView)
        contentContainer.addView(webView)
    }

    private fun playStream(shortcut: Shortcut) {
        contentContainer.removeAllViews()
        LayoutInflater.from(this).inflate(R.layout.view_stream_playing, contentContainer, true)
        contentContainer.findViewById<TextView>(R.id.streamTitle).text = shortcut.title
        contentContainer.findViewById<View>(R.id.streamStopButton).setOnClickListener {
            RadioPlayerService.stop(this)
            contentContainer.removeAllViews()
        }
        RadioPlayerService.play(this, shortcut.url, shortcut.title)
    }

    override fun onDestroy() {
        parkedMonitor.stop()
        engine.releaseAll()
        super.onDestroy()
    }
}
