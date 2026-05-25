package com.dualframe.pro.features.recorder.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.dualframe.pro.ui.theme.Border
import com.dualframe.pro.ui.theme.Primary
import com.dualframe.pro.ui.theme.RecordingRed
import com.dualframe.pro.ui.theme.Warning
import kotlin.math.abs

@Composable
fun AudioMeter(levelDb: Float, modifier: Modifier = Modifier) {
    val fraction = ((levelDb + 60f) / 60f).coerceIn(0f, 1f)
    val color = when {
        fraction > 0.9f -> RecordingRed
        fraction > 0.7f -> Warning
        else -> Primary
    }

    Box(
        modifier = modifier
            .height(8.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(Border),
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(fraction)
                .background(color),
        )
    }
}
