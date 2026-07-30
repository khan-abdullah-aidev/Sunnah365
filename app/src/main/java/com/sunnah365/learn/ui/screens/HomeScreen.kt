package com.sunnah365.learn.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sunnah365.learn.data.DayContent
import com.sunnah365.learn.data.Phase
import com.sunnah365.learn.ui.AppStrings
import com.sunnah365.learn.ui.components.BreathingGlow
import com.sunnah365.learn.ui.theme.AppTextStyles
import com.sunnah365.learn.ui.theme.LocalAppColors

enum class DayRowState { COMPLETED, CURRENT, LOCKED }

@Composable
fun HomeScreen(
    languageCode: String,
    days: List<DayContent>,
    unlockedDay: Int,
    highestCompletedDay: Int,
    onDayClick: (DayContent) -> Unit,
    onToggleLanguage: () -> Unit,
) {
    val colors = LocalAppColors.current
    val currentDay = days.firstOrNull { it.day == unlockedDay && it.day > highestCompletedDay }
        ?: days.firstOrNull { it.day == unlockedDay }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .padding(horizontal = 26.dp, vertical = 62.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column {
                Text(text = AppStrings.yourDays(languageCode), style = AppTextStyles.headlineMedium, color = colors.ink)
                Spacer(Modifier.height(4.dp))
                val phase = currentDay?.phase ?: Phase.SAFAR
                Text(
                    text = AppStrings.dayOfTotal(languageCode, unlockedDay, days.size, AppStrings.phaseLabel(languageCode, phase).substringBefore(" ·")),
                    style = AppTextStyles.caption,
                    color = colors.muted,
                )
            }
            LanguageToggle(languageCode = languageCode, onToggle = onToggleLanguage)
        }

        Spacer(Modifier.height(18.dp))

        if (currentDay != null) {
            val interactionSource = remember { MutableInteractionSource() }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(colors.card)
                    .clickable(interactionSource = interactionSource, indication = null) { onDayClick(currentDay) }
                    .padding(vertical = 15.dp, horizontal = 17.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = AppStrings.continueLabel(languageCode),
                        style = AppTextStyles.label,
                        color = colors.accentLabel,
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = currentDay.title.forLanguage(languageCode),
                        style = AppTextStyles.titleSmall,
                        color = colors.ink,
                    )
                }
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(colors.glowRing)
                        .padding(4.dp)
                        .background(colors.accent, CircleShape),
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        LazyColumn(modifier = Modifier.weight(1f)) {
            Phase.entries.forEach { phase ->
                val phaseDays = days.filter { it.phase == phase }
                if (phaseDays.isNotEmpty()) {
                    item(key = "header_${phase.name}") {
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = AppStrings.phaseLabel(languageCode, phase),
                            style = AppTextStyles.label,
                            color = colors.accentLabel,
                        )
                        Spacer(Modifier.height(7.dp))
                    }
                    items(phaseDays, key = { "day_${it.day}" }) { day ->
                        val state = when {
                            day.day <= highestCompletedDay -> DayRowState.COMPLETED
                            day.day == unlockedDay -> DayRowState.CURRENT
                            else -> DayRowState.LOCKED
                        }
                        DayRow(
                            label = day.title.forLanguage(languageCode).let {
                                if (state == DayRowState.LOCKED) AppStrings.dayShort(languageCode, day.day) else it
                            },
                            state = state,
                            onClick = { onDayClick(day) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DayRow(label: String, state: DayRowState, onClick: () -> Unit) {
    val colors = LocalAppColors.current
    val interactionSource = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(13.dp),
    ) {
        when (state) {
            DayRowState.COMPLETED -> Box(
                modifier = Modifier
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(colors.accent),
            )
            DayRowState.CURRENT -> BreathingGlow(size = 12.dp, ringColor = colors.glowRing, coreColor = colors.accent)
            DayRowState.LOCKED -> Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(colors.bg),
            )
        }
        Text(
            text = label,
            style = if (state == DayRowState.CURRENT) AppTextStyles.caption.copy(fontWeight = FontWeight.SemiBold) else AppTextStyles.caption,
            color = when (state) {
                DayRowState.LOCKED -> colors.muted
                DayRowState.CURRENT -> colors.ink
                DayRowState.COMPLETED -> colors.inkSoft
            },
        )
    }
}

@Composable
private fun LanguageToggle(languageCode: String, onToggle: () -> Unit) {
    val colors = LocalAppColors.current
    val interactionSource = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(colors.card)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onToggle)
            .padding(3.dp),
    ) {
        LanguagePill(text = "EN", selected = languageCode != "hi")
        LanguagePill(text = "हिं", selected = languageCode == "hi")
    }
}

@Composable
private fun LanguagePill(text: String, selected: Boolean) {
    val colors = LocalAppColors.current
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(if (selected) colors.accent else androidx.compose.ui.graphics.Color.Transparent)
            .padding(vertical = 6.dp, horizontal = 10.dp),
    ) {
        Text(
            text = text,
            style = AppTextStyles.label,
            color = if (selected) colors.bg else colors.muted,
        )
    }
}
