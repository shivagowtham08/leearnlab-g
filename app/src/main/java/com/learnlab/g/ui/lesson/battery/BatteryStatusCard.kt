package com.learnlab.g.ui.lesson.battery

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Right-hand status card. Recomposes ONLY when [state] changes (bulb / voltage / message).
 */
@Composable
fun BatteryStatusCard(
    state: BatteryExperimentState,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFFFFFFFF))
            .padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Circuit Status", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A2330))

        // Bulb indicator
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(if (state.bulbOn) Color(0xFFFFC107) else Color(0xFFB0BEC5))
            )
            Spacer(Modifier.size(12.dp))
            Text(
                if (state.bulbOn) "Bulb: ON" else "Bulb: OFF",
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF263238)
            )
        }

        CardDivider()

        StatRow("Voltage", state.voltageText)
        StatRow("Switch", if (state.switchOn) "Closed" else "Open")
        StatRow("Cells", if (state.cellsAiding) "Aiding (series)" else "Opposing")

        CardDivider()

        Text(
            state.statusMessage,
            fontSize = 18.sp,
            lineHeight = 25.sp,
            color = Color(0xFF37474F)
        )
    }
}

@Composable
private fun StatRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 18.sp, color = Color(0xFF607D8B))
        Text(value, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1A2330))
    }
}

@Composable
private fun CardDivider() {
    Box(
        Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(Color(0xFFE3E8EF))
    )
}
