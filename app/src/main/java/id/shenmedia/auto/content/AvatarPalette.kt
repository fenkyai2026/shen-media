package id.shenmedia.auto.content

import android.content.Context
import androidx.core.content.ContextCompat
import id.shenmedia.auto.R
import kotlin.math.abs

/**
 * Deterministic color + initial for a shortcut's avatar, so the same
 * title always gets the same color without storing anything extra.
 */
object AvatarPalette {

    private val colors = intArrayOf(
        R.color.avatar_1,
        R.color.avatar_2,
        R.color.avatar_3,
        R.color.avatar_4,
        R.color.avatar_5,
        R.color.avatar_6
    )

    fun colorFor(context: Context, title: String): Int {
        val index = abs(title.hashCode()) % colors.size
        return ContextCompat.getColor(context, colors[index])
    }

    fun initialFor(title: String): String =
        title.trim().take(1).uppercase().ifEmpty { "?" }
}
