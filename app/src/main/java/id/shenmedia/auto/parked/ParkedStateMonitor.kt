package id.shenmedia.auto.parked

import android.annotation.SuppressLint
import android.content.Context
import android.content.SharedPreferences
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority

/**
 * Reports whether the car appears to be parked, based on sustained ~0 GPS
 * speed. The manual override is stored in SharedPreferences (not just an
 * in-memory flag) because the phone companion UI and the car display
 * activity run as separate Activity instances, at the same time, on
 * different displays — this is how the override set from the phone reaches
 * the car screen immediately.
 */
class ParkedStateMonitor(context: Context) {

    private val appContext = context.applicationContext
    private val fusedClient = LocationServices.getFusedLocationProviderClient(appContext)
    private val prefs: SharedPreferences =
        appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private var lastMovingTimestamp = System.currentTimeMillis()
    private var locationCallback: LocationCallback? = null
    private var prefsListener: SharedPreferences.OnSharedPreferenceChangeListener? = null

    fun setManualOverride(parked: Boolean?) {
        prefs.edit().apply {
            if (parked == null) remove(KEY_OVERRIDE) else putBoolean(KEY_OVERRIDE, parked)
        }.apply()
    }

    fun isParked(): Boolean {
        if (prefs.contains(KEY_OVERRIDE)) return prefs.getBoolean(KEY_OVERRIDE, false)
        return System.currentTimeMillis() - lastMovingTimestamp >= PARKED_DEBOUNCE_MS
    }

    @SuppressLint("MissingPermission")
    fun start(onChange: (Boolean) -> Unit) {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == KEY_OVERRIDE) onChange(isParked())
        }
        prefsListener = listener
        prefs.registerOnSharedPreferenceChangeListener(listener)

        val request = LocationRequest.Builder(Priority.PRIORITY_BALANCED_POWER_ACCURACY, UPDATE_INTERVAL_MS).build()
        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val speed = result.lastLocation?.speed ?: 0f
                if (speed > MOVING_SPEED_THRESHOLD_MPS) {
                    lastMovingTimestamp = System.currentTimeMillis()
                }
                if (!prefs.contains(KEY_OVERRIDE)) onChange(isParked())
            }
        }
        locationCallback = callback
        fusedClient.requestLocationUpdates(request, callback, appContext.mainLooper)
    }

    fun stop() {
        locationCallback?.let { fusedClient.removeLocationUpdates(it) }
        locationCallback = null
        prefsListener?.let { prefs.unregisterOnSharedPreferenceChangeListener(it) }
        prefsListener = null
    }

    companion object {
        private const val PREFS_NAME = "shenmedia_parked_state"
        private const val KEY_OVERRIDE = "manual_override"
        private const val UPDATE_INTERVAL_MS = 3000L
        private const val PARKED_DEBOUNCE_MS = 5000L
        private const val MOVING_SPEED_THRESHOLD_MPS = 1.0f // ~3.6 km/h
    }
}
