package com.smartlens.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.smartlens.domain.models.RiskLevel
import com.smartlens.presentation.theme.*

@Composable
fun RiskScoreCard(
    score: Int,
    level: RiskLevel,
    modifier: Modifier = Modifier
) {
    val scoreColor = when (level) {
        RiskLevel.SAFE -> StatusSafe
        RiskLevel.WARNING -> StatusWarning
        RiskLevel.HIGH_RISK -> StatusRisk
        RiskLevel.CRITICAL -> StatusCritical
    }

    SmartLensCard(
        modifier = modifier.fillMaxWidth(),
        elevation = SmartLensDesignTokens.elevation.level2
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = score.toString(),
                style = MaterialTheme.typography.displayLarge,
                fontWeight = FontWeight.Black,
                color = scoreColor
            )
            
            Text(
                text = level.name.replace("_", " "),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = scoreColor
            )

            Spacer(modifier = Modifier.height(SmartLensDesignTokens.spacing.medium))

            LinearProgressIndicator(
                progress = { score / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),
                color = scoreColor,
                trackColor = scoreColor.copy(alpha = 0.2f),
                strokeCap = StrokeCap.Round,
            )
        }
    }
}
