package com.dualframe.pro.features.recorder.components

import androidx.camera.view.PreviewView
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.dualframe.pro.domain.model.PipShape
import com.dualframe.pro.domain.model.PipSize
import kotlin.math.roundToInt

@Composable
fun PipWindow(
    pipPreviewView: PreviewView?,
    pipShape: PipShape,
    pipSize: PipSize,
    modifier: Modifier = Modifier,
    borderColor: Color = Color(0xFF00E5CC),
    borderWidth: Int = 2,
) {
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }
    var isDragging by remember { mutableStateOf(false) }

    val pipWidth = when (pipSize) {
        PipSize.SMALL -> 80.dp
        PipSize.MEDIUM -> 120.dp
        PipSize.LARGE -> 160.dp
    }
    val pipHeight = pipWidth * 16 / 9

    val shape = when (pipShape) {
        PipShape.CIRCLE -> CircleShape
        PipShape.SQUARE -> RoundedCornerShape(0.dp)
        PipShape.RECTANGLE -> RoundedCornerShape(12.dp)
    }

    Box(
        modifier = modifier
            .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
            .shadow(if (isDragging) 16.dp else 8.dp, shape)
            .clip(shape)
            .border(borderWidth.dp, borderColor, shape)
            .size(pipWidth, pipHeight)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { isDragging = true },
                    onDragEnd = { isDragging = false },
                    onDragCancel = { isDragging = false },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        offsetX += dragAmount.x
                        offsetY += dragAmount.y
                    },
                )
            },
    ) {
        if (pipPreviewView != null) {
            AndroidView(
                factory = { pipPreviewView },
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
