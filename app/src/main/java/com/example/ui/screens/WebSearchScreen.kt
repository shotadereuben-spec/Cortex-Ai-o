package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.TravelExplore
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.WebSearchEntity
import com.example.ui.theme.BlueAccent
import com.example.ui.theme.BlueCyan
import com.example.ui.theme.BlueDark
import com.example.ui.theme.BluePrimary
import com.example.ui.theme.CortexBorder
import com.example.ui.theme.CortexCard
import com.example.ui.theme.CortexDark
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun WebSearchScreen(
    searches: List<WebSearchEntity>,
    isSearching: Boolean,
    selectedMode: String,
    isSpeaking: Boolean,
    currentlySpeakingId: String?,
    onSelectMode: (String) -> Unit,
    onSearch: (String) -> Unit,
    onToggleSpeak: (text: String, id: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    val context = LocalContext.current

    val searchModes = listOf(
        "All Web & Live",
        "Wikipedia Knowledge",
        "Google & Chrome"
    )

    val trendingTopics = listOf(
        "🌐 AI & LLM Breakthroughs 2026",
        "📚 Wikipedia: Theory of Relativity",
        "⚡ Google Chrome Web Capabilities",
        "🇳🇬 Tech Innovations in Nigeria",
        "🚀 Latest James Webb Space Discoveries"
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(CortexDark)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            // Header
            Column {
                Text(
                    text = "Web Search & Live Updates",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Live intelligence synthesized from Google Search, Chrome Web, and Wikipedia encyclopedic knowledge.",
                    fontSize = 13.sp,
                    color = TextSecondary
                )
            }
        }

        item {
            // Search Mode Tabs
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(searchModes) { mode ->
                    val isSelected = selectedMode == mode
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) Color(0xFF1E3A8A) else CortexCard)
                            .border(
                                1.dp,
                                if (isSelected) BluePrimary else CortexBorder,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { onSelectMode(mode) }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = when (mode) {
                                    "Wikipedia Knowledge" -> Icons.Default.Public
                                    "Google & Chrome" -> Icons.Default.Language
                                    else -> Icons.Default.TravelExplore
                                },
                                contentDescription = null,
                                tint = if (isSelected) BlueCyan else TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = mode,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) BlueCyan else TextSecondary
                            )
                        }
                    }
                }
            }
        }

        item {
            // Search Input Box Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(CortexCard)
                    .border(1.dp, CortexBorder, RoundedCornerShape(18.dp))
                    .padding(16.dp)
            ) {
                Column {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(
                                text = "Search Google, Wikipedia, or ask for live updates...",
                                fontSize = 13.sp,
                                color = TextMuted
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("web_search_input"),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color(0xFF060913),
                            unfocusedContainerColor = Color(0xFF060913),
                            focusedBorderColor = BluePrimary,
                            unfocusedBorderColor = CortexBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                                tint = BlueCyan,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        maxLines = 3
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Preset Topics
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(bottom = 12.dp)
                    ) {
                        items(trendingTopics) { topic ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF0F172A))
                                    .border(1.dp, CortexBorder, RoundedCornerShape(12.dp))
                                    .clickable {
                                        searchQuery = topic.replace(Regex("^[^a-zA-Z0-9]+"), "").trim()
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = topic,
                                    fontSize = 11.sp,
                                    color = TextSecondary
                                )
                            }
                        }
                    }

                    Button(
                        onClick = {
                            val q = searchQuery
                            searchQuery = ""
                            onSearch(q)
                        },
                        enabled = searchQuery.isNotBlank() && !isSearching,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("perform_web_search_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BluePrimary,
                            disabledContainerColor = Color(0xFF1E293B)
                        )
                    ) {
                        if (isSearching) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = CortexDark,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Synthesizing Web & Live Updates...",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = CortexDark
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.TravelExplore,
                                contentDescription = null,
                                tint = CortexDark,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Search Web & Live Updates",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = CortexDark
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Recent Web Searches & Live Knowledge",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        if (searches.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(CortexCard)
                        .border(1.dp, CortexBorder, RoundedCornerShape(16.dp))
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Language,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No Searches Performed Yet",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextSecondary
                        )
                        Text(
                            text = "Ask questions based on Google, Chrome, Wikipedia, or live updates above.",
                            fontSize = 12.sp,
                            color = TextMuted,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        } else {
            items(searches, key = { it.id }) { item ->
                val utteranceId = "search_${item.id}"
                val isSpeakingThis = isSpeaking && currentlySpeakingId == utteranceId

                WebSearchCard(
                    search = item,
                    isSpeaking = isSpeakingThis,
                    onToggleSpeak = {
                        onToggleSpeak(item.summaryText, utteranceId)
                    },
                    onCopy = { text ->
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("Cortex Search", text))
                        Toast.makeText(context, "Search summary copied to clipboard!", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }
    }
}

@Composable
fun WebSearchCard(
    search: WebSearchEntity,
    isSpeaking: Boolean,
    onToggleSpeak: () -> Unit,
    onCopy: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CortexCard)
            .border(1.dp, CortexBorder, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF1E3A8A))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = search.sourceTags,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = BlueCyan
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Voice Read-Aloud Button
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSpeaking) BluePrimary.copy(alpha = 0.2f) else Color.Transparent)
                            .clickable { onToggleSpeak() }
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (isSpeaking) Icons.Default.Stop else Icons.Default.VolumeUp,
                            contentDescription = if (isSpeaking) "Stop Voice" else "Read Aloud",
                            tint = if (isSpeaking) BlueCyan else TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (isSpeaking) "Playing..." else "Read Aloud",
                            fontSize = 10.sp,
                            color = if (isSpeaking) BlueCyan else TextSecondary
                        )
                    }

                    // Copy Button
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy Synthesis",
                        tint = TextMuted,
                        modifier = Modifier
                            .size(16.dp)
                            .clickable { onCopy(search.summaryText) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Query: \"${search.query}\"",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF060913))
                    .border(1.dp, CortexBorder, RoundedCornerShape(12.dp))
                    .padding(14.dp)
            ) {
                Text(
                    text = search.summaryText,
                    fontSize = 12.sp,
                    color = TextSecondary,
                    lineHeight = 19.sp
                )
            }
        }
    }
}
