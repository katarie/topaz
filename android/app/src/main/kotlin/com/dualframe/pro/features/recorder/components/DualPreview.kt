package com.dualframe.pro.features.recorder.components

import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.dualframe.pro.domain.model.DisplayMode
import com.dualframe.pro.domain.model.PipShape
import com.dualframe.pro.domain.model.PipSize

@Composable
fun DualPreview(
    displayMode: DisplayMode,
    backPreviewView: PreviewView?,
    frontPreviewView: PreviewView?,
    pipShape: PipShape = PipShape.RECTANGLE,
    pipSize: PipSize = PipSize.MEDIUM,
    splitRatio: Float = 0.5f,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        when (displayMode) {
            DisplayMode.PIP -> PipLayout(
                backPreviewView = backPreviewView,
                frontPreviewView = frontPreviewView,
                pipShape = pipShape,
                pipSize = pipSize,
            )
            DisplayMode.SPLIT, DisplayMode.SPLIT_CUSTOM -> SplitLayout(
                backPreviewView = backPreviewView,
                frontPreviewView = frontPreviewView,
                ratio = splitRatio,
            )
            DisplayMode.SOLO -> SoloLayout(previewView = backPreviewView)
        }
    }
}

@Composable
private fun BoxScope.PipLayout(
    backPreviewView: PreviewView?,
    frontPreviewView: PreviewView?,
    pipShape: PipShape,
    pipSize: PipSize,
) {
    if (backPreviewView != null) {
        AndroidView(
            factory = { backPreviewView },
            modifier = Modifier.fillMaxSize(),
        )
    }
    if (frontPreviewView != null) {
        PipWindow(
            pipPreviewView = frontPreviewView,
            pipShape = pipShape,
            pipSize = pipSize,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 16.dp),
        )
    }
}

@Composable
private fun SplitLayout(
    backPreviewView: PreviewView?,
    frontPreviewView: PreviewView?,
    ratio: Float,
) {
    Row(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.weight(ratio)) {
            if (backPreviewView != null) {
                AndroidView(factory = { backPreviewView }, modifier = Modifier.fillMaxSize())
            }
        }
        Box(modifier = Modifier.weight(1f - ratio)) {
            if (frontPreviewView != null) {
                AndroidView(factory = { frontPreviewView }, modifier = Modifier.fillMaxSize())
            }
        }
    }
}

@Composable
private fun SoloLayout(previewView: PreviewView?) {
    if (previewView != null) {
        AndroidView(
            factory = { previewView },
            modifier = Modifier.fillMaxSize(),
        )
    }
}
