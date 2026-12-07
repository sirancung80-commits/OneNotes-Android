package com.app.onenotes

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class CheckItem(
    val text: String,
    val checked: Boolean
)

data class NoteItem(
    val id: String,
    val title: String,
    val content: String,
    val category: String,
    val colorHex: String,
    val pinned: Boolean,
    val updatedAt: Long,
    val checklist: List<CheckItem>
)

object NoteRepository {
    private const val PREF_NAME = "one_notes_storage"
    private const val KEY_NOTES = "notes_json"

    fun getAll(context: Context): MutableList<NoteItem> {
        val raw = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getString(KEY_NOTES, "[]") ?: "[]"
        val array = JSONArray(raw)
        val list = mutableListOf<NoteItem>()

        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            val checkArr = obj.optJSONArray("checklist") ?: JSONArray()
            val checks = mutableListOf<CheckItem>()
            for (j in 0 until checkArr.length()) {
                val cObj = checkArr.getJSONObject(j)
                checks.add(
                    CheckItem(
                        text = cObj.optString("text", ""),
                        checked = cObj.optBoolean("checked", false)
                    )
                )
            }
            list.add(
                NoteItem(
                    id = obj.getString("id"),
                    title = obj.optString("title", ""),
                    content = obj.optString("content", ""),
                    category = obj.optString("category", "Pribadi"),
                    colorHex = obj.optString("colorHex", "#FFFFFF"),
                    pinned = obj.optBoolean("pinned", false),
                    updatedAt = obj.optLong("updatedAt", System.currentTimeMillis()),
                    checklist = checks
                )
            )
        }
        return list.sortedWith(
            compareByDescending<NoteItem> { it.pinned }
                .thenByDescending { it.updatedAt }
        ).toMutableList()
    }

    fun getById(context: Context, id: String): NoteItem? {
        return getAll(context).firstOrNull { it.id == id }
    }

    fun save(context: Context, note: NoteItem) {
        val all = getAll(context).filterNot { it.id == note.id }.toMutableList()
        all.add(0, note)
        persist(context, all)
    }

    fun delete(context: Context, id: String) {
        val all = getAll(context).filterNot { it.id == id }
        persist(context, all)
    }

    private fun persist(context: Context, notes: List<NoteItem>) {
        val array = JSONArray()
        for (n in notes) {
            val obj = JSONObject().apply {
                put("id", n.id)
                put("title", n.title)
                put("content", n.content)
                put("category", n.category)
                put("colorHex", n.colorHex)
                put("pinned", n.pinned)
                put("updatedAt", n.updatedAt)
                val cArr = JSONArray()
                for (c in n.checklist) {
                    cArr.put(JSONObject().apply {
                        put("text", c.text)
                        put("checked", c.checked)
                    })
                }
                put("checklist", cArr)
            }
            array.put(obj)
        }
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_NOTES, array.toString())
            .apply()
    }
}
