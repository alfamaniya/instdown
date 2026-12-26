package com.alfamaniya.instdown.data.storage

import android.content.Context
import android.net.Uri
import org.json.JSONArray
import org.json.JSONObject

data class DownloadedMediaItem(
    val uri: Uri,
    val displayName: String,
    val mimeType: String,
    val locationLabel: String
)

class DownloadHistoryStore(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences("download_history", Context.MODE_PRIVATE)

    fun load(): List<DownloadedMediaItem> {
        val raw = preferences.getString(KEY_ITEMS, "[]") ?: "[]"
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (index in 0 until array.length()) {
                    val item = array.getJSONObject(index)
                    add(
                        DownloadedMediaItem(
                            uri = Uri.parse(item.getString("uri")),
                            displayName = item.getString("name"),
                            mimeType = item.getString("mime"),
                            locationLabel = item.optString("location", "")
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun add(item: DownloadedMediaItem) {
        val updated = (listOf(item) + load().filterNot { it.uri == item.uri }).take(MAX_ITEMS)
        val array = JSONArray()
        updated.forEach { media ->
            array.put(
                JSONObject()
                    .put("uri", media.uri.toString())
                    .put("name", media.displayName)
                    .put("mime", media.mimeType)
                    .put("location", media.locationLabel)
            )
        }
        preferences.edit().putString(KEY_ITEMS, array.toString()).apply()
    }

    companion object {
        private const val KEY_ITEMS = "items"
        private const val MAX_ITEMS = 100
    }
}
