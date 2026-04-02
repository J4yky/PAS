package com.example.planer_aktywnosci_studenckiej.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.planer_aktywnosci_studenckiej.data.model.ActivityType

@Composable
fun ActivityTag(
    type: ActivityType,
    modifier: Modifier = Modifier
) {

    val containerColor = when(type) {
        ActivityType.TEST -> Color(0xFFFFEBEE)
        ActivityType.EXAM -> Color(0xFFB71C1C)
        ActivityType.PROJECT -> Color(0xFFE8F5E9)
        ActivityType.REPORT -> Color(0xFFFFF3E0)
        ActivityType.CONSULTATION -> Color(0xFFE3F2FD)
        ActivityType.OTHER -> MaterialTheme.colorScheme.secondaryContainer
    }

    val contentColor = when(type) {
        ActivityType.EXAM -> Color.White
        ActivityType.TEST -> Color(0xFFC62828)
        ActivityType.PROJECT -> Color(0xFF2E7D32)
        ActivityType.REPORT -> Color(0xFFE65100)
        ActivityType.CONSULTATION -> Color(0xFF1565C0)
        else -> MaterialTheme.colorScheme.onSecondaryContainer
    }

    Surface(
        color = containerColor,
        shape = RoundedCornerShape(4.dp),
        modifier = Modifier.padding(start = 8.dp)
    ) {
        Text(
            text = type.displayName.uppercase(),
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            fontWeight = FontWeight.ExtraBold,
            color = contentColor
        )
    }
}