package com.sunnah365.learn.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sunnah365.learn.ui.components.DayHeader
import com.sunnah365.learn.ui.components.FilledPillButton
import com.sunnah365.learn.ui.theme.AppTextStyles
import com.sunnah365.learn.ui.theme.LocalAppColors

@Composable
fun DailyStoryScreen(
    dayLabel: String,
    title: String,
    story: String,
    heartLine: String,
    continueText: String,
    onBack: () -> Unit,
    onContinue: () -> Unit,
) {
    val colors = LocalAppColors.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .padding(horizontal = 26.dp, vertical = 62.dp),
    ) {
        DayHeader(label = dayLabel, onBack = onBack)
        Spacer(Modifier.height(26.dp))
        Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Text(text = title, style = AppTextStyles.headlineLarge, color = colors.ink)
            Spacer(Modifier.height(18.dp))
            Text(text = story, style = AppTextStyles.body, color = colors.inkSoft)
            Spacer(Modifier.height(22.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.cardAlt, RoundedCornerShape(20.dp))
                    .padding(vertical = 20.dp, horizontal = 22.dp),
            ) {
                Text(
                    text = heartLine,
                    style = AppTextStyles.quoteSmall.copy(fontStyle = FontStyle.Italic),
                    color = colors.accentLabel,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        FilledPillButton(
            text = continueText,
            background = colors.ink,
            contentColor = colors.bg,
            modifier = Modifier.fillMaxWidth(),
            onClick = onContinue,
        )
    }
}
