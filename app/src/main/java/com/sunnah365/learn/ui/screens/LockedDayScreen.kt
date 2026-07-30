package com.sunnah365.learn.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sunnah365.learn.ui.theme.AppTextStyles
import com.sunnah365.learn.ui.theme.Dawn

@Composable
fun LockedDayScreen(
    backText: String,
    lockedTitle: String,
    lockedSubtitle: String,
    onBack: () -> Unit,
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Dawn.lockedGradientTop, Dawn.lockedGradientBottom)))
                .padding(horizontal = 32.dp, vertical = 64.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .border(1.5.dp, Dawn.lockedRing, CircleShape),
            )
            Spacer(Modifier.height(30.dp))
            Text(
                text = lockedTitle,
                style = AppTextStyles.quote.copy(fontStyle = FontStyle.Italic),
                color = Dawn.lockedTextPrimary,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = lockedSubtitle,
                style = AppTextStyles.caption,
                color = Dawn.lockedTextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 220.dp),
            )
        }
        val interactionSource = remember { MutableInteractionSource() }
        Text(
            text = backText,
            style = AppTextStyles.body,
            color = Dawn.lockedTextMuted2,
            modifier = Modifier
                .padding(top = 66.dp, start = 26.dp)
                .clickable(interactionSource = interactionSource, indication = null, onClick = onBack),
        )
    }
}
