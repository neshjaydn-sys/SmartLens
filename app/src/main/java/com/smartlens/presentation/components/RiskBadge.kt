package com.smartlens.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.smartlens.domain.models.RiskLevel
import com.smartlens.presentation.theme.*

@Composable
fun RiskBadge(
    riskLevel: RiskLevel,
    modifier: Modifier = Modifier
) {
    val (backgroundColor, textColor) = when (riskLevel) {
        RiskLevel.SAFE -> StatusSafe to Color.White
        RiskLevel.WARNING -> StatusWarning to Color.DarkGray
        RiskLevel.HIGH_RISK -> StatusRisk to Color.White
        RiskLevel.CRITICAL -> StatusCritical to Color.White
    }

    Box(
        modifier = modifier
            .clip(MaterialTheme.shapes.small)
            .background(backgroundColor)
            .padding(horizontal = SmartLensDesignTokens.spacing.small, vertical = SmartLensDesignTokens.spacing.extraSmall)
    ) {
        Text(
            text = riskLevel.name.replace("_", " "),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = textColor
        )
    }
}
