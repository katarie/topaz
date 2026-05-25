package com.dualframe.pro.features.paywall

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.dualframe.pro.ui.theme.*

private data class ProFeature(val icon: ImageVector, val text: String)

private val proFeatures = listOf(
    ProFeature(Icons.Outlined.HighQuality, "4K & 1080p — no limits"),
    ProFeature(Icons.Outlined.AllInclusive, "Unlimited recording duration"),
    ProFeature(Icons.Outlined.VisibilityOff, "No watermark"),
    ProFeature(Icons.Outlined.Tune, "Full manual camera controls"),
    ProFeature(Icons.Outlined.Layers, "Custom overlays & watermark"),
    ProFeature(Icons.Outlined.Mic, "Advanced audio controls"),
    ProFeature(Icons.Outlined.Timer, "Auto-segmentation & timer"),
    ProFeature(Icons.Outlined.Update, "Lifetime updates"),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaywallScreen(
    onNavigateBack: () -> Unit,
    viewModel: PaywallViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val isPro by viewModel.isPro.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(isPro) {
        if (isPro) onNavigateBack()
    }

    LaunchedEffect(uiState) {
        when (val state = uiState) {
            is PaywallUiState.Success -> {
                snackbarHostState.showSnackbar(state.message)
                viewModel.clearState()
            }
            is PaywallUiState.Error -> {
                snackbarHostState.showSnackbar(state.message)
                viewModel.clearState()
            }
            else -> {}
        }
    }

    Scaffold(
        containerColor = Background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Outlined.Close, contentDescription = "Close", tint = TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Background),
            )
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Text(text = "🎬", fontSize = 56.sp)
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Upgrade to DualFrame PRO",
                color = TextPrimary,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Everything you need. One time.",
                color = TextSecondary,
                fontSize = 16.sp,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(32.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Surface),
                shape = MaterialTheme.shapes.extraLarge,
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    proFeatures.forEach { feature ->
                        Row(
                            modifier = Modifier.padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = feature.icon,
                                contentDescription = null,
                                tint = Primary,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(text = feature.text, color = TextPrimary, fontSize = 14.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = { activity?.let { viewModel.purchase(it) } },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                enabled = uiState !is PaywallUiState.Loading,
                colors = ButtonDefaults.buttonColors(containerColor = Primary),
                shape = MaterialTheme.shapes.medium,
            ) {
                if (uiState is PaywallUiState.Loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = Background,
                        strokeWidth = 2.dp,
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "BUY — 5.99€",
                            color = Background,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                        )
                        Text(
                            text = "One-time payment",
                            color = Background.copy(alpha = 0.7f),
                            fontSize = 11.sp,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            TextButton(
                onClick = { viewModel.restorePurchases() },
                enabled = uiState !is PaywallUiState.Loading,
            ) {
                Text(text = "Restore Purchase", color = TextSecondary)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "🚫  No subscription. Ever.",
                color = TextSecondary,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
