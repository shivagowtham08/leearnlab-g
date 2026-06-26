package com.learnlab.g.ui.lesson.battery

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
 * Bottom control rail. All buttons share one height (76 dp) and equal spacing, sized for
 * classroom touch. No per-frame animation here — each button is a plain controller call.
 */
@Composable
fun BatteryControls(
    switchOn: Boolean,
    onToggleSwitch: () -> Unit,
    onFlipA: () -> Unit,
    onFlipB: () -> Unit,
    onSwap: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFFF1F3F7))
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LabButton(
            text = if (switchOn) "Switch: ON" else "Switch: OFF",
            container = if (switchOn) Color(0xFF2E7D32) else Color(0xFF455A64),
            onClick = onToggleSwitch,
            modifier = Modifier.weight(1f)
        )
        LabButton("Flip Cell A", Color(0xFF1565C0), onFlipA, Modifier.weight(1f))
        LabButton("Flip Cell B", Color(0xFF1565C0), onFlipB, Modifier.weight(1f))
        LabButton("Swap Cells", Color(0xFF6A1B9A), onSwap, Modifier.weight(1f))
        LabButton("Reset", Color(0xFFB0461F), onReset, Modifier.weight(1f))
    }
}

@Composable
private fun LabButton(
    text: String,
    container: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(76.dp),
        shape = RoundedCornerShape(14.dp),
        contentPadding = PaddingValues(horizontal = 12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = container)
    ) {
        Text(text, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
    }
}
