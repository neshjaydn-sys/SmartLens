package com.smartlens.presentation.screens.scanner

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.view.PreviewView
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import com.smartlens.R
import com.smartlens.core.common.UiState
import com.smartlens.data.camera.CameraManager
import com.smartlens.data.camera.QrAnalyzer
import com.smartlens.presentation.theme.SmartLensTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun QrScannerScreen(
    onNavigateBack: () -> Unit,
    onNavigateToResult: (Long) -> Unit,
    cameraManager: CameraManager, // Ideally injected
    viewModel: QrScannerViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    var isFlashlightOn by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (!isGranted) onNavigateBack()
    }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    LaunchedEffect(uiState) {
        if (uiState is UiState.Success) {
            onNavigateToResult((uiState as UiState.Success<Long>).data)
            viewModel.reset()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        AndroidView(
            factory = { ctx ->
                PreviewView(ctx).apply {
                    scaleType = PreviewView.ScaleType.FILL_CENTER
                }
            },
            modifier = Modifier.fillMaxSize(),
            update = { previewView ->
                scope.launch {
                    cameraManager.startCamera(
                        lifecycleOwner = lifecycleOwner,
                        previewView = previewView,
                        analyzer = QrAnalyzer { content ->
                            viewModel.onQrDetected(content)
                        }
                    )
                }
            }
        )

        // Overlay with cutout
        ScannerOverlay(isScanning = uiState is UiState.Idle || uiState is UiState.Scanning)

        // Controls
        ScannerControls(
            onBack = onNavigateBack,
            uiState = uiState,
            isFlashlightOn = isFlashlightOn,
            onToggleFlashlight = {
                isFlashlightOn = !isFlashlightOn
                cameraManager.toggleFlashlight(isFlashlightOn)
            }
        )
    }
}

@Composable
private fun ScannerOverlay(isScanning: Boolean) {
    val infiniteTransition = rememberInfiniteTransition(label = "scanner")
    val scanLineY by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scanLine"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height
        val rectSize = size.minDimension * 0.7f
        val left = (width - rectSize) / 2
        val top = (height - rectSize) / 2

        // Dim background
        drawRect(
            color = Color.Black.copy(alpha = 0.6f)
        )

        // Cutout
        drawRoundRect(
            color = Color.Transparent,
            topLeft = androidx.compose.ui.geometry.Offset(left, top),
            size = androidx.compose.ui.geometry.Size(rectSize, rectSize),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(24.dp.toPx()),
            blendMode = BlendMode.Clear
        )

        // Border
        drawRoundRect(
            color = Color.White.copy(alpha = 0.4f),
            topLeft = androidx.compose.ui.geometry.Offset(left, top),
            size = androidx.compose.ui.geometry.Size(rectSize, rectSize),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(24.dp.toPx()),
            style = Stroke(width = 2.dp.toPx())
        )

        // Animated scan line
        if (isScanning) {
            val lineY = top + (rectSize * scanLineY)
            drawLine(
                color = Color(0xFF00BFA5),
                start = androidx.compose.ui.geometry.Offset(left + 16.dp.toPx(), lineY),
                end = androidx.compose.ui.geometry.Offset(left + rectSize - 16.dp.toPx(), lineY),
                strokeWidth = 2.dp.toPx()
            )
        }
    }
}

@Composable
private fun ScannerControls(
    onBack: () -> Unit,
    uiState: UiState<*>,
    isFlashlightOn: Boolean,
    onToggleFlashlight: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 48.dp)) {
        // Top Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.background(Color.Black.copy(alpha = 0.4f), CircleShape)
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.nav_back), tint = Color.White)
            }
            
            Text(
                text = stringResource(R.string.qr_title),
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            IconButton(
                onClick = onToggleFlashlight,
                modifier = Modifier.background(Color.Black.copy(alpha = 0.4f), CircleShape)
            ) {
                Icon(
                    imageVector = if (isFlashlightOn) Icons.Rounded.FlashlightOff else Icons.Rounded.FlashlightOn, 
                    contentDescription = "Flash", 
                    tint = Color.White
                )
            }
        }

        // Status / Instructions
        Column(
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 64.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val statusText = when (uiState) {
                UiState.Detected -> stringResource(R.string.qr_detected)
                UiState.Processing -> stringResource(R.string.qr_processing)
                is UiState.Error -> stringResource(R.string.qr_invalid)
                else -> stringResource(R.string.qr_hint)
            }
            
            Surface(
                color = Color.Black.copy(alpha = 0.5f),
                shape = RoundedCornerShape(50),
                modifier = Modifier.padding(bottom = 24.dp)
            ) {
                Text(
                    text = statusText,
                    color = if (uiState is UiState.Error) MaterialTheme.colorScheme.error else Color.White,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            
            if (uiState is UiState.Processing || uiState is UiState.Detected) {
                CircularProgressIndicator(color = Color(0xFF00BFA5))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun QrScannerPreview() {
    SmartLensTheme {
        Box(modifier = Modifier.fillMaxSize().background(Color.DarkGray)) {
            ScannerOverlay(isScanning = true)
            ScannerControls(
                onBack = {}, 
                uiState = UiState.Idle,
                isFlashlightOn = false,
                onToggleFlashlight = {}
            )
        }
    }
}
