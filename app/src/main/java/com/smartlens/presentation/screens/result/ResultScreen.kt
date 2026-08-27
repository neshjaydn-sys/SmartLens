package com.smartlens.presentation.screens.result

import android.content.Intent
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.smartlens.R
import com.smartlens.domain.models.*
import com.smartlens.presentation.components.*
import com.smartlens.presentation.state.ResultUiState
import com.smartlens.presentation.theme.SmartLensTheme
import com.smartlens.presentation.theme.StatusCritical
import com.smartlens.presentation.theme.StatusRisk
import com.smartlens.presentation.theme.StatusSafe
import com.smartlens.presentation.theme.StatusWarning
import com.smartlens.presentation.viewmodel.ResultViewModel
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ResultScreen(
    scanId: Long,
    onNavigateBack: () -> Unit,
    onNavigateToHome: () -> Unit,
    viewModel: ResultViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val locale = LocalConfiguration.current.locales[0]
    val dateFormat = remember(locale) {
        SimpleDateFormat("MMMM dd, yyyy 'at' HH:mm", locale)
    }

    LaunchedEffect(key1 = scanId) {
        viewModel.loadScanResult(scanId)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        when (val state = uiState) {
            is ResultUiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(24.dp))
                }
            }
            is ResultUiState.Error -> {
                ErrorState(message = state.message, onBack = onNavigateBack)
            }
            is ResultUiState.Success -> {
                ResultContent(
                    scan = state.scanResult,
                    dateFormat = dateFormat,
                    onBack = onNavigateBack,
                    onDone = onNavigateToHome,
                    paddingValues = padding
                )
            }
        }
    }
}

