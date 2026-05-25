package com.dualframe.pro.features.recorder.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.dualframe.pro.core.recorder.RecorderState
import com.dualframe.pro.ui.theme.*

@Composable
fun ControlBar(
    recorderState: RecorderState,
    onStartRecording: () -> Unit,
    onStopRecording: () -> Unit,
    onPauseRecording: () -> Unit,
    onResumeRecording: () -> Unit,
    onFlipCamera: () -> Unit,
    onSwitchMode: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onFlipCamera) {
            Icon(
                imageVector = Icons.Outlined.FlipCameraAndroid,
                contentDescription = "Flip camera",
                tint = TextPrimary,
                modifier = Modifier.size(28.dp),
            )
        }

        IconButton(onClick = onSwitchMode) {
            Icon(
                imageVector = Icons.Outlined.GridView,
                contentDescription = "Switch mode",
                tint = TextPrimary,
                modifier = Modifier.size(28.dp),
            )
        }

        RecordButton(
            state = recorderState,
            onStart = onStartRecording,
            onStop = onStopRecording,
            onPause = onPauseRecording,
            onResume = onResumeRecording,
        )

        val isPaused = recorderState is RecorderState.Paused
        val isRecording = recorderState is RecorderState.Recording

        IconButton(
            onClick = {
                when {
                    isRecording -> onPauseRecording()
                    isPaused -> onResumeRecording()
                }
            },
            enabled = isRecording || isPaused,
        ) {
            Icon(
                imageVector = if (isPaused) Icons.Outlined.PlayArrow else Icons.Outlined.Pause,
                contentDescription = if (isPaused) "Resume" else "Pause",
                tint = if (isRecording || isPaused) TextPrimary else TextSecondary,
                modifier = Modifier.size(28.dp),
            )
        }

        IconButton(onClick = {}) {
            Icon(
                imageVector = Icons.Outlined.Timer,
                contentDescription = "Timer",
                tint = TextSecondary,
                modifier = Modifier.size(28.dp),
            )
        }
    }
}

@Composable
private fun RecordButton(
    state: RecorderState,
    onStart: () -> Unit,
    onStop: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
) {
    val isRecording = state is RecorderState.Recording
    val isPaused = state is RecorderState.Paused
    val isActive = isRecording || isPaused

    val pulseAnim = rememberInfiniteTransition(label = "pulse")
    val pulseScale by pulseAnim.animateFloat(
        initialValue = 1f,
        targetValue = if (isRecording) 1.1f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulseScale",
    )

    Box(
        modifier = Modifier
            .size(72.dp)
            .scale(pulseScale)
            .clip(CircleShape)
            .background(if (isActive) RecordingRed else Surface)
            .border(3.dp, if (isActive) RecordingRedDark else Border, CircleShape)
            .clickable {
                when {
                    isRecording || isPaused -> onStop()
                    else -> onStart()
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        when {
            isActive -> Box(
                modifier = Modifier
                    .size(24.dp)
                    .background(Color.White, shape = MaterialTheme.shapes.small),
            )
            else -> Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(RecordingRed),
            )
        }
    }
}
