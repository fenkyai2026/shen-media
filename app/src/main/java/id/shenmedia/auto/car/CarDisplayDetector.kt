package id.shenmedia.auto.car

import android.app.UiModeManager
import android.content.Context
import android.content.res.Configuration

/**
 * Tells whether the current Activity is being rendered while the phone is
 * projected into Android Auto's car UI (as opposed to the phone's own
 * screen). Used by MainActivity to route a single launcher entry point to
 * either the phone companion UI or the car dock, since the Android Auto car
 * launcher (with "Unknown sources" enabled) always opens an app's normal
 * launcher activity.
 */
object CarDisplayDetector {
    fun isRunningInCarMode(context: Context): Boolean {
        val uiModeManager = context.getSystemService(Context.UI_MODE_SERVICE) as? UiModeManager
        if (uiModeManager?.currentModeType == Configuration.UI_MODE_TYPE_CAR) return true
        val uiMode = context.resources.configuration.uiMode and Configuration.UI_MODE_TYPE_MASK
        return uiMode == Configuration.UI_MODE_TYPE_CAR
    }
}
