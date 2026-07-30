package com.sunnah365.learn.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sunnah365.learn.ui.components.OutlinePillButton
import com.sunnah365.learn.ui.theme.AppTextStyles
import com.sunnah365.learn.ui.theme.LocalAppColors

@Composable
fun AmalScreen(
    dayLabel: String,
    actionText: String,
    commitText: String,
    tomorrowHint: String,
    onCommit: () -> Unit,
) {
    val colors = LocalAppColors.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .padding(horizontal = 26.dp, vertical = 62.dp),
    ) {
        Text(text = dayLabel, style = AppTextStyles.caption, color = colors.accentLabel)
        Spacer(Modifier.height(30.dp))
        Text(text = actionText, style = AppTextStyles.headlineMedium, color = colors.ink)
        Spacer(Modifier.weight(1f))
        OutlinePillButton(
            text = commitText,
            borderColor = colors.accent,
            contentColor = colors.accentLabel,
            modifier = Modifier.fillMaxWidth(),
            onClick = onCommit,
        )
        Spacer(Modifier.height(22.dp))
        Text(
            text = tomorrowHint,
            style = AppTextStyles.quoteSmall.copy(fontStyle = FontStyle.Italic),
            color = colors.muted,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
