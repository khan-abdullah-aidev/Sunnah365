package com.sunnah365.learn.data

import android.content.Context
import org.json.JSONObject

enum class Phase(val label: String) {
    SAFAR("safar"),
    AMAL("amal"),
    TAALLUQ("taalluq");

    companion object {
        fun from(raw: String) = entries.first { it.label == raw }
    }
}

data class Localized(val en: String, val hi: String) {
    fun forLanguage(code: String) = if (code == "hi") hi else en
}

data class DayContent(
    val day: Int,
    val phase: Phase,
    val isPlaceholder: Boolean,
    val title: Localized,
    val source: Localized?,
    val story: Localized,
    val heartLine: Localized,
    val reflection: Localized,
    val amal: Localized,
    val tomorrowHint: Localized,
)

/** Loads the bundled, offline content file (assets/content/days.json) once and
 * keeps it in memory — there is no network fetch and no cache invalidation
 * to reason about, the file is fixed at build time. */
class ContentRepository private constructor(private val days: List<DayContent>) {

    fun all(): List<DayContent> = days

    fun day(number: Int): DayContent? = days.firstOrNull { it.day == number }

    companion object {
        const val TOTAL_DAYS = 23

        @Volatile
        private var instance: ContentRepository? = null

        fun get(context: Context): ContentRepository {
            instance?.let { return it }
            synchronized(this) {
                instance?.let { return it }
                val loaded = load(context)
                instance = loaded
                return loaded
            }
        }

        private fun load(context: Context): ContentRepository {
            val json = context.assets.open("content/days.json").bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
            val root = JSONObject(json)
            val daysArray = root.getJSONArray("days")
            val parsed = buildList {
                for (i in 0 until daysArray.length()) {
                    add(parseDay(daysArray.getJSONObject(i)))
                }
            }.sortedBy { it.day }
            return ContentRepository(parsed)
        }

        private fun parseLocalized(obj: JSONObject, key: String): Localized {
            val node = obj.getJSONObject(key)
            return Localized(en = node.getString("en"), hi = node.getString("hi"))
        }

        private fun parseNullableLocalized(obj: JSONObject, key: String): Localized? {
            if (obj.isNull(key)) return null
            return parseLocalized(obj, key)
        }

        private fun parseDay(obj: JSONObject): DayContent = DayContent(
            day = obj.getInt("day"),
            phase = Phase.from(obj.getString("phase")),
            isPlaceholder = obj.optBoolean("isPlaceholder", false),
            title = parseLocalized(obj, "title"),
            source = parseNullableLocalized(obj, "source"),
            story = parseLocalized(obj, "story"),
            heartLine = parseLocalized(obj, "heartLine"),
            reflection = parseLocalized(obj, "reflection"),
            amal = parseLocalized(obj, "amal"),
            tomorrowHint = parseLocalized(obj, "tomorrowHint"),
        )
    }
}
