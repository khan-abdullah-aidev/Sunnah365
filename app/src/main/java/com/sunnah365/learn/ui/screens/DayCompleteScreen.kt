package com.sunnah365.learn.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sunnah365.learn.ui.components.CelebrationGlow
import com.sunnah365.learn.ui.components.OutlinePillButton
import com.sunnah365.learn.ui.theme.AppTextStyles
import com.sunnah365.learn.ui.theme.Dawn

@Composable
fun DayCompleteScreen(
    celebrationLine: String,
    dayCompleteLabel: String,
    returnHomeText: String,
    onReturnHome: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Dawn.completeGradientTop, Dawn.completeGradientMid, Dawn.completeGradientBottom),
                ),
            )
            .padding(horizontal = 32.dp, vertical = 64.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        CelebrationGlow()
        Spacer(Modifier.height(34.dp))
        Text(
            text = celebrationLine,
            style = AppTextStyles.quote.copy(fontStyle = FontStyle.Italic),
            color = Dawn.creamTextStrong,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(12.dp))
        Text(text = dayCompleteLabel, style = AppTextStyles.caption, color = Dawn.creamTextSoft)
        Spacer(Modifier.height(50.dp))
        OutlinePillButton(
            text = returnHomeText,
            borderColor = Dawn.creamTextSoft,
            contentColor = Dawn.creamText,
            onClick = onReturnHome,
        )
    }
}
