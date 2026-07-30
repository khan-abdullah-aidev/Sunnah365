package com.sunnah365.learn.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sunnah365.learn.ui.theme.AppTextStyles

@Composable
fun FilledPillButton(
    text: String,
    background: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Text(
        text = text,
        style = AppTextStyles.button,
        color = contentColor,
        textAlign = TextAlign.Center,
        modifier = modifier
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .background(background, CircleShape)
            .padding(vertical = 15.dp, horizontal = 34.dp),
    )
}

@Composable
fun OutlinePillButton(
    text: String,
    borderColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Text(
        text = text,
        style = AppTextStyles.button,
        color = contentColor,
        textAlign = TextAlign.Center,
        modifier = modifier
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .border(BorderStroke(1.dp, borderColor), CircleShape)
            .padding(vertical = 15.dp, horizontal = 34.dp),
    )
}
