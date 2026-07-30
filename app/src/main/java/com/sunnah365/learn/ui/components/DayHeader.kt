package com.sunnah365.learn.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.sunnah365.learn.ui.theme.AppTextStyles
import com.sunnah365.learn.ui.theme.LocalAppColors

@Composable
fun DayHeader(
    label: String,
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val colors = LocalAppColors.current
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = if (onBack != null) Arrangement.SpaceBetween else Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            val interactionSource = remember { MutableInteractionSource() }
            Text(
                text = "‹",
                color = colors.inkSoft,
                fontSize = 20.sp,
                modifier = Modifier.clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onBack,
                ),
            )
        }
        Text(
            text = label,
            style = AppTextStyles.caption.copy(fontWeight = FontWeight.SemiBold),
            color = colors.accentLabel,
        )
    }
}
