package com.smartlens.presentation.screens.profile

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Assignment
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.smartlens.R
import com.smartlens.domain.models.SecurityStatus
import com.smartlens.domain.models.User
import com.smartlens.presentation.state.ProfileUiState
import com.smartlens.presentation.theme.SmartLensTheme
import com.smartlens.presentation.screens.profile.ProfileViewModel
import kotlinx.coroutines.delay

@Composable
fun SettingsScreen(
    paddingValues: PaddingValues,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var showPrivacyDialog by remember { mutableStateOf(false) }

    SettingsScreenContent(
        uiState = uiState,
        onSignOut = viewModel::signOut,
        onShowPrivacy = { showPrivacyDialog = true },
        paddingValues = paddingValues
    )

    if (showPrivacyDialog) {
        PrivacyDialog(onDismiss = { showPrivacyDialog = false })
    }
}

@Composable
private fun SettingsScreenContent(
    uiState: ProfileUiState,
    onSignOut: () -> Unit,
    onShowPrivacy: () -> Unit,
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
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                item {
                    SettingsHeader(uiState.user)
                }

                item {
                    SecurityStats(uiState.totalScans, uiState.threatsDetected)
                }

                item {
                    SettingsSection(
                        title = stringResource(R.string.settings_section_account),
                        items = listOf(
                            SettingsItemData(stringResource(R.string.settings_personal), Icons.Rounded.Person),
                            SettingsItemData(stringResource(R.string.settings_account), Icons.Rounded.Lock),
                            SettingsItemData(stringResource(R.string.settings_sign_out), Icons.AutoMirrored.Rounded.Logout, color = MaterialTheme.colorScheme.error, onClick = onSignOut)
                        )
                    )
                }

                item {
                    SettingsSection(
                        title = stringResource(R.string.settings_section_security),
                        items = listOf(
                            SettingsItemData(stringResource(R.string.settings_pref), Icons.Rounded.Security),
                            SettingsItemData(stringResource(R.string.settings_notif), Icons.Rounded.Notifications),
                            SettingsItemData(stringResource(R.string.settings_privacy), Icons.Rounded.PrivacyTip, onClick = onShowPrivacy)
                        )
                    )
                }

                item {
                    SettingsSection(
                        title = stringResource(R.string.settings_section_about),
                        items = listOf(
                            SettingsItemData(stringResource(R.string.settings_policy), Icons.Rounded.Description),
                            SettingsItemData(stringResource(R.string.settings_terms), Icons.AutoMirrored.Rounded.Assignment),
                            SettingsItemData(stringResource(R.string.settings_version), Icons.Rounded.Info)
                        )
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(80.dp))
                }
            }
        }
    }
}

@Composable
private fun SettingsHeader(user: User?) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
        modifier = Modifier
            .size(64.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primary.copy(alpha = 0.7f))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = user?.name?.firstOrNull()?.toString() ?: "U",
                color = Color.White,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column {
            Text(
                text = user?.name ?: "User Name",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = user?.email ?: "user@example.com",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            StatusBadge(user?.securityStatus ?: SecurityStatus.PROTECTED)
        }
    }
}

@Composable
private fun StatusBadge(status: SecurityStatus) {
    val (color, text) = when (status) {
        SecurityStatus.PROTECTED -> MaterialTheme.colorScheme.primary to "Protected"
        SecurityStatus.RISK_DETECTED -> MaterialTheme.colorScheme.error to "Risk Detected"
        SecurityStatus.SCAN_REQUIRED -> Color(0xFFF18A67) to "Scan Required"
    }

    Surface(
        color = color.copy(alpha = 0.12f),
        shape = RoundedCornerShape(50),
        modifier = Modifier.height(24.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = text,
                color = color,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun SecurityStats(totalScans: Int, threatsDetected: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        StatCard(
            label = "Total Scans",
            value = totalScans.toString(),
            icon = Icons.Rounded.Shield,
            modifier = Modifier.weight(1f)
        )
        StatCard(
            label = "Threats",
            value = threatsDetected.toString(),
            icon = Icons.Rounded.Warning,
            iconColor = MaterialTheme.colorScheme.error,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun StatCard(
    label: String,
    value: String,
    icon: ImageVector,
    iconColor: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(24.dp)
            )
            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SettingsSection(
    title: String,
    items: List<SettingsItemData>
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 4.dp)
        )
        Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
        ) {
            Column {
                items.forEachIndexed { index, item ->
                    SettingsItem(item)
                    if (index < items.size - 1) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 20.dp),
                            thickness = 0.5.dp,
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsItem(data: SettingsItemData) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = data.onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = data.icon,
            contentDescription = null,
            tint = data.color,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = data.text,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = if (data.color == MaterialTheme.colorScheme.error) data.color else MaterialTheme.colorScheme.onBackground
        )
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
            modifier = Modifier.size(20.dp)
        )
    }
}

private data class SettingsItemData(
    val text: String,
    val icon: ImageVector,
    val color: Color = Color.Unspecified,
    val onClick: () -> Unit = {}
)

@Composable
private fun PrivacyDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Privacy & Data Security",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                PrivacyItem("Local Storage", "Your check history is stored securely on this device.")
                PrivacyItem("Remote Analysis", "Only the content you choose to analyze is sent to our secure intelligence engine.")
                PrivacyItem("Retention", "We do not store your analyzed content after the result is generated.")
                PrivacyItem("User Control", "You can delete individual checks or clear your entire history at any time.")
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Got it")
            }
        },
        shape = RoundedCornerShape(20.dp),
        containerColor = MaterialTheme.colorScheme.surface
    )
}

@Composable
private fun PrivacyItem(title: String, description: String) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsScreenPreview() {
    SmartLensTheme {
        SettingsScreenContent(
            uiState = ProfileUiState(
                user = User("1", "Smart User", "user@smartlens.ai"),
                totalScans = 124,
                threatsDetected = 12
            ),
            onSignOut = {},
            onShowPrivacy = {},
            paddingValues = PaddingValues(0.dp)
        )
    }
}