@Composable
private fun ResultContent(
    scan: ScanResult,
    dateFormat: SimpleDateFormat,
    onBack: () -> Unit,
    onDone: () -> Unit,
    paddingValues: PaddingValues
) {
    val context = LocalContext.current
    val isInspectionMode = LocalInspectionMode.current
    var visible by remember { mutableStateOf(isInspectionMode) }

    val onShare = {
        val shareText = "SmartLens Report\nResult: ${scan.riskLevel.name}\nScore: ${scan.riskScore}\nAssessment: ${scan.aiExplanation}\n\nStay safe with SmartLens."
        val sendIntent: Intent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, shareText)
            type = "text/plain"
        }
        val shareIntent = Intent.createChooser(sendIntent, null)
        context.startActivity(shareIntent)
    }

    LaunchedEffect(Unit) {
        if (!isInspectionMode) {
            delay(50)
            visible = true
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(500)) + slideInVertically(
            initialOffsetY = { 30 },
            animationSpec = tween(500, easing = FastOutSlowInEasing)
        )
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item {
                ResultHeader(onBack, onShare)
            }

            // WHAT DID WE FIND?
            item {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    SectionLabel(stringResource(R.string.report_section_find))
                    DominantRiskCard(scan.riskScore, scan.riskLevel, scan.confidence, scan.verificationStatus)
                }
            }

            // WHY? (Evidence & Signals)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    SectionLabel(stringResource(R.string.report_section_why))
                    VerdictSummary(scan.threatCategory, scan.contentType, scan.aiExplanation)
                    
                    if (scan.signals.isNotEmpty()) {
                        SignalsSection(scan.signals)
                    }
                }
            }

            // HOW CONFIDENT ARE WE? (Verification & Confidence)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    SectionLabel(stringResource(R.string.report_section_confidence))
                    ConfidenceSection(scan.confidence, scan.verificationStatus, scan.uncertainties)
                    
                    if (scan.structuredEvidence.isNotEmpty()) {
                        EvidenceSection(scan.structuredEvidence)
                    }
                }
            }

            // WHAT SHOULD YOU DO?
            item {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    SectionLabel(stringResource(R.string.report_section_action))
                    ActionCard(scan.recommendedAction, scan.riskLevel)
                }
            }

            item {
                FeedbackSection()
            }

            item {
                SmartLensPrimaryButton(
                    text = stringResource(R.string.report_back_home),
                    onClick = onDone
                )
            }

            item {
                Text(
                    text = stringResource(R.string.report_disclaimer),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Spacer(modifier = Modifier.height(40.dp))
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
private fun ResultHeader(onBack: () -> Unit, onShare: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.background(MaterialTheme.colorScheme.surface, CircleShape).size(40.dp)
        ) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = stringResource(R.string.report_title),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f)
        )
        IconButton(
            onClick = onShare,
            modifier = Modifier.background(MaterialTheme.colorScheme.surface, CircleShape).size(40.dp)
        ) {
            Icon(Icons.Rounded.Share, contentDescription = "Share", modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun DominantRiskCard(score: Int, level: RiskLevel, confidence: Int, verificationStatus: VerificationStatus) {
    val levelColor = when (level) {
        RiskLevel.SAFE -> StatusSafe
        RiskLevel.WARNING -> StatusWarning
        RiskLevel.HIGH_RISK -> StatusRisk
        RiskLevel.CRITICAL -> StatusCritical
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    progress = { score / 100f },
                    modifier = Modifier.size(140.dp),
                    color = levelColor,
                    strokeWidth = 10.dp,
                    trackColor = levelColor.copy(alpha = 0.1f),
                    strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = score.toString(),
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Surface(
                color = levelColor.copy(alpha = 0.12f),
                shape = RoundedCornerShape(50),
                modifier = Modifier.heightIn(min = 36.dp)
            ) {
                Text(
                    text = level.name.replace("_", " "),
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                    color = levelColor,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Black
                )
            }
        }
    }
}

@Composable
private fun ConfidenceSection(confidence: Int, status: VerificationStatus, uncertainties: List<String>) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Analytics,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = stringResource(R.string.report_confidence_label, confidence),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            val statusText = when (status) {
                VerificationStatus.VERIFIED -> "Findings are verified by multiple signals."
                VerificationStatus.UNVERIFIED -> "Signals are present but could not be independently verified."
                VerificationStatus.INFERRED -> "Findings are inferred from context and patterns."
                VerificationStatus.CONTRADICTED -> "Findings are contradicted by some evidence."
                VerificationStatus.UNKNOWN -> "Verification status is unknown."
            }
            
            Text(
                text = statusText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            if (uncertainties.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Areas of uncertainty",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                uncertainties.forEach { uncertainty ->
                    Row(
                        modifier = Modifier.padding(top = 4.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(text = "•", modifier = Modifier.padding(end = 8.dp))
                        Text(
                            text = uncertainty,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VerdictSummary(category: ThreatCategory, type: String, explanation: String) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            InfoCard(
                label = "Category",
                value = category.name.lowercase().replaceFirstChar { it.uppercase() },
                icon = Icons.Rounded.Label,
                modifier = Modifier.weight(1f)
            )
            InfoCard(
                label = "Source",
                value = type.lowercase().replaceFirstChar { it.uppercase() },
                icon = Icons.Rounded.Source,
                modifier = Modifier.weight(1f)
            )
        }
        
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = stringResource(R.string.report_verdict_label),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = explanation,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 22.sp
                )
            }
        }
    }
}

@Composable
private fun InfoCard(label: String, value: String, icon: ImageVector, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }
    }
}

