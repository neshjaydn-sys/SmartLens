package com.smartlens.presentation.screens.scanner

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Message
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.smartlens.R
import com.smartlens.core.common.UiState
import com.smartlens.domain.models.ScanType
import com.smartlens.presentation.components.SmartLensTextField
import com.smartlens.presentation.theme.SmartLensTheme
import com.smartlens.presentation.viewmodel.ScanViewModel
import kotlinx.coroutines.delay

@Composable
fun ScannerScreen(
    initialContent: String? = null,
    initialType: String? = null,
    onNavigateBack: () -> Unit,
    onNavigateToScanCamera: () -> Unit,
    onNavigateToQrScanner: () -> Unit,
    onNavigateToAnalysis: () -> Unit,
    onNavigateToResult: (Long) -> Unit,
    paddingValues: PaddingValues,
    viewModel: ScanViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(initialContent, initialType) {
        if (initialContent != null) {
            viewModel.onContentChange(initialContent)
        }
    }
    
    ScannerScreenContent(
        content = uiState.content,
        initialType = initialType,
        analysisState = uiState.analysisState,
        onContentChange = viewModel::onContentChange,
        onAnalyze = { type -> viewModel.analyze(type.name) },
        onNavigateBack = onNavigateBack,
        onNavigateToScanCamera = onNavigateToScanCamera,
        onNavigateToQrScanner = onNavigateToQrScanner,
        onNavigateToAnalysis = onNavigateToAnalysis,
        onNavigateToResult = onNavigateToResult,
        paddingValues = paddingValues
    )
}

