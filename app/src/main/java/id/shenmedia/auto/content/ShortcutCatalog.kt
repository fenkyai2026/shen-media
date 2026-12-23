package id.shenmedia.auto.content

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

/**
 * Loads the dock's shortcut list and persists edits (reorder, enable/disable,
 * custom additions) made from the phone companion UI. The default list ships
 * bundled as an asset; a later version can refresh it from a remote config
 * without an app update, but v1 keeps it simple and offline-first.
 */
class ShortcutCatalog(context: Context) {

    private val appContext = context.applicationContext
    private val prefs: SharedPreferences =
        appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): MutableList<Shortcut> {
        val saved = prefs.getString(KEY_CATALOG, null)
        val json = saved ?: readDefaultAsset()
        return parse(json).toMutableList()
    }

    fun save(shortcuts: List<Shortcut>) {
        prefs.edit().putString(KEY_CATALOG, toJson(shortcuts)).apply()
    }

    fun addCustom(title: String, url: String, current: MutableList<Shortcut>): Shortcut {
        val shortcut = Shortcut(
            id = "custom_${System.currentTimeMillis()}",
            title = title,
            type = ShortcutType.WEB,
            url = url
        )
        current.add(shortcut)
        save(current)
        return shortcut
    }

    private fun readDefaultAsset(): String =
        appContext.assets.open("shortcuts_default.json").bufferedReader().use { it.readText() }

    private fun parse(json: String): List<Shortcut> {
        val array = JSONArray(json)
        return (0 until array.length()).map { i ->
            val o = array.getJSONObject(i)
            Shortcut(
                id = o.getString("id"),
                title = o.getString("title"),
                type = ShortcutType.valueOf(o.getString("type")),
                url = o.getString("url"),
                iconUrl = if (o.has("iconUrl") && !o.isNull("iconUrl")) o.getString("iconUrl") else null,
                enabled = o.optBoolean("enabled", true)
            )
        }
    }

    private fun toJson(shortcuts: List<Shortcut>): String {
        val array = JSONArray()
        shortcuts.forEach { s ->
            val o = JSONObject()
            o.put("id", s.id)
            o.put("title", s.title)
            o.put("type", s.type.name)
            o.put("url", s.url)
            o.put("iconUrl", s.iconUrl)
            o.put("enabled", s.enabled)
            array.put(o)
        }
        return array.toString()
    }

    companion object {
        private const val PREFS_NAME = "shenmedia_catalog"
        private const val KEY_CATALOG = "catalog_json"
    }
}
