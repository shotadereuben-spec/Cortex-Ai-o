package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.viewmodel.CortexTab
import com.example.ui.theme.BlueAccent
import com.example.ui.theme.BluePrimary
import com.example.ui.theme.CortexBorder
import com.example.ui.theme.CortexCard
import com.example.ui.theme.TextMuted

data class NavigationItem(
    val tab: CortexTab,
    val title: String,
    val icon: ImageVector,
    val testTag: String
)

@Composable
fun CortexBottomNavigation(
    activeTab: CortexTab,
    onTabSelected: (CortexTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val items = listOf(
        NavigationItem(CortexTab.CHAT, "Chat", Icons.Default.Forum, "nav_chat"),
        NavigationItem(CortexTab.CODING, "Coding", Icons.Default.Code, "nav_coding"),
        NavigationItem(CortexTab.SEARCH, "Web Search", Icons.Default.Language, "nav_search"),
        NavigationItem(CortexTab.SCHOOL, "School", Icons.Default.School, "nav_school")
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(CortexCard)
            .border(1.dp, CortexBorder)
            .navigationBarsPadding()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        items.forEach { item ->
            val selected = activeTab == item.tab
            val backgroundColor by animateColorAsState(
                targetValue = if (selected) Color(0xFF1E3A8A).copy(alpha = 0.5f) else Color.Transparent,
                animationSpec = tween(200),
                label = "bg_color"
            )
            val contentColor by animateColorAsState(
                targetValue = if (selected) BlueAccent else TextMuted,
                animationSpec = tween(200),
                label = "content_color"
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(backgroundColor)
                    .clickable { onTabSelected(item.tab) }
                    .padding(vertical = 8.dp, horizontal = 4.dp)
                    .testTag(item.testTag),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.title,
                        tint = contentColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = item.title,
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = contentColor,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
