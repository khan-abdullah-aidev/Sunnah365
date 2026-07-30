package com.sunnah365.learn.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.ZoneId

private val Context.dataStore by preferencesDataStore(name = "sunnah365_progress")

/**
 * All state is local, on-device, in a private app-storage file — no cloud
 * sync, no account, no network call ever touches this.
 *
 * The next day unlocks only once a new calendar day has begun after the
 * previous day was completed (not simply "as soon as you finish reading") —
 * that's the deliberate "day 4 hasn't risen yet" pacing from the design, so
 * the journey can't be binged in one sitting.
 */
class ProgressStore(private val context: Context) {

    private object Keys {
        val highestCompletedDay = intPreferencesKey("highest_completed_day")
        val lastCompletionEpochDay = longPreferencesKey("last_completion_epoch_day")
        val languageCode = stringPreferencesKey("language_code")
        val hasSeenWelcome = booleanPreferencesKey("has_seen_welcome")
    }

    data class State(
        val highestCompletedDay: Int,
        val lastCompletionEpochDay: Long?,
        val languageCode: String,
        val hasSeenWelcome: Boolean,
    ) {
        /** The day the user should land on today — the next unopened day once
         * a new calendar day has risen, otherwise the day they most recently
         * completed (freely re-readable, never locked again). */
        fun unlockedDay(todayEpochDay: Long): Int {
            if (highestCompletedDay <= 0) return 1
            val newDayHasRisen = lastCompletionEpochDay == null || todayEpochDay > lastCompletionEpochDay
            val next = if (newDayHasRisen) highestCompletedDay + 1 else highestCompletedDay
            return next.coerceAtMost(ContentRepository.TOTAL_DAYS)
        }

        fun isLocked(day: Int, todayEpochDay: Long): Boolean = day > unlockedDay(todayEpochDay)
    }

    val state: Flow<State> = context.dataStore.data.map { prefs ->
        State(
            highestCompletedDay = prefs[Keys.highestCompletedDay] ?: 0,
            lastCompletionEpochDay = prefs[Keys.lastCompletionEpochDay],
            languageCode = prefs[Keys.languageCode] ?: "en",
            hasSeenWelcome = prefs[Keys.hasSeenWelcome] ?: false,
        )
    }

    suspend fun markDayCompleted(day: Int) {
        val today = todayEpochDay()
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.highestCompletedDay] ?: 0
            if (day > current) {
                prefs[Keys.highestCompletedDay] = day
                prefs[Keys.lastCompletionEpochDay] = today
            }
        }
    }

    suspend fun setLanguage(code: String) {
        context.dataStore.edit { prefs -> prefs[Keys.languageCode] = code }
    }

    suspend fun setHasSeenWelcome() {
        context.dataStore.edit { prefs -> prefs[Keys.hasSeenWelcome] = true }
    }

    companion object {
        fun todayEpochDay(): Long = LocalDate.now(ZoneId.systemDefault()).toEpochDay()
    }
}
