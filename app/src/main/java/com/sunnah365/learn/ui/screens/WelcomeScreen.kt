package com.sunnah365.learn.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sunnah365.learn.ui.components.BreathingGlow
import com.sunnah365.learn.ui.components.OutlinePillButton
import com.sunnah365.learn.ui.theme.AppTextStyles
import com.sunnah365.learn.ui.theme.Dawn

@Composable
fun WelcomeScreen(
    titleText: String,
    subtitleText: String,
    beginText: String,
    onBegin: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Dawn.welcomeGradientTop, Dawn.welcomeGradientMid, Dawn.welcomeGradientBottom),
                ),
            )
            .padding(horizontal = 32.dp, vertical = 64.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        BreathingGlow()
        Spacer(Modifier.height(17.dp))
        Text(
            text = titleText,
            style = AppTextStyles.displayItalic.copy(fontStyle = FontStyle.Italic),
            color = Dawn.creamTextStrong,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = subtitleText,
            style = AppTextStyles.body,
            color = Dawn.creamTextSoft,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 250.dp),
        )
        Spacer(Modifier.height(27.dp))
        OutlinePillButton(
            text = beginText,
            borderColor = Dawn.creamTextSoft,
            contentColor = Dawn.creamText,
            onClick = onBegin,
        )
    }
}
