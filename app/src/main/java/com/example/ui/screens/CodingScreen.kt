package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.IntegrationInstructions
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Terminal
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.CodingProjectEntity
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
fun CodingScreen(
    projects: List<CodingProjectEntity>,
    isGenerating: Boolean,
    selectedLanguage: String,
    isSpeaking: Boolean,
    currentlySpeakingId: String?,
    onSelectLanguage: (String) -> Unit,
    onGenerateCode: (String) -> Unit,
    onToggleSpeak: (text: String, id: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var promptInput by remember { mutableStateOf("") }
    val context = LocalContext.current

    val languages = listOf("Kotlin", "Python", "JavaScript", "TypeScript", "React", "Flutter", "Swift", "Java", "SQL", "HTML/CSS")

    val samplePrompts = listOf(
        "Build a Real-Time Android Chat App in Compose",
        "Create an E-Commerce REST API in Python FastAPI",
        "Build a Flutter Weather App with OpenWeatherMap",
        "Create a Responsive Portfolio in React & Tailwind"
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
                    text = "Coding Architect & Guide",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Generate complete, functional source code & step-by-step building directions for any application.",
                    fontSize = 13.sp,
                    color = TextSecondary
                )
            }
        }

        item {
            // Scope Notice Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF0B162C))
                    .border(1.dp, BluePrimary.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                    .padding(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = BlueCyan,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = "Developer Architecture Notice",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = BlueCyan
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Cortex AI generates complete code and provides step-by-step setup directions. The generated code is compiled and built inside your IDE or deployment environment.",
                            fontSize = 11.sp,
                            color = TextSecondary,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }

        item {
            // Coding Generator Input Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(CortexCard)
                    .border(1.dp, CortexBorder, RoundedCornerShape(18.dp))
                    .padding(16.dp)
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Terminal,
                            contentDescription = null,
                            tint = BluePrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Describe What You Want to Build",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = BlueAccent
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Language Selector Chips
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(bottom = 10.dp)
                    ) {
                        items(languages) { lang ->
                            val isSelected = selectedLanguage == lang
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) Color(0xFF1E3A8A) else Color(0xFF0F172A))
                                    .border(
                                        1.dp,
                                        if (isSelected) BluePrimary else CortexBorder,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable { onSelectLanguage(lang) }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = lang,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) BlueCyan else TextSecondary
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = promptInput,
                        onValueChange = { promptInput = it },
                        placeholder = {
                            Text(
                                text = "e.g. Build an Android Expense Tracker with Room DB and Compose UI...",
                                fontSize = 13.sp,
                                color = TextMuted
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .testTag("coding_prompt_input"),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color(0xFF060913),
                            unfocusedContainerColor = Color(0xFF060913),
                            focusedBorderColor = BluePrimary,
                            unfocusedBorderColor = CortexBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        maxLines = 4
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Preset Suggestion Chips
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(bottom = 12.dp)
                    ) {
                        items(samplePrompts) { prompt ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF0F172A))
                                    .border(1.dp, CortexBorder, RoundedCornerShape(12.dp))
                                    .clickable { promptInput = prompt }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = prompt,
                                    fontSize = 11.sp,
                                    color = TextSecondary
                                )
                            }
                        }
                    }

                    Button(
                        onClick = {
                            val prompt = promptInput
                            promptInput = ""
                            onGenerateCode(prompt)
                        },
                        enabled = promptInput.isNotBlank() && !isGenerating,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("generate_code_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BluePrimary,
                            disabledContainerColor = Color(0xFF1E293B)
                        )
                    ) {
                        if (isGenerating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = CortexDark,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Architecting Code & Guidance...",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = CortexDark
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Code,
                                contentDescription = null,
                                tint = CortexDark,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Generate Complete Code & Guide",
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
                text = "Generated Code Blueprints & Architecture",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        if (projects.isEmpty()) {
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
                            imageVector = Icons.Default.Code,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No Code Projects Generated Yet",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextSecondary
                        )
                        Text(
                            text = "Enter any app or feature above to receive complete code and build instructions.",
                            fontSize = 12.sp,
                            color = TextMuted,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        } else {
            items(projects, key = { it.id }) { project ->
                val utteranceId = "code_${project.id}"
                val isSpeakingThis = isSpeaking && currentlySpeakingId == utteranceId

                CodingProjectCard(
                    project = project,
                    isSpeaking = isSpeakingThis,
                    onToggleSpeak = {
                        onToggleSpeak(project.architectureGuide, utteranceId)
                    },
                    onCopyCode = { code ->
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("Cortex Code", code))
                        Toast.makeText(context, "Code copied to clipboard!", Toast.LENGTH_SHORT).show()
                    },
                    onCopyGuide = { guide ->
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("Cortex Guide", guide))
                        Toast.makeText(context, "Architecture guide copied to clipboard!", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }
    }
}

@Composable
fun CodingProjectCard(
    project: CodingProjectEntity,
    isSpeaking: Boolean,
    onToggleSpeak: () -> Unit,
    onCopyCode: (String) -> Unit,
    onCopyGuide: (String) -> Unit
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
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF1E3A8A))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = project.language,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = BlueCyan
                        )
                    }

                    Text(
                        text = project.title,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }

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
                        contentDescription = if (isSpeaking) "Stop Voice" else "Read Guide Aloud",
                        tint = if (isSpeaking) BlueCyan else TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (isSpeaking) "Playing..." else "Read Guide",
                        fontSize = 10.sp,
                        color = if (isSpeaking) BlueCyan else TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Step-by-Step Architecture Guide Section
            Text(
                text = "📐 Step-by-Step Architecture & Setup Guide:",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = BlueAccent
            )
            Spacer(modifier = Modifier.height(4.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF060913))
                    .border(1.dp, CortexBorder, RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                Text(
                    text = project.architectureGuide,
                    fontSize = 12.sp,
                    color = TextSecondary,
                    lineHeight = 18.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Complete Code Section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "💻 Complete Production-Ready Code (${project.language}):",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = BlueCyan
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Copy Guide
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF0F172A))
                            .clickable { onCopyGuide(project.architectureGuide) }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Description,
                            contentDescription = "Copy Guide",
                            tint = TextMuted,
                            modifier = Modifier.size(12.dp)
                        )
                        Text("Copy Guide", fontSize = 10.sp, color = TextMuted)
                    }

                    // Copy Code
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF1E3A8A))
                            .clickable { onCopyCode(project.codeContent) }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy Code",
                            tint = BlueCyan,
                            modifier = Modifier.size(12.dp)
                        )
                        Text("Copy Code", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = BlueCyan)
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF04060C))
                    .border(1.dp, BluePrimary.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                Text(
                    text = project.codeContent,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = BlueCyan,
                    lineHeight = 17.sp
                )
            }
        }
    }
}