@Composable
private fun SignalsSection(signals: List<RiskSignal>) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        signals.forEach { signal ->
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = when (signal.severity) {
                    RiskLevel.SAFE -> StatusSafe.copy(alpha = 0.08f)
                    RiskLevel.WARNING -> StatusWarning.copy(alpha = 0.08f)
                    else -> StatusCritical.copy(alpha = 0.08f)
                }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = when (signal.severity) {
                            RiskLevel.SAFE -> Icons.Rounded.CheckCircle
                            RiskLevel.WARNING -> Icons.Rounded.Warning
                            else -> Icons.Rounded.Dangerous
                        },
                        contentDescription = null,
                        tint = when (signal.severity) {
                            RiskLevel.SAFE -> StatusSafe
                            RiskLevel.WARNING -> StatusWarning
                            else -> StatusCritical
                        },
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = signal.type.name.replace("_", " "),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (signal.isDeterministic) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f),
                                    shape = CircleShape
                                ) {
                                    Text(
                                        text = "DETERMINISTIC",
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Black,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                }
                            }
                        }
                        Text(
                            text = signal.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Source: ${signal.source}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EvidenceSection(evidence: List<AnalysisEvidence>) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        evidence.forEach { item ->
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = androidx.compose.foundation.BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.FactCheck,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = item.type.name,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = item.content,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Source: ${item.source}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun ActionCard(action: String, riskLevel: RiskLevel) {
    val containerColor = when (riskLevel) {
        RiskLevel.SAFE -> MaterialTheme.colorScheme.primary
        RiskLevel.WARNING -> StatusWarning
        RiskLevel.HIGH_RISK -> StatusRisk
        RiskLevel.CRITICAL -> StatusCritical
    }
    
    val contentColor = Color.White

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = containerColor,
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.VerifiedUser, 
                    contentDescription = null, 
                    tint = contentColor, 
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = stringResource(R.string.report_next_step), 
                    color = contentColor, 
                    style = MaterialTheme.typography.titleSmall, 
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = action,
                color = contentColor,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black,
                lineHeight = 24.sp
            )
        }
    }
}

@Composable
private fun ErrorState(message: String, onBack: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(64.dp))
        Spacer(modifier = Modifier.height(24.dp))
        Text("Oops! Something went wrong", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(text = message, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(32.dp))
        Button(onClick = onBack) {
            Text(text = "Go Back")
        }
    }
}

@Composable
private fun FeedbackSection() {
    var feedbackSubmitted by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (!feedbackSubmitted) {
                Text(
                    text = "Was this assessment helpful?",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        onClick = { feedbackSubmitted = true },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.ThumbUp, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Yes")
                    }
                    OutlinedButton(
                        onClick = { feedbackSubmitted = true },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.ThumbDown, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Not quite")
                    }
                }
            } else {
                Text(
                    text = "Thank you for your feedback!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
    @Preview(showBackground = true)
@Composable
private fun ResultScreenPreview() {
    SmartLensTheme {
        ResultContent(
            scan = ScanResult(
                riskScore = 85,
                riskLevel = RiskLevel.HIGH_RISK,
                threatCategory = ThreatCategory.PHISHING,
                contentType = "website",
                aiExplanation = "This URL mimics a known banking portal. It has several suspicious redirections and an unverified SSL certificate.",
                signals = listOf(
                    RiskSignal(
                        type = RiskSignalType.SUSPICIOUS_URL,
                        severity = RiskLevel.CRITICAL,
                        description = "Suspicious redirect detected by local engine.",
                        isDeterministic = true,
                        confidence = 98,
                        source = "Deterministic Detector"
                    )
                ),
                structuredEvidence = listOf(
                    AnalysisEvidence("1", EvidenceType.URL_ANALYSIS, "Server hosted in known risk zone", "Registry", 90, VerificationStatus.VERIFIED)
                ),
                recommendations = listOf(
                    Recommendation("Do not enter any credentials and close the tab immediately.", 1)
                ),
                recommendedAction = "Do not enter money or sensitive information until independently verified.",
                uncertainties = listOf("Origin of registration", "SSL Issuer consistency"),
                confidence = 75,
                verificationStatus = VerificationStatus.UNVERIFIED,
                content = "http://mybank-login-secure.xyz"
            ),
            dateFormat = SimpleDateFormat("MMM dd", Locale.US),
            onBack = {},
            onDone = {},
            paddingValues = PaddingValues(0.dp)
        )
    }
}
