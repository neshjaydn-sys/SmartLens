package com.smartlens.presentation.screens.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Message
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.smartlens.R
import com.smartlens.domain.models.*
import com.smartlens.presentation.components.ScanHistoryItem
import com.smartlens.presentation.theme.SmartLensTheme
import com.smartlens.presentation.viewmodel.HomeViewModel
import kotlinx.coroutines.delay
import java.util.Date

@Composable
fun HomeScreen(
    onNavigateToScan: () -> Unit,
    onNavigateToScanner: () -> Unit,
    onNavigateToQrScanner: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToResult: (Long) -> Unit,
    paddingValues: PaddingValues,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    HomeScreenContent(
        recentScans = uiState.recentScans,
        isSmsShieldEnabled = uiState.isSmsShieldEnabled,
        isCallShieldEnabled = uiState.isCallShieldEnabled,
        isLoading = uiState.isLoading,
        onNavigateToScan = onNavigateToScan,
        onNavigateToScanner = onNavigateToScanner,
        onNavigateToQrScanner = onNavigateToQrScanner,
        onNavigateToHistory = onNavigateToHistory,
        onNavigateToSettings = onNavigateToProfile,
        onNavigateToResult = onNavigateToResult,
        onDeleteScan = viewModel::deleteScan,
        onToggleSmsShield = viewModel::toggleSmsShield,
        onToggleCallShield = viewModel::toggleCallShield,
        paddingValues = paddingValues
    )
}

@Composable
private fun HomeScreenContent(
    recentScans: List<ScanResult>,
    isSmsShieldEnabled: Boolean,
    isCallShieldEnabled: Boolean,
    isLoading: Boolean,
    onNavigateToScan: () -> Unit,
    onNavigateToScanner: () -> Unit,
    onNavigateToQrScanner: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToResult: (Long) -> Unit,
    onDeleteScan: (ScanResult) -> Unit,
    onToggleSmsShield: (Boolean) -> Unit,
    onToggleCallShield: (Boolean) -> Unit,
    paddingValues: PaddingValues
) {
    val isPreview = LocalInspectionMode.current
    var visible by remember { mutableStateOf(isPreview) }

    LaunchedEffect(Unit) {
        if (!isPreview) {
            delay(50)
            visible = true
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        modifier = Modifier.padding(paddingValues)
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
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                item {
                    HomeHeader()
                }

                item {
                    MainSecurityCard(
                        onScan = onNavigateToScan,
                        isProtected = isSmsShieldEnabled && isCallShieldEnabled
                    )
                }

                item {
                    ShieldsSection(
                        isSmsEnabled = isSmsShieldEnabled,
                        isCallEnabled = isCallShieldEnabled,
                        onSmsToggle = onToggleSmsShield,
                        onCallToggle = onToggleCallShield
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        SecondaryActionCard(
                            title = stringResource(R.string.qr_title),
                            icon = Icons.Rounded.QrCodeScanner,
                            modifier = Modifier.weight(1f),
                            onClick = onNavigateToQrScanner
                        )
                        SecondaryActionCard(
                            title = stringResource(R.string.nav_history),
                            icon = Icons.Rounded.History,
                            modifier = Modifier.weight(1f),
                            onClick = onNavigateToHistory
                        )
                    }
                }

                item {
                    QuickActionsSection(
                        onNavigateToScanner = onNavigateToScanner,
                        onNavigateToCamera = onNavigateToScan
                    )
                }

                item {
                    RecentActivitySection(
                        recentScans = recentScans,
                        isLoading = isLoading,
                        onViewAll = onNavigateToHistory,
                        onNavigateToResult = onNavigateToResult,
                        onDeleteScan = onDeleteScan,
                        onStartScan = onNavigateToScan
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(40.dp))
                }
            }
        }
    }
}

@Composable
private fun HomeHeader() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(44.dp),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Icon(
                imageVector = Icons.Rounded.Shield,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(10.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = stringResource(R.string.home_greeting),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = stringResource(R.string.home_active),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                letterSpacing = (-0.5).sp
            )
        }
    }
}

@Composable
private fun MainSecurityCard(onScan: () -> Unit, isProtected: Boolean) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.98f else 1f, label = "cardScale")

    val containerColor = if (isProtected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surface
    }

    val contentColor = if (isProtected) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onScan
            ),
        shape = RoundedCornerShape(24.dp),
        color = containerColor,
        shadowElevation = 3.dp
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = contentColor.copy(alpha = 0.2f),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = contentColor,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.home_security_title),
                            color = contentColor,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isProtected) 
                                stringResource(R.string.home_protection_active) 
                            else 
                                stringResource(R.string.home_protection_inactive),
                            color = contentColor.copy(alpha = 0.7f),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
                
                Text(
                    text = stringResource(R.string.home_security_desc),
                    color = contentColor.copy(alpha = 0.9f),
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 22.sp
                )

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = onScan,
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = MaterialTheme.colorScheme.primary
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = stringResource(R.string.home_run_scan), fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }

