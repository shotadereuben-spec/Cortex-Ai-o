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
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Stop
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
import com.example.data.local.SchoolStudyEntity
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
fun SchoolAssistantScreen(
    records: List<SchoolStudyEntity>,
    selectedLevel: String,
    selectedSubject: String,
    isSolving: Boolean,
    isSpeaking: Boolean,
    currentlySpeakingId: String?,
    onSelectLevel: (String) -> Unit,
    onSelectSubject: (String) -> Unit,
    onSolveQuestion: (String) -> Unit,
    onToggleMastery: (SchoolStudyEntity) -> Unit,
    onToggleSpeak: (text: String, id: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var questionInput by remember { mutableStateOf("") }
    val context = LocalContext.current

    val academicLevels = listOf(
        "Primary Level",
        "Junior Secondary Level",
        "Senior Secondary Level",
        "University Level"
    )

    val levelSubjects = when (selectedLevel) {
        "Primary Level" -> listOf("Basic Mathematics", "Primary English", "General Science", "Social Studies")
        "Junior Secondary Level" -> listOf("General Mathematics", "Basic Science", "Basic Technology", "Civic Education")
        "Senior Secondary Level" -> listOf("Physics", "Chemistry", "Biology", "Further Maths", "Economics", "Literature", "Government")
        "University Level" -> listOf("Higher Calculus", "Differential Equations", "Computer Science & Algorithms", "Engineering", "Medicine & Anatomy", "Law & Jurisprudence")
        else -> listOf("General Studies")
    }

    val sampleQuestions = when (selectedLevel) {
        "Primary Level" -> listOf(
            "What are prime numbers between 1 and 20?",
            "Explain the water cycle in simple terms.",
            "What are the five senses in humans?"
        )
        "Junior Secondary Level" -> listOf(
            "Solve for x: 5x - 8 = 3x + 12",
            "What is photosynthesis and write its word equation?",
            "Explain the three classes of levers with examples."
        )
        "Senior Secondary Level" -> listOf(
            "WAEC Physics: State and derive Ohm's Law and resistance in parallel.",
            "JAMB Chemistry: Explain Le Chatelier's Principle with examples.",
            "Biology: Outline the stages of Mitosis vs Meiosis."
        )
        "University Level" -> listOf(
            "Find the eigenvalues and eigenvectors of a 2x2 matrix.",
            "Explain Dijkstra's shortest path algorithm complexity.",
            "Derive the Navier-Stokes equations in fluid dynamics."
        )
        else -> emptyList()
    }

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
                    text = "School Assistant & Academic Tutor",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Pedagogical Socratic explanations for Primary, Junior Secondary, Senior Secondary (WAEC/JAMB), and University studies.",
                    fontSize = 13.sp,
                    color = TextSecondary
                )
            }
        }

        item {
            // 4 Academic Level Tabs
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(academicLevels) { level ->
                    val isSelected = selectedLevel == level
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) Color(0xFF1E3A8A) else CortexCard)
                            .border(
                                1.dp,
                                if (isSelected) BluePrimary else CortexBorder,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { onSelectLevel(level) }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.School,
                                contentDescription = null,
                                tint = if (isSelected) BlueCyan else TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = level,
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
            // School Solver Input Card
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
                            imageVector = Icons.Default.MenuBook,
                            contentDescription = null,
                            tint = BluePrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Select Subject & Ask Question",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = BlueAccent
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Subject selector chips
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(bottom = 10.dp)
                    ) {
                        items(levelSubjects) { subject ->
                            val isSelected = selectedSubject == subject
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) Color(0xFF1E3A8A) else Color(0xFF0F172A))
                                    .border(
                                        1.dp,
                                        if (isSelected) BluePrimary else CortexBorder,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable { onSelectSubject(subject) }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = subject,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) BlueCyan else TextSecondary
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = questionInput,
                        onValueChange = { questionInput = it },
                        placeholder = {
                            Text(
                                text = "Ask any $selectedSubject question ($selectedLevel)...",
                                fontSize = 13.sp,
                                color = TextMuted
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .testTag("school_question_input"),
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

                    // Preset Question Chips
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(bottom = 12.dp)
                    ) {
                        items(sampleQuestions) { q ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF0F172A))
                                    .border(1.dp, CortexBorder, RoundedCornerShape(12.dp))
                                    .clickable { questionInput = q }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = q,
                                    fontSize = 11.sp,
                                    color = TextSecondary
                                )
                            }
                        }
                    }

                    Button(
                        onClick = {
                            val q = questionInput
                            questionInput = ""
                            onSolveQuestion(q)
                        },
                        enabled = questionInput.isNotBlank() && !isSolving,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("solve_school_question_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BluePrimary,
                            disabledContainerColor = Color(0xFF1E293B)
                        )
                    ) {
                        if (isSolving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = CortexDark,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Solving with Socratic Breakdown...",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = CortexDark
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.AutoStories,
                                contentDescription = null,
                                tint = CortexDark,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Solve Step-by-Step ($selectedLevel)",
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
                text = "Study Solutions & Explanations ($selectedLevel)",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        if (records.isEmpty()) {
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
                            imageVector = Icons.Default.School,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No Questions Solved for $selectedLevel Yet",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextSecondary
                        )
                        Text(
                            text = "Ask any academic problem above to receive a full step-by-step Socratic solution.",
                            fontSize = 12.sp,
                            color = TextMuted,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        } else {
            items(records, key = { it.id }) { record ->
                val utteranceId = "school_${record.id}"
                val isSpeakingThis = isSpeaking && currentlySpeakingId == utteranceId

                SchoolStudyCard(
                    record = record,
                    isSpeaking = isSpeakingThis,
                    onToggleSpeak = {
                        onToggleSpeak(record.solutionText, utteranceId)
                    },
                    onToggleMastery = { onToggleMastery(record) },
                    onCopy = { text ->
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("School Solution", text))
                        Toast.makeText(context, "Solution copied to clipboard!", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }
    }
}

@Composable
fun SchoolStudyCard(
    record: SchoolStudyEntity,
    isSpeaking: Boolean,
    onToggleSpeak: () -> Unit,
    onToggleMastery: () -> Unit,
    onCopy: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CortexCard)
            .border(
                1.dp,
                if (record.isMastered) BlueCyan.copy(alpha = 0.6f) else CortexBorder,
                RoundedCornerShape(16.dp)
            )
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
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF1E3A8A))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = record.subject,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = BlueCyan
                        )
                    }

                    if (record.isMastered) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF064E3B))
                                .padding(horizontal = 6.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "Mastered",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF34D399)
                            )
                        }
                    }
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

                    // Toggle Mastered
                    Icon(
                        imageVector = if (record.isMastered) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                        contentDescription = "Toggle Mastered",
                        tint = if (record.isMastered) BlueCyan else TextMuted,
                        modifier = Modifier
                            .size(18.dp)
                            .clickable { onToggleMastery() }
                    )

                    // Copy Button
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy Solution",
                        tint = TextMuted,
                        modifier = Modifier
                            .size(16.dp)
                            .clickable { onCopy(record.solutionText) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Question
            Text(
                text = "Q: ${record.question}",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Socratic Solution Breakdown
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF060913))
                    .border(1.dp, CortexBorder, RoundedCornerShape(12.dp))
                    .padding(14.dp)
            ) {
                Text(
                    text = record.solutionText,
                    fontSize = 12.sp,
                    color = TextSecondary,
                    lineHeight = 19.sp
                )
            }

            if (record.finalAnswer.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF0C1B3B))
                        .border(1.dp, BluePrimary.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                        .padding(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "💡 Takeaway:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = BlueCyan
                        )
                        Text(
                            text = record.finalAnswer,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextPrimary
                        )
                    }
                }
            }
        }
    }
}
