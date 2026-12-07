package com.mcpemcje.launcher

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val McBg = Color(0xFFFBF4E8)
val McCard = Color(0xFFF1E4D0)
val McCard2 = Color(0xFFE6D3B8)
val McTerra = Color(0xFFC95A2B)
val McTerraLight = Color(0xFFE2814F)
val McTerraDark = Color(0xFFA84520)
val McText = Color(0xFF2B1810)
val McMuted = Color(0xFF7A6A5C)
val McCardShape = RoundedCornerShape(24.dp)
val McPill = RoundedCornerShape(50)

@Composable
fun PillChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .clip(McPill)
            .background(if (selected) McTerra else McCard, McPill)
            .clickable { onClick() }
            .padding(horizontal = 18.dp, vertical = 9.dp)
    ) {
        Text(
            label,
            color = if (selected) Color.White else McText,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun SectionCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxWidth().background(McCard, McCardShape).padding(20.dp),
        content = content
    )
}

@Composable
fun SwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = McText, fontSize = 16.sp, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedTrackColor = McTerra,
                checkedThumbColor = Color.White,
                checkedBorderColor = McTerra,
                uncheckedTrackColor = McCard2,
                uncheckedThumbColor = McMuted,
                uncheckedBorderColor = McMuted
            )
        )
    }
}
