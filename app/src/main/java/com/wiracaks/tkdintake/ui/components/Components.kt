package com.wiracaks.tkdintake.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wiracaks.tkdintake.model.FlagSeverity
import com.wiracaks.tkdintake.model.ValidationFlag
import com.wiracaks.tkdintake.ui.theme.SportAmber
import com.wiracaks.tkdintake.ui.theme.SportBorder
import com.wiracaks.tkdintake.ui.theme.SportCyan
import com.wiracaks.tkdintake.ui.theme.SportEmerald
import com.wiracaks.tkdintake.ui.theme.SportRed
import com.wiracaks.tkdintake.ui.theme.SportSurface
import com.wiracaks.tkdintake.ui.theme.SportSurfaceVariant
import com.wiracaks.tkdintake.ui.theme.TextPrimary
import com.wiracaks.tkdintake.ui.theme.TextSecondary

@Composable
fun SportCard(
    modifier: Modifier = Modifier,
    borderColor: Color = SportBorder,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SportSurface),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            content = content
        )
    }
}

@Composable
fun StatusBadge(
    text: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = accent.copy(alpha = 0.14f),
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.5f))
    ) {
        Text(
            text = text,
            color = accent,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun MacroProgressRow(
    label: String,
    value: Int,
    target: Int,
    unit: String,
    color: Color
) {
    val ratio = if (target > 0) value.toFloat() / target.toFloat() else 0f
    val pct = (ratio * 100).toInt()
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Text(
                text = "$value / $target $unit ($pct%)",
                color = if (pct >= 100) SportEmerald else TextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { ratio.coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(999.dp)),
            color = if (pct > 115) SportAmber else color,
            trackColor = SportSurfaceVariant
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuickMacroInput(
    label: String,
    value: Int,
    unit: String,
    target: Int,
    accent: Color,
    chips: List<Int>,
    onValueChange: (String) -> Unit,
    onDelta: (Int) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(accent)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(label, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
            Text(
                text = "Target: $target $unit",
                color = TextSecondary,
                fontSize = 11.sp
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = if (value == 0) "" else value.toString(),
            onValueChange = onValueChange,
            placeholder = { Text("0 $unit", color = Color(0xFF6B7280)) },
            suffix = { Text(unit, color = TextSecondary, fontSize = 13.sp) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = accent,
                unfocusedBorderColor = SportBorder,
                focusedContainerColor = SportSurfaceVariant.copy(alpha = 0.5f),
                unfocusedContainerColor = SportSurfaceVariant.copy(alpha = 0.35f),
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
            ),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            chips.forEach { d ->
                val text = if (d > 0) "+$d" else "$d"
                val isNeg = d < 0
                OutlinedButton(
                    onClick = { onDelta(d) },
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    border = BorderStroke(
                        1.dp,
                        if (isNeg) SportRed.copy(alpha = 0.45f) else accent.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier.height(32.dp)
                ) {
                    Text(
                        text = "$text$unit",
                        color = if (isNeg) SportRed else accent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
fun CounterRow(
    title: String,
    subtitle: String,
    count: Int,
    unitLabel: String,
    accent: Color,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(SportSurfaceVariant.copy(alpha = 0.45f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = TextSecondary, fontSize = 11.sp)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(
                onClick = onDecrement,
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(0.dp),
                border = BorderStroke(1.dp, SportBorder),
                modifier = Modifier.size(34.dp)
            ) {
                Icon(Icons.Rounded.Remove, contentDescription = "Kurangi", tint = TextPrimary, modifier = Modifier.size(16.dp))
            }
            Text(
                text = "$count $unitLabel",
                color = accent,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
            OutlinedButton(
                onClick = onIncrement,
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(0.dp),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.7f)),
                modifier = Modifier.size(34.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Tambah", tint = accent, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
fun ValidationPanel(flags: List<ValidationFlag>) {
    if (flags.isEmpty()) return
    val blocks = flags.filter { it.severity == FlagSeverity.BLOCK }
    val warnings = flags.filter { it.severity == FlagSeverity.WARNING }
    val hasBlock = blocks.isNotEmpty()
    val accent = if (hasBlock) SportRed else SportAmber

    SportCard(borderColor = accent.copy(alpha = 0.7f)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = if (hasBlock) Icons.Rounded.Error else Icons.Rounded.Warning,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (hasBlock) "Validasi Diblokir (${blocks.size} error)" else "Peringatan (${warnings.size})",
                color = accent,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        flags.forEach { flag ->
            val fc = if (flag.severity == FlagSeverity.BLOCK) SportRed else SportAmber
            Text(
                text = "• ${flag.message}",
                color = fc.copy(alpha = 0.95f),
                fontSize = 12.sp,
                lineHeight = 17.sp,
                modifier = Modifier.padding(vertical = 2.dp)
            )
        }
    }
}

@Composable
fun sectionTitle(text: String, color: Color = SportCyan) {
    Text(
        text = text.uppercase(),
        color = color,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp
    )
}
