package com.smartlens.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smartlens.presentation.navigation.AppRoutes
import com.smartlens.presentation.theme.SmartLensTheme

@Composable
fun SmartLensBottomBar(
    currentRoute: String?,
    onNavigateToHome: () -> Unit,
    onNavigateToScan: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .padding(horizontal = 24.dp)
            .padding(bottom = 20.dp)
            .navigationBarsPadding()
            .fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = androidx.compose.material3.MaterialTheme.colorScheme.surface,
        shadowElevation = 6.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, androidx.compose.material3.MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
    ) {
        Row(
            modifier = Modifier
                .padding(vertical = 12.dp, horizontal = 16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val items = listOf(
                BottomNavItem(
                    label = "Home",
                    icon = Icons.Rounded.Home,
                    route = AppRoutes.Home.route,
                    onClick = onNavigateToHome
                ),
                BottomNavItem(
                    label = "Scan",
                    icon = Icons.Rounded.QrCodeScanner,
                    route = AppRoutes.ScanCamera.route,
                    onClick = onNavigateToScan
                ),
                BottomNavItem(
                    label = "History",
                    icon = Icons.Rounded.History,
                    route = AppRoutes.History.route,
                    onClick = onNavigateToHistory
                ),
                BottomNavItem(
                    label = "Settings",
                    icon = Icons.Rounded.Person,
                    route = AppRoutes.Settings.route,
                    onClick = onNavigateToSettings
                )
            )

            items.forEach { item ->
                val isSelected = if (item.route == AppRoutes.ScanCamera.route) {
                    currentRoute == AppRoutes.ScanCamera.route || currentRoute == AppRoutes.Scan.route
                } else {
                    currentRoute == item.route
                }
                SmartLensBottomNavItem(
                    item = item,
                    isSelected = isSelected
                )
            }
        }
    }
}

@Composable
private fun SmartLensBottomNavItem(
    item: BottomNavItem,
    isSelected: Boolean
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.9f else 1f,
        animationSpec = spring(
            dampingRatio = 0.75f,
            stiffness = 500f
        ),
        label = "navItemScale"
    )

    val contentColor by animateColorAsState(
        targetValue = if (isSelected) androidx.compose.material3.MaterialTheme.colorScheme.primary else androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(durationMillis = 200),
        label = "navItemColor"
    )

    val backgroundAlpha by animateFloatAsState(
        targetValue = if (isSelected) 0.12f else 0f,
        animationSpec = tween(durationMillis = 200),
        label = "navItemBackgroundAlpha"
    )

    Column(
        modifier = Modifier
            .scale(scale)
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = item.onClick
            )
            .padding(vertical = 4.dp, horizontal = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer.copy(alpha = backgroundAlpha)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = item.label,
                tint = contentColor,
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = item.label,
            color = contentColor,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
        )
    }
}

private data class BottomNavItem(
    val label: String,
    val icon: ImageVector,
    val route: String,
    val onClick: () -> Unit
)

@Preview
@Composable
fun SmartLensBottomBarPreview() {
    SmartLensTheme {
        Box(
            modifier = Modifier
                .background(androidx.compose.material3.MaterialTheme.colorScheme.background)
                .padding(20.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            SmartLensBottomBar(
                currentRoute = AppRoutes.Home.route,
                onNavigateToHome = {},
                onNavigateToScan = {},
                onNavigateToHistory = {},
                onNavigateToSettings = {}
            )
        }
    }
}
