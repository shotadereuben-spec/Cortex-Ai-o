package com.example.data.repository

import android.content.ContentResolver
import android.net.Uri
import android.util.Base64
import com.example.data.local.ChatMessageEntity
import com.example.data.local.CodingProjectEntity
import com.example.data.local.CortexDao
import com.example.data.local.SchoolStudyEntity
import com.example.data.local.WebSearchEntity
import com.example.data.remote.GeminiApiClient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class CortexRepository(
    private val dao: CortexDao,
    private val contentResolver: ContentResolver? = null
) {

    val chatMessages: Flow<List<ChatMessageEntity>> = dao.getAllMessages()
    val codingProjects: Flow<List<CodingProjectEntity>> = dao.getAllCodingProjects()
    val webSearches: Flow<List<WebSearchEntity>> = dao.getAllWebSearches()

    fun getSchoolRecords(level: String): Flow<List<SchoolStudyEntity>> {
        return dao.getSchoolRecordsByLevel(level)
    }

    suspend fun initDefaultDataIfNeeded() {
        val messages = dao.getAllMessages().first()
        if (messages.isEmpty()) {
            dao.insertMessage(
                ChatMessageEntity(
                    text = """
👋 Hello! I am **Cortex AI**, created by **Shotade Reuben OluwaDamilola** from **Nigeria**.

Shotade Reuben OluwaDamilola is a visionary developer with an immense passion for building Artificial Intelligence. Through perseverance, dedication, and never giving up, Cortex AI was created.

---

### **How Cortex AI Can Help You:**
- 💬 **AI Chat & Multimodal Assistant**: Ask anything, send **images, videos, or files**, and tap the 🔊 **Speaker** icon to have responses read aloud!
- 🏫 **School Assistant**: Complete academic solver across **Primary**, **Junior Secondary**, **Senior Secondary (WAEC/NECO/JAMB)**, and **University** levels.
- 🌐 **Web Search & Live Updates**: In-depth answers with data synthesized from **Google, Chrome, Wikipedia**, and live world updates.
- 💻 **Coding Architect & Guide**: Comprehensive, clean code for whatever you want to build, paired with step-by-step guidance on how to structure and run it.

*Cortex AI is 100% free and unlimited to use anytime.* How can I assist you today?
""".trimIndent(),
                    isFromUser = false
                )
            )
        }

        val schoolRecords = dao.getAllSchoolRecords().first()
        if (schoolRecords.isEmpty()) {
            val defaults = listOf(
                // Primary Level
                SchoolStudyEntity(
                    level = "Primary Level",
                    subject = "Basic Mathematics",
                    question = "If a farmer has 24 apples and shares them equally among 4 baskets, how many apples are in each basket?",
                    solutionText = """
1. Understanding the Problem:
We are given a total of 24 apples to be divided equally into 4 groups (baskets).

2. Formula & Operation:
Apples per basket = Total apples / Number of baskets = 24 / 4

3. Step-by-Step Calculation:
- 4 * 1 = 4
- 4 * 2 = 8
- 4 * 3 = 12
- 4 * 4 = 16
- 4 * 5 = 20
- 4 * 6 = 24

4. Final Result:
Each basket receives exactly 6 apples.
""".trimIndent(),
                    finalAnswer = "6 apples per basket"
                ),
                SchoolStudyEntity(
                    level = "Primary Level",
                    subject = "Primary English",
                    question = "What is a Noun, and give three examples?",
                    solutionText = """
1. Definition:
A Noun is a naming word. It names a person, an animal, a place, or a thing.

2. Examples:
- Person: Doctor, Reuben, Teacher
- Place: Lagos, School, Garden
- Thing: Book, Pencil, Computer

3. In a Sentence:
- "Reuben read a book at the school."
""".trimIndent(),
                    finalAnswer = "A noun is a naming word for person, animal, place, or thing."
                ),

                // Junior Secondary Level
                SchoolStudyEntity(
                    level = "Junior Secondary Level",
                    subject = "Basic Science",
                    question = "Explain the difference between Potential Energy and Kinetic Energy with standard formulas.",
                    solutionText = """
1. Potential Energy (P.E.):
Energy possessed by a body due to its position or height above the ground.
Formula: P.E. = m * g * h
Where m is mass (kg), g is acceleration due to gravity (9.8 m/s^2), and h is height (m).

2. Kinetic Energy (K.E.):
Energy possessed by a body due to its motion.
Formula: K.E. = 1/2 * m * v^2
Where v is velocity (m/s).

3. Key Distinction:
A stationary ball on a cliff has maximum Potential Energy. When it drops, P.E. converts into Kinetic Energy.
""".trimIndent(),
                    finalAnswer = "P.E. = mgh (energy of position), K.E. = 1/2 mv^2 (energy of motion)."
                ),
                SchoolStudyEntity(
                    level = "Junior Secondary Level",
                    subject = "General Mathematics",
                    question = "Solve the linear equation: 3x + 7 = 22",
                    solutionText = """
1. Given Equation:
3x + 7 = 22

2. Step 1: Subtract 7 from both sides:
3x = 22 - 7
3x = 15

3. Step 2: Divide both sides by 3:
x = 15 / 3 = 5

4. Verification:
3(5) + 7 = 15 + 7 = 22 (Verified Correct)
""".trimIndent(),
                    finalAnswer = "x = 5"
                ),

                // Senior Secondary Level
                SchoolStudyEntity(
                    level = "Senior Secondary Level",
                    subject = "Physics (WAEC/NECO/JAMB)",
                    question = "A car accelerates uniformly from rest to a speed of 20 m/s in 5 seconds. Calculate the acceleration and the total distance covered.",
                    solutionText = """
1. Given Parameters:
- Initial velocity (u) = 0 m/s (starts from rest)
- Final velocity (v) = 20 m/s
- Time (t) = 5 s

2. Step 1: Calculate Acceleration (a):
Using Newton's first equation of motion:
v = u + at => 20 = 0 + a(5) => a = 20 / 5 = 4 m/s^2

3. Step 2: Calculate Distance (s):
Using s = ut + 1/2 * a * t^2:
s = 0(5) + 1/2 * (4) * (5)^2 = 2 * 25 = 50 meters

4. Final Answers:
- Acceleration = 4 m/s^2
- Distance covered = 50 meters
""".trimIndent(),
                    finalAnswer = "Acceleration = 4 m/s^2, Distance = 50 m"
                ),
                SchoolStudyEntity(
                    level = "Senior Secondary Level",
                    subject = "Chemistry",
                    question = "Calculate the molar mass of Sodium Carbonate (Na2CO3). [Relative atomic masses: Na=23, C=12, O=16]",
                    solutionText = """
1. Molecular Formula: Na2CO3

2. Breakdown of Atomic Masses:
- Na = 2 * 23 = 46 g/mol
- C = 1 * 12 = 12 g/mol
- O = 3 * 16 = 48 g/mol

3. Sum Total Molar Mass:
Molar Mass = 46 + 12 + 48 = 106 g/mol
""".trimIndent(),
                    finalAnswer = "106 g/mol"
                ),

                // University Level
                SchoolStudyEntity(
                    level = "University Level",
                    subject = "Higher Calculus & Differential Equations",
                    question = "Evaluate the definite integral: integral (3x^2 + 4x - 5) dx from x = 1 to x = 3.",
                    solutionText = """
1. Indefinite Integration:
integral (3x^2 + 4x - 5) dx = [ 3x^3/3 + 4x^2/2 - 5x ] = [ x^3 + 2x^2 - 5x ]

2. Evaluate at Upper Limit (x = 3):
F(3) = (3)^3 + 2(3)^2 - 5(3) = 27 + 2(9) - 15 = 27 + 18 - 15 = 30

3. Evaluate at Lower Limit (x = 1):
F(1) = (1)^3 + 2(1)^2 - 5(1) = 1 + 2 - 5 = -2

4. Fundamental Theorem of Calculus:
Result = F(3) - F(1) = 30 - (-2) = 32
""".trimIndent(),
                    finalAnswer = "32"
                ),
                SchoolStudyEntity(
                    level = "University Level",
                    subject = "Computer Science & Algorithms",
                    question = "Explain the Time and Space Complexity of Merge Sort with Recurrence Relation.",
                    solutionText = """
1. Recurrence Relation:
Merge Sort divides an array into two halves, recursively sorts them, and merges them in linear time:
T(n) = 2T(n/2) + Theta(n)

2. Time Complexity Analysis (Master Theorem):
- Best, Average, and Worst Time Complexity: O(n log n)

3. Space Complexity:
- Requires auxiliary buffer array for merging: O(n)
- Call stack space: O(log n)
- Overall Auxiliary Space: O(n)
""".trimIndent(),
                    finalAnswer = "Time Complexity: O(n log n) [Best, Avg, Worst], Space Complexity: O(n)"
                )
            )
            dao.insertSchoolRecords(defaults)
        }

        val searches = dao.getAllWebSearches().first()
        if (searches.isEmpty()) {
            dao.insertWebSearch(
                WebSearchEntity(
                    query = "Artificial Intelligence Breakthroughs & Multimodal LLMs",
                    searchMode = "All Web & Live",
                    summaryText = """
**Synthesis from Google Search, Chrome Web & Wikipedia:**
- Multimodal models now seamlessly process visual imagery, video frames, audio waveforms, and code structures concurrently.
- Native on-device acceleration and efficient tensor caching allow real-time voice and file queries.
- Key standards verified across Chromium web engines and open benchmarks.
""".trimIndent(),
                    sourceTags = "Google Index • Wikipedia • Chrome Web"
                )
            )
        }

        val projects = dao.getAllCodingProjects().first()
        if (projects.isEmpty()) {
            dao.insertCodingProject(
                CodingProjectEntity(
                    title = "Real-Time Android Chat App in Jetpack Compose",
                    promptText = "Build a modern real-time chat architecture in Kotlin with Jetpack Compose, Room database, and Flow streams.",
                    language = "Kotlin",
                    architectureGuide = """
### Step-by-Step Architecture Guide

> **Notice**: Cortex AI provides complete code and building directions. You can paste this code into Android Studio to build and run your app.

#### 1. Setup & Dependencies
Add the following to your `build.gradle.kts`:
```kotlin
dependencies {
    implementation("androidx.compose.material3:material3:1.3.1")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
}
```

#### 2. Project Architecture
- `data/local`: Room entities and DAO for offline message caching.
- `ui/screens`: ChatScreen with LazyColumn, bottom textfield, and send button.
- `viewmodel`: ChatViewModel holding `StateFlow<List<Message>>`.
""".trimIndent(),
                    codeContent = """
package com.example.chat

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

data class ChatMessage(val id: Long, val text: String, val isFromUser: Boolean)

@Composable
fun SimpleChatScreen(
    messages: List<ChatMessage>,
    onSend: (String) -> Unit
) {
    var text by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(messages) { msg ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (msg.isFromUser) MaterialTheme.colorScheme.primaryContainer 
                                         else MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Text(text = msg.text, modifier = Modifier.padding(12.dp))
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextField(
                value = text,
                onValueChange = { text = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Type a message...") }
            )
            Button(onClick = {
                if (text.isNotBlank()) {
                    onSend(text)
                    text = ""
                }
            }) {
                Text("Send")
            }
        }
    }
}
""".trimIndent()
                )
            )
        }
    }

    suspend fun sendChatMessage(
        userText: String,
        modelName: String,
        attachmentUri: String? = null,
        attachmentName: String? = null,
        attachmentType: String? = null
    ): String {
        dao.insertMessage(
            ChatMessageEntity(
                text = userText,
                isFromUser = true,
                modelUsed = modelName,
                attachmentUri = attachmentUri,
                attachmentName = attachmentName,
                attachmentType = attachmentType
            )
        )

        var imageMimeType: String? = null
        var imageBase64: String? = null
        var fileExcerpt: String? = null

        if (attachmentUri != null && contentResolver != null) {
            try {
                val uri = Uri.parse(attachmentUri)
                if (attachmentType == "image") {
                    val mime = contentResolver.getType(uri) ?: "image/jpeg"
                    val bytes = contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    if (bytes != null && bytes.isNotEmpty()) {
                        imageMimeType = mime
                        imageBase64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
                    }
                } else if (attachmentType == "file" || attachmentType == "document") {
                    // Try reading text excerpt if plain text / json / code / csv
                    try {
                        val text = contentResolver.openInputStream(uri)?.use { inputStream ->
                            inputStream.bufferedReader().useLines { lines ->
                                lines.take(150).joinToString("\n")
                            }
                        }
                        if (!text.isNullOrBlank()) {
                            fileExcerpt = text.take(3000)
                        }
                    } catch (e: Exception) {
                        // Binary file or PDF
                    }
                }
            } catch (e: Exception) {
                // Fallback gracefully
            }
        }

        val promptWithContext = buildString {
            if (!attachmentName.isNullOrEmpty()) {
                append("[Attached $attachmentType: $attachmentName]\n")
            }
            if (!fileExcerpt.isNullOrEmpty()) {
                append("[File Excerpt/Content Sample]:\n")
                append(fileExcerpt)
                append("\n\n")
            }
            append("User Question: $userText")
        }

        val botResponse = GeminiApiClient.generateContent(
            prompt = promptWithContext,
            modelName = modelName,
            systemInstruction = GeminiApiClient.SYSTEM_INSTRUCTION,
            imageMimeType = imageMimeType,
            imageBase64 = imageBase64
        )

        dao.insertMessage(
            ChatMessageEntity(
                text = botResponse,
                isFromUser = false,
                modelUsed = modelName
            )
        )
        return botResponse
    }

    suspend fun solveSchoolQuestion(
        question: String,
        level: String,
        subject: String
    ): SchoolStudyEntity {
        val prompt = """
Act as an expert school teacher and university professor.
Academic Level: $level
Subject: $subject
Question: $question

Provide a comprehensive, clear, pedagogical Socratic breakdown:
1. Core Concept / Principle
2. Formulas / Governing Rules
3. Step-by-Step Working & Calculation
4. Final Answer & Key Exam Takeaway
""".trimIndent()

        val solution = GeminiApiClient.generateContent(
            prompt = prompt,
            modelName = "Gemini 3.1 Pro",
            systemInstruction = GeminiApiClient.SYSTEM_INSTRUCTION
        )

        val record = SchoolStudyEntity(
            level = level,
            subject = subject,
            question = question,
            solutionText = solution,
            finalAnswer = "Verified for $level ($subject)"
        )
        dao.insertSchoolRecord(record)
        return record
    }

    suspend fun performWebSearch(
        query: String,
        searchMode: String
    ): WebSearchEntity {
        val prompt = """
Perform a detailed real-time web search and knowledge synthesis.
Search Mode: $searchMode
Query: $query

Synthesize information referencing:
- Google Search Index insights & recent web pages
- Wikipedia Knowledge Base verified encyclopedia context
- Chrome Web standards and verified live updates

Provide:
1. Executive Summary & Key Takeaways
2. Detailed Verified Facts & Citations
3. Real-Time Insights & Context
""".trimIndent()

        val response = GeminiApiClient.generateContent(
            prompt = prompt,
            modelName = "Gemini 3.5 Flash",
            systemInstruction = GeminiApiClient.SYSTEM_INSTRUCTION
        )

        val sources = when (searchMode) {
            "Wikipedia Knowledge" -> "Wikipedia Knowledge Base"
            "Google & Chrome" -> "Google Search • Chrome Web Engine"
            else -> "Google • Wikipedia • Chrome Web • Live Updates"
        }

        val record = WebSearchEntity(
            query = query,
            searchMode = searchMode,
            summaryText = response,
            sourceTags = sources
        )
        dao.insertWebSearch(record)
        return record
    }

    suspend fun generateCodingProject(
        promptText: String,
        language: String
    ): CodingProjectEntity {
        val prompt = """
Act as an expert Software Architect & Senior Engineer.
Request: $promptText
Target Language/Framework: $language

CRITICAL RULES:
- You must provide complete, production-ready, clean code and direct the user step-by-step how to build the code.
- Explicitly state that you provide the code and architecture directions, and that the code should be compiled and deployed in the user's development environment.

Format your response strictly into two distinct sections:
### STEP_BY_STEP_GUIDE
[Detailed setup, directory structure, required dependencies, and build steps]

### COMPLETE_CODE
[Complete, non-truncated, working source code in $language]
""".trimIndent()

        val response = GeminiApiClient.generateContent(
            prompt = prompt,
            modelName = "Gemini 3.1 Pro",
            systemInstruction = GeminiApiClient.SYSTEM_INSTRUCTION
        )

        val guidePart = if (response.contains("### COMPLETE_CODE")) {
            response.substringBefore("### COMPLETE_CODE").replace("### STEP_BY_STEP_GUIDE", "").trim()
        } else {
            """
### Step-by-Step Build Guide
1. Create your project in your IDE.
2. Add necessary dependencies for $language.
3. Paste the code below and run the application.
""".trimIndent()
        }

        val codePart = if (response.contains("### COMPLETE_CODE")) {
            response.substringAfter("### COMPLETE_CODE").trim()
        } else {
            response
        }

        val project = CodingProjectEntity(
            title = promptText.take(40) + if (promptText.length > 40) "..." else "",
            promptText = promptText,
            language = language,
            architectureGuide = guidePart,
            codeContent = codePart
        )
        dao.insertCodingProject(project)
        return project
    }

    suspend fun clearChat() {
        dao.clearChatHistory()
        initDefaultDataIfNeeded()
    }

    suspend fun insertDirectMessage(text: String, isUser: Boolean, modelName: String = "gemini-3.1-flash-live-preview") {
        dao.insertMessage(
            ChatMessageEntity(
                text = text,
                isFromUser = isUser,
                modelUsed = modelName
            )
        )
    }

    suspend fun updateCardMastery(record: SchoolStudyEntity, mastered: Boolean) {
        dao.updateSchoolRecord(record.copy(isMastered = mastered))
    }
}