@Composable
private fun ScannerScreenContent(
    content: String,
    initialType: String? = null,
    analysisState: UiState<com.smartlens.domain.models.ScanResult>,
    onContentChange: (String) -> Unit,
    onAnalyze: (ScanType) -> Unit,
    onNavigateBack: () -> Unit,
    onNavigateToScanCamera: () -> Unit,
    onNavigateToQrScanner: () -> Unit,
    onNavigateToAnalysis: () -> Unit,
    onNavigateToResult: (Long) -> Unit,
    paddingValues: PaddingValues
) {
    var selectedType by remember { 
        mutableStateOf(
            try { ScanType.valueOf(initialType ?: "MESSAGE") } catch(e: Exception) { ScanType.MESSAGE }
        ) 
    }
    val isPreview = LocalInspectionMode.current
    var visible by remember { mutableStateOf(isPreview) }

    LaunchedEffect(Unit) {
        if (!isPreview) {
            delay(50)
            visible = true
        }
    }

    LaunchedEffect(analysisState) {
        if (analysisState is UiState.Preparing) {
            onNavigateToAnalysis()
        }
        if (analysisState is UiState.Success) {
            onNavigateToResult(analysisState.data.id)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        modifier = Modifier.padding(paddingValues),
        topBar = {
            ScannerTopBar(onNavigateBack)
        }
    ) { innerPadding ->
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(400)) + slideInVertically(
                initialOffsetY = { 20 },
                animationSpec = tween(400, easing = FastOutSlowInEasing)
            )
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(24.dp),
                verticalArrangement = Arrangement.spacedBy(28.dp)
            ) {
                item {
                    Text(
                        text = stringResource(R.string.scan_title),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = stringResource(R.string.scan_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                item {
                    SourceGrid(
                        selectedType = selectedType,
                        onTypeSelected = { type ->
                            when (type) {
                                ScanType.IMAGE, ScanType.SCREENSHOT -> onNavigateToScanCamera()
                                ScanType.QR -> onNavigateToQrScanner()
                                else -> {
                                    selectedType = type
                                    if (content.isEmpty()) onContentChange("")
                                }
                            }
                        }
                    )
                }

                item {
                    ScannerInputArea(
                        selectedType = selectedType,
                        content = content,
                        onContentChange = onContentChange
                    )
                }

                item {
                    Button(
                        onClick = { onAnalyze(selectedType) },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        enabled = content.isNotBlank() && (analysisState is UiState.Idle || analysisState is UiState.Error),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(
                            text = if (analysisState is UiState.Error) "Retry Analysis" else stringResource(R.string.scan_analyze), 
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    if (analysisState is UiState.Error) {
                        Text(
                            text = analysisState.message,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 12.dp).fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ScannerTopBar(onBack: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
        }
    }
}

@Composable
private fun SourceGrid(
    selectedType: ScanType,
    onTypeSelected: (ScanType) -> Unit
) {
    val items = listOf(
        SourceItem(stringResource(R.string.scan_msg_label), Icons.AutoMirrored.Rounded.Message, ScanType.MESSAGE),
        SourceItem(stringResource(R.string.scan_url_label), Icons.Rounded.Language, ScanType.URL),
        SourceItem(stringResource(R.string.scan_screenshot_label), Icons.Rounded.Screenshot, ScanType.SCREENSHOT),
        SourceItem(stringResource(R.string.qr_title), Icons.Rounded.QrCodeScanner, ScanType.QR),
        SourceItem(stringResource(R.string.scan_job_label), Icons.Rounded.WorkOutline, ScanType.JOB_OFFER),
        SourceItem(stringResource(R.string.scan_inv_label), Icons.Rounded.AccountBalance, ScanType.INVESTMENT_OFFER),
        SourceItem(stringResource(R.string.scan_pay_label), Icons.Rounded.Payments, ScanType.PAYMENT_REQUEST),
        SourceItem(stringResource(R.string.scan_doc_label), Icons.Rounded.Description, ScanType.DOCUMENT),
        SourceItem(stringResource(R.string.scan_other_label), Icons.Rounded.MoreHoriz, ScanType.TEXT)
    )

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionLabel(stringResource(R.string.scan_select_source))
        
        for (i in 0 until items.size step 3) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                for (j in 0 until 3) {
                    val index = i + j
                    if (index < items.size) {
                        SourceChip(
                            item = items[index],
                            isSelected = selectedType == items[index].type,
                            onClick = { onTypeSelected(items[index].type) },
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
        letterSpacing = 1.sp
    )
}

@Composable
private fun SourceChip(
    item: SourceItem,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(84.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(20.dp),
        border = if (!isSelected) androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.1f)) else null
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(8.dp)
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = null,
                tint = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = item.label,
                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun ScannerInputArea(
    selectedType: ScanType,
    content: String,
    onContentChange: (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = when (selectedType) {
                    ScanType.MESSAGE -> stringResource(R.string.scan_msg_label)
                    ScanType.URL -> stringResource(R.string.scan_url_label)
                    ScanType.JOB_OFFER -> stringResource(R.string.scan_job_label)
                    ScanType.INVESTMENT_OFFER -> stringResource(R.string.scan_inv_label)
                    ScanType.PAYMENT_REQUEST -> stringResource(R.string.scan_pay_label)
                    else -> "Details"
                },
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(16.dp))
            
            SmartLensTextField(
                value = content,
                onValueChange = onContentChange,
                label = "",
                placeholder = when (selectedType) {
                    ScanType.MESSAGE -> stringResource(R.string.scan_msg_hint)
                    ScanType.URL -> stringResource(R.string.scan_url_hint)
                    else -> stringResource(R.string.scan_generic_hint)
                },
                minLines = if (selectedType == ScanType.URL) 1 else 8,
                singleLine = selectedType == ScanType.URL
            )
        }
    }
}

private data class SourceItem(val label: String, val icon: ImageVector, val type: ScanType)

@Preview(showBackground = true)
@Composable
private fun ScannerScreenPreview() {
    SmartLensTheme {
        ScannerScreenContent(
            content = "",
            analysisState = UiState.Idle,
            onContentChange = {},
            onAnalyze = {},
            onNavigateBack = {},
            onNavigateToScanCamera = {},
            onNavigateToQrScanner = {},
            onNavigateToAnalysis = {},
            onNavigateToResult = {},
            paddingValues = PaddingValues(0.dp)
        )
    }
}