@Composable
private fun QuickActionsSection(
    onNavigateToScanner: () -> Unit,
    onNavigateToCamera: () -> Unit
) {
    Column {
        SectionTitle(
            title = stringResource(R.string.home_quick_analysis), 
            subtitle = stringResource(R.string.home_choose_source)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            ActionTile(
                title = stringResource(R.string.scan_msg_label),
                icon = Icons.AutoMirrored.Rounded.Message,
                modifier = Modifier.weight(1f),
                onClick = onNavigateToScanner
            )
            ActionTile(
                title = stringResource(R.string.scan_url_label),
                icon = Icons.Rounded.Language,
                modifier = Modifier.weight(1f),
                onClick = onNavigateToScanner
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            ActionTile(
                title = stringResource(R.string.scan_screenshot_label),
                icon = Icons.Rounded.Image,
                modifier = Modifier.weight(1f),
                onClick = onNavigateToCamera
            )
            ActionTile(
                title = stringResource(R.string.scan_doc_label),
                icon = Icons.Rounded.Description,
                modifier = Modifier.weight(1f),
                onClick = onNavigateToScanner
            )
        }
    }
}

@Composable
private fun ActionTile(
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .heightIn(min = 92.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = RowDefaults.borderStroke
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(10.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun RecentActivitySection(
    recentScans: List<ScanResult>,
    isLoading: Boolean,
    onViewAll: () -> Unit,
    onNavigateToResult: (Long) -> Unit,
    onDeleteScan: (ScanResult) -> Unit,
    onStartScan: () -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SectionTitle(
                title = stringResource(R.string.home_recent_checks), 
                subtitle = stringResource(R.string.home_trust_history)
            )
            TextButton(onClick = onViewAll) {
                Text(text = stringResource(R.string.home_view_all), fontWeight = FontWeight.Bold)
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(14.dp))
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        when {
            isLoading -> {
                Box(modifier = Modifier.fillMaxWidth().height(120.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(24.dp))
                }
            }
            recentScans.isEmpty() -> {
                EmptyStateCard(onStartScan = onStartScan)
            }
            else -> {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    recentScans.forEach { scan ->
                        ScanHistoryItem(
                            scan = scan,
                            onClick = { onNavigateToResult(scan.id) },
                            onDelete = { onDeleteScan(scan) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyStateCard(onStartScan: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = RowDefaults.borderStroke
    ) {
        Column(
            modifier = Modifier.padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                Icons.Rounded.History,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.home_no_history),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = stringResource(R.string.home_no_history_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun SectionTitle(title: String, subtitle: String) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private object RowDefaults {
    val borderStroke @Composable get() = androidx.compose.foundation.BorderStroke(
        width = 1.dp,
        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f)
    )
}

@Composable
private fun SecondaryActionCard(
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .heightIn(min = 64.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = RowDefaults.borderStroke,
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
@Composable
private fun ShieldsSection(
    isSmsEnabled: Boolean,
    isCallEnabled: Boolean,
    onSmsToggle: (Boolean) -> Unit,
    onCallToggle: (Boolean) -> Unit
) {
    Column {
        SectionTitle(
            title = stringResource(R.string.home_shields_title),
            subtitle = if (isSmsEnabled && isCallEnabled) 
                stringResource(R.string.home_protection_active) 
            else 
                stringResource(R.string.home_protection_inactive)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
            border = RowDefaults.borderStroke
        ) {
            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                ShieldRow(
                    title = stringResource(R.string.home_sms_shield),
                    desc = stringResource(R.string.home_sms_shield_desc),
                    icon = Icons.AutoMirrored.Rounded.Message,
                    isEnabled = isSmsEnabled,
                    onToggle = onSmsToggle
                )
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 24.dp),
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.05f)
                )
                ShieldRow(
                    title = stringResource(R.string.home_call_shield),
                    desc = stringResource(R.string.home_call_shield_desc),
                    icon = Icons.Rounded.PhoneInTalk,
                    isEnabled = isCallEnabled,
                    onToggle = onCallToggle
                )
            }
        }
    }
}

@Composable
private fun ShieldRow(
    title: String,
    desc: String,
    icon: ImageVector,
    isEnabled: Boolean,
    onToggle: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = (if (isEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline).copy(alpha = 0.1f),
            modifier = Modifier.size(42.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(10.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = desc,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = isEnabled,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = MaterialTheme.colorScheme.primary
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    val sampleScans = listOf(
        ScanResult(
            id = 1L,
            content = "http://suspicious-link.com/login",
            contentType = "website",
            riskScore = 85,
            riskLevel = RiskLevel.HIGH_RISK,
            threatCategory = ThreatCategory.PHISHING,
            timestamp = Date(),
            signals = emptyList(),
            structuredEvidence = emptyList(),
            aiExplanation = "Detected phishing patterns.",
            recommendedAction = "Do not click"
        )
    )

    SmartLensTheme {
        HomeScreenContent(
            recentScans = sampleScans,
            isSmsShieldEnabled = true,
            isCallShieldEnabled = false,
            isLoading = false,
            onNavigateToScan = {},
            onNavigateToScanner = {},
            onNavigateToQrScanner = {},
            onNavigateToHistory = {},
            onNavigateToSettings = {},
            onNavigateToResult = {},
            onDeleteScan = {},
            onToggleSmsShield = {},
            onToggleCallShield = {},
            paddingValues = PaddingValues(0.dp)
        )
    }
}
