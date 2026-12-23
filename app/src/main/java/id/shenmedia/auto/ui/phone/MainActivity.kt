package id.shenmedia.auto.ui.phone

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import id.shenmedia.auto.R
import id.shenmedia.auto.car.CarDisplayActivity
import id.shenmedia.auto.car.CarDisplayDetector
import id.shenmedia.auto.content.Shortcut
import id.shenmedia.auto.content.ShortcutCatalog
import id.shenmedia.auto.databinding.ActivityMainBinding
import id.shenmedia.auto.parked.ParkedStateMonitor
import id.shenmedia.auto.update.AppUpdater
import id.shenmedia.auto.update.UpdateInfo
import kotlinx.coroutines.launch

/**
 * Single launcher entry point. When opened from the Android Auto car
 * launcher (phone is in car UI mode), it redirects straight to
 * CarDisplayActivity instead of showing the settings UI below.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var catalog: ShortcutCatalog
    private lateinit var parkedMonitor: ParkedStateMonitor
    private lateinit var adapter: ShortcutAdapter
    private var shortcuts: MutableList<Shortcut> = mutableListOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (CarDisplayDetector.isRunningInCarMode(this)) {
            startActivity(Intent(this, CarDisplayActivity::class.java))
            finish()
            return
        }

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        catalog = ShortcutCatalog(this)
        parkedMonitor = ParkedStateMonitor(this)
        shortcuts = catalog.load()

        adapter = ShortcutAdapter(
            items = shortcuts,
            onToggle = { shortcut, enabled -> shortcut.enabled = enabled; catalog.save(shortcuts) },
            onLogin = { shortcut -> LoginWebViewActivity.start(this, shortcut.title, shortcut.url) }
        )
        binding.shortcutList.layoutManager = LinearLayoutManager(this)
        binding.shortcutList.adapter = adapter
        attachDragReorder()

        binding.addShortcutButton.setOnClickListener { showAddShortcutDialog() }

        binding.parkedOverrideSwitch.isChecked = parkedMonitor.isParked()
        binding.parkedOverrideSwitch.setOnCheckedChangeListener { _, isChecked ->
            parkedMonitor.setManualOverride(isChecked)
        }

        requestLocationPermissionIfNeeded()

        binding.checkUpdateText.setOnClickListener { checkForUpdates(manual = true) }
        checkForUpdates(manual = false)
    }

    private fun checkForUpdates(manual: Boolean) {
        lifecycleScope.launch {
            val info = AppUpdater.checkLatest()
            if (info != null) {
                showUpdateBar(info)
            } else if (manual) {
                Toast.makeText(this@MainActivity, R.string.update_not_available, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showUpdateBar(info: UpdateInfo) {
        binding.updateBar.visibility = android.view.View.VISIBLE
        binding.updateText.text = getString(R.string.update_available, info.versionName)
        binding.updateButton.setOnClickListener { performUpdate(info) }
    }

    private fun performUpdate(info: UpdateInfo) {
        lifecycleScope.launch {
            Toast.makeText(this@MainActivity, R.string.update_downloading, Toast.LENGTH_SHORT).show()
            val apkFile = AppUpdater.download(this@MainActivity, info.apkUrl)
            if (AppUpdater.canInstallPackages(this@MainActivity)) {
                AppUpdater.install(this@MainActivity, apkFile)
            } else {
                Toast.makeText(
                    this@MainActivity,
                    R.string.update_allow_install_source,
                    Toast.LENGTH_LONG
                ).show()
                AppUpdater.requestInstallPermission(this@MainActivity)
            }
        }
    }

    private fun attachDragReorder() {
        val callback = object : ItemTouchHelper.SimpleCallback(
            ItemTouchHelper.UP or ItemTouchHelper.DOWN, 0
        ) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                val from = viewHolder.bindingAdapterPosition
                val to = target.bindingAdapterPosition
                shortcuts.add(to, shortcuts.removeAt(from))
                adapter.notifyItemMoved(from, to)
                catalog.save(shortcuts)
                return true
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) = Unit
        }
        ItemTouchHelper(callback).attachToRecyclerView(binding.shortcutList)
    }

    private fun showAddShortcutDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_shortcut, null)
        val titleInput = dialogView.findViewById<EditText>(R.id.inputTitle)
        val urlInput = dialogView.findViewById<EditText>(R.id.inputUrl)
        AlertDialog.Builder(this)
            .setTitle(R.string.add_shortcut)
            .setView(dialogView)
            .setPositiveButton(R.string.save) { _, _ ->
                val title = titleInput.text.toString().trim()
                val url = urlInput.text.toString().trim()
                if (title.isNotEmpty() && url.isNotEmpty()) {
                    catalog.addCustom(title, url, shortcuts)
                    adapter.notifyItemInserted(shortcuts.size - 1)
                } else {
                    Toast.makeText(this, R.string.fill_all_fields, Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun requestLocationPermissionIfNeeded() {
        val needed = mutableListOf<String>()
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            needed.add(Manifest.permission.ACCESS_FINE_LOCATION)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            needed.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        if (needed.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, needed.toTypedArray(), REQUEST_PERMISSIONS)
        }
    }

    companion object {
        private const val REQUEST_PERMISSIONS = 1001
    }
}
