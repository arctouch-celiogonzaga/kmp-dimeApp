package com.rafaelsoh.dime.designsystem

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/** `Components/Toolbar/Toast.swift`: a tinted pill that slides in from the top. */
@Composable
fun Toast(
    visible: Boolean,
    title: String,
    color: Color,
    modifier: Modifier = Modifier,
    icon: Painter? = null,
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn() + slideInVertically { -it },
        exit = fadeOut() + slideOutVertically { -it },
    ) {
        Row(
            modifier =
                Modifier
                    .padding(20.dp)
                    .widthIn(max = 250.dp)
                    .height(35.dp)
                    .background(color.copy(alpha = 0.23f), RoundedCornerShape(9.dp))
                    .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                Icon(painter = icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
            }
            Text(
                text = title,
                color = color,
                style = DimeTheme.typography.style(DimeTextStyle.Body, FontWeight.SemiBold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
