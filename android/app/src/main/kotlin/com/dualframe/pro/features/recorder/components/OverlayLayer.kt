package com.dualframe.pro.features.recorder.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dualframe.pro.ui.theme.Primary
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun OverlayLayer(
    showTimecode: Boolean = false,
    showDateTime: Boolean = false,
    showGrid: Boolean = false,
    watermarkText: String? = null,
    durationMs: Long = 0,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        if (showGrid) {
            GridOverlay()
        }

        if (showTimecode) {
            TimecodeOverlay(
                durationMs = durationMs,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp),
            )
        }

        if (showDateTime) {
            DateTimeOverlay(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp),
            )
        }

        if (watermarkText != null) {
            Text(
                text = watermarkText,
                color = Color.White.copy(alpha = 0.5f),
                fontSize = 12.sp,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp),
            )
        }
    }
}

@Composable
private fun TimecodeOverlay(durationMs: Long, modifier: Modifier = Modifier) {
    val totalFrames = durationMs / (1000 / 30)
    val totalSeconds = durationMs / 1000
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    val frames = (totalFrames % 30)

    Text(
        text = "%02d:%02d:%02d:%02d".format(hours, minutes, seconds, frames),
        modifier = modifier,
        color = Primary,
        fontSize = 14.sp,
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
    )
}

@Composable
private fun DateTimeOverlay(modifier: Modifier = Modifier) {
    var dateTime by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        while (true) {
            dateTime = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
            kotlinx.coroutines.delay(1000)
        }
    }
    Text(
        text = dateTime,
        modifier = modifier,
        color = Color.White.copy(alpha = 0.8f),
        fontSize = 12.sp,
        fontFamily = FontFamily.Monospace,
    )
}

@Composable
private fun GridOverlay() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val color = Color.White.copy(alpha = 0.25f)
        val strokeWidth = 1.dp.toPx()
        for (i in 1..2) {
            drawLine(color, start = Offset(w * i / 3, 0f), end = Offset(w * i / 3, h), strokeWidth = strokeWidth)
            drawLine(color, start = Offset(0f, h * i / 3), end = Offset(w, h * i / 3), strokeWidth = strokeWidth)
        }
    }
}
