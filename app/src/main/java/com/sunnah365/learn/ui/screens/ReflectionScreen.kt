package com.sunnah365.learn.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import com.sunnah365.learn.ui.components.FilledPillButton
import com.sunnah365.learn.ui.theme.AppTextStyles
import com.sunnah365.learn.ui.theme.LocalAppColors

@Composable
fun ReflectionScreen(
    dayLabel: String,
    question: String,
    placeholderText: String,
    skipText: String,
    continueText: String,
    onSkip: () -> Unit,
    onContinue: (answer: String) -> Unit,
) {
    val colors = LocalAppColors.current
    var answer by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .padding(horizontal = 26.dp, vertical = 62.dp),
    ) {
        Text(text = dayLabel, style = AppTextStyles.caption, color = colors.accentLabel)
        Spacer(Modifier.height(30.dp))
        Text(
            text = question,
            style = AppTextStyles.quote.copy(fontStyle = FontStyle.Italic),
            color = colors.ink,
        )
        Spacer(Modifier.height(28.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .border(1.dp, colors.hairline, RoundedCornerShape(16.dp))
                .padding(18.dp),
        ) {
            BasicTextField(
                value = answer,
                onValueChange = { answer = it },
                textStyle = AppTextStyles.body.copy(color = colors.ink),
                cursorBrush = androidx.compose.ui.graphics.SolidColor(colors.accent),
                modifier = Modifier.fillMaxWidth(),
                decorationBox = { inner ->
                    if (answer.isEmpty()) {
                        Text(text = placeholderText, style = AppTextStyles.body, color = colors.muted)
                    }
                    inner()
                },
            )
        }
        Spacer(Modifier.height(22.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val skipInteraction = remember { MutableInteractionSource() }
            Text(
                text = skipText,
                style = AppTextStyles.caption,
                color = colors.muted,
                modifier = Modifier.clickable(
                    interactionSource = skipInteraction,
                    indication = null,
                    onClick = onSkip,
                ),
            )
            FilledPillButton(
                text = continueText,
                background = colors.ink,
                contentColor = colors.bg,
                onClick = { onContinue(answer) },
            )
        }
    }
}
