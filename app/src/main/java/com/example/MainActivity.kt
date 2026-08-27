package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.viewmodel.CortexTab
import com.example.data.viewmodel.CortexViewModel
import com.example.ui.components.CortexBottomNavigation
import com.example.ui.components.TopBarHeader
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.CodingScreen
import com.example.ui.screens.SchoolAssistantScreen
import com.example.ui.screens.WebSearchScreen
import com.example.ui.theme.CortexAITheme
import com.example.ui.theme.CortexDark

class MainActivity : ComponentActivity() {

    private val viewModel: CortexViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            CortexAITheme {
                CortexApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun CortexApp(viewModel: CortexViewModel) {
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val selectedModel by viewModel.selectedModel.collectAsStateWithLifecycle()

    // TTS State
    val isSpeaking by viewModel.isSpeaking.collectAsStateWithLifecycle()
    val currentUtteranceId by viewModel.currentUtteranceId.collectAsStateWithLifecycle()

    // 1. Chat State
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val isSendingMessage by viewModel.isSendingMessage.collectAsStateWithLifecycle()

    // 2. Coding State
    val codingProjects by viewModel.codingProjects.collectAsStateWithLifecycle()
    val isGeneratingCode by viewModel.isGeneratingCode.collectAsStateWithLifecycle()
    val selectedCodingLanguage by viewModel.selectedCodingLanguage.collectAsStateWithLifecycle()

    // 3. Web Search State
    val webSearches by viewModel.webSearches.collectAsStateWithLifecycle()
    val isSearchingWeb by viewModel.isSearchingWeb.collectAsStateWithLifecycle()
    val selectedSearchMode by viewModel.selectedSearchMode.collectAsStateWithLifecycle()

    // 4. School Assistant State
    val schoolRecords by viewModel.schoolRecords.collectAsStateWithLifecycle()
    val selectedSchoolLevel by viewModel.selectedSchoolLevel.collectAsStateWithLifecycle()
    val selectedSchoolSubject by viewModel.selectedSchoolSubject.collectAsStateWithLifecycle()
    val isSolvingSchoolQuestion by viewModel.isSolvingSchoolQuestion.collectAsStateWithLifecycle()

    val title = when (activeTab) {
        CortexTab.CHAT -> "AI Chat & Multimodal Assistant"
        CortexTab.CODING -> "Coding Architect & Guide"
        CortexTab.SEARCH -> "Web Search & Live Updates"
        CortexTab.SCHOOL -> "School Assistant & Academic Tutor"
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing),
        topBar = {
            TopBarHeader(
                currentTitle = title,
                selectedModel = selectedModel,
                onModelSelected = { viewModel.setModel(it) }
            )
        },
        bottomBar = {
            CortexBottomNavigation(
                activeTab = activeTab,
                onTabSelected = { viewModel.switchTab(it) }
            )
        },
        containerColor = CortexDark
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(CortexDark)
        ) {
            when (activeTab) {
                CortexTab.CHAT -> ChatScreen(
                    messages = chatMessages,
                    isSending = isSendingMessage,
                    isSpeaking = isSpeaking,
                    currentlySpeakingId = currentUtteranceId,
                    onSendMessage = { text, uri, name, type ->
                        viewModel.sendChatMessage(text, uri, name, type)
                    },
                    onToggleSpeak = { text, id ->
                        viewModel.toggleSpeak(text, id)
                    },
                    onClearChat = { viewModel.clearChat() }
                )

                CortexTab.CODING -> CodingScreen(
                    projects = codingProjects,
                    isGenerating = isGeneratingCode,
                    selectedLanguage = selectedCodingLanguage,
                    isSpeaking = isSpeaking,
                    currentlySpeakingId = currentUtteranceId,
                    onSelectLanguage = { viewModel.setCodingLanguage(it) },
                    onGenerateCode = { viewModel.generateCodingProject(it) },
                    onToggleSpeak = { text, id ->
                        viewModel.toggleSpeak(text, id)
                    }
                )

                CortexTab.SEARCH -> WebSearchScreen(
                    searches = webSearches,
                    isSearching = isSearchingWeb,
                    selectedMode = selectedSearchMode,
                    isSpeaking = isSpeaking,
                    currentlySpeakingId = currentUtteranceId,
                    onSelectMode = { viewModel.setSearchMode(it) },
                    onSearch = { viewModel.performWebSearch(it) },
                    onToggleSpeak = { text, id ->
                        viewModel.toggleSpeak(text, id)
                    }
                )

                CortexTab.SCHOOL -> SchoolAssistantScreen(
                    records = schoolRecords,
                    selectedLevel = selectedSchoolLevel,
                    selectedSubject = selectedSchoolSubject,
                    isSolving = isSolvingSchoolQuestion,
                    isSpeaking = isSpeaking,
                    currentlySpeakingId = currentUtteranceId,
                    onSelectLevel = { viewModel.selectSchoolLevel(it) },
                    onSelectSubject = { viewModel.selectSchoolSubject(it) },
                    onSolveQuestion = { viewModel.solveSchoolQuestion(it) },
                    onToggleMastery = { viewModel.toggleSchoolMastery(it) },
                    onToggleSpeak = { text, id ->
                        viewModel.toggleSpeak(text, id)
                    }
                )
            }
        }
    }
}
