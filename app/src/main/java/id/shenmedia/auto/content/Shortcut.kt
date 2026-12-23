package id.shenmedia.auto.content

enum class ShortcutType { WEB, STREAM }

data class Shortcut(
    val id: String,
    var title: String,
    val type: ShortcutType,
    val url: String,
    val iconUrl: String? = null,
    var enabled: Boolean = true
)
