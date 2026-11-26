package com.example.mydictionary.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * Everything is stored on the phone, in the app's private SharedPreferences
 * (/data/data/com.example.mydictionary/shared_prefs/dictionary_prefs.xml).
 * No internet, no cloud. Words are kept as one JSON array.
 */
object WordRepository {

    private const val PREFS = "dictionary_prefs"
    private const val KEY_WORDS = "words_json"
    private const val KEY_SEEDED = "seeded"
    private const val KEY_WIDGET_INDEX = "widget_index"
    private const val KEY_DARK_MODE = "dark_mode"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    @Synchronized
    fun getAll(context: Context): List<WordEntry> {
        seedIfNeeded(context)
        return readAll(context)
    }

    @Synchronized
    fun add(context: Context, entry: WordEntry) {
        saveAll(context, readAll(context) + entry)
    }

    @Synchronized
    fun update(context: Context, entry: WordEntry) {
        saveAll(context, readAll(context).map { if (it.id == entry.id) entry else it })
    }

    @Synchronized
    fun delete(context: Context, id: Long) {
        saveAll(context, readAll(context).filter { it.id != id })
    }

    // ---------------- theme (shared by the app and the widget) ----------------

    /** Dark is the default. */
    fun isDarkMode(context: Context): Boolean =
        prefs(context).getBoolean(KEY_DARK_MODE, true)

    fun setDarkMode(context: Context, dark: Boolean) {
        prefs(context).edit().putBoolean(KEY_DARK_MODE, dark).apply()
    }

    // ---------------- widget helpers ----------------

    @Synchronized
    fun getWidgetWord(context: Context): WidgetWord? {
        val all = getAll(context)
        if (all.isEmpty()) return null
        val index = prefs(context).getInt(KEY_WIDGET_INDEX, 0).coerceAtLeast(0) % all.size
        return WidgetWord(all[index], index + 1, all.size)
    }

    @Synchronized
    fun advanceWidgetIndex(context: Context) {
        val total = readAll(context).size
        if (total == 0) return
        val next = (prefs(context).getInt(KEY_WIDGET_INDEX, 0) + 1) % total
        prefs(context).edit().putInt(KEY_WIDGET_INDEX, next).apply()
    }

    // ---------------- storage ----------------

    private fun readAll(context: Context): List<WordEntry> {
        val raw = prefs(context).getString(KEY_WORDS, null) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            (0 until array.length()).map { i ->
                val o = array.getJSONObject(i)
                WordEntry(
                    id = o.getLong("id"),
                    word = o.getString("word"),
                    partOfSpeech = o.optString("partOfSpeech", ""),
                    pronunciation = o.optString("pronunciation", ""),
                    meaning = o.getString("meaning"),
                    example = o.optString("example", "")
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun saveAll(context: Context, words: List<WordEntry>) {
        val array = JSONArray()
        words.forEach { w ->
            array.put(
                JSONObject().apply {
                    put("id", w.id)
                    put("word", w.word)
                    put("partOfSpeech", w.partOfSpeech)
                    put("pronunciation", w.pronunciation)
                    put("meaning", w.meaning)
                    put("example", w.example)
                }
            )
        }
        prefs(context).edit().putString(KEY_WORDS, array.toString()).apply()
    }

    /** A few sample words on the very first launch so the screen isn't empty. */
    private fun seedIfNeeded(context: Context) {
        val p = prefs(context)
        if (p.getBoolean(KEY_SEEDED, false)) return
        val samples = listOf(
            WordEntry(
                1, "Serendipity", "noun", "/ˌser.ənˈdɪp.ɪ.ti/",
                "The luck of finding something good or valuable by chance, without looking for it.",
                "Meeting her at the bookshop was pure serendipity."
            ),
            WordEntry(
                2, "Ephemeral", "adjective", "/ɪˈfem.ər.əl/",
                "Lasting for a very short time.",
                "The beauty of cherry blossoms is ephemeral."
            ),
            WordEntry(
                3, "Ubiquitous", "adjective", "/juːˈbɪk.wɪ.təs/",
                "Seeming to be present everywhere at the same time.",
                "Smartphones have become ubiquitous."
            ),
            WordEntry(
                4, "Resilient", "adjective", "/rɪˈzɪl.i.ənt/",
                "Able to recover quickly after difficulties; strong and flexible.",
                "She is a resilient person who never gives up."
            ),
            WordEntry(
                5, "Eloquent", "adjective", "/ˈel.ə.kwənt/",
                "Able to speak or write in a clear, powerful and convincing way.",
                "He gave an eloquent speech about kindness."
            )
        )
        saveAll(context, samples)
        p.edit().putBoolean(KEY_SEEDED, true).apply()
    }
}
