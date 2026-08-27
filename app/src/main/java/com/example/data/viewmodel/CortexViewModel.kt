package com.example.data.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.ChatMessageEntity
import com.example.data.local.CodingProjectEntity
import com.example.data.local.SchoolStudyEntity
import com.example.data.local.WebSearchEntity
import com.example.data.repository.CortexRepository
import com.example.util.TtsManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class CortexTab {
    CHAT, CODING, SEARCH, SCHOOL
}

class CortexViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: CortexRepository
    private val ttsManager: TtsManager = TtsManager.getInstance(application)

    // TTS state
    val isSpeaking: StateFlow<Boolean> = ttsManager.isSpeaking
    val currentUtteranceId: StateFlow<String?> = ttsManager.currentUtteranceId

    init {
        val dao = AppDatabase.getDatabase(application).cortexDao()
        repository = CortexRepository(dao, application.contentResolver)
        viewModelScope.launch {
            repository.initDefaultDataIfNeeded()
        }
    }

    // Tab Navigation & Model
    private val _activeTab = MutableStateFlow(CortexTab.CHAT)
    val activeTab: StateFlow<CortexTab> = _activeTab.asStateFlow()

    private val _selectedModel = MutableStateFlow("Gemini 3.5 Flash")
    val selectedModel: StateFlow<String> = _selectedModel.asStateFlow()

    // 1. Chat State
    val chatMessages: StateFlow<List<ChatMessageEntity>> = repository.chatMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isSendingMessage = MutableStateFlow(false)
    val isSendingMessage: StateFlow<Boolean> = _isSendingMessage.asStateFlow()

    // 2. Coding State
    val codingProjects: StateFlow<List<CodingProjectEntity>> = repository.codingProjects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isGeneratingCode = MutableStateFlow(false)
    val isGeneratingCode: StateFlow<Boolean> = _isGeneratingCode.asStateFlow()

    private val _selectedCodingLanguage = MutableStateFlow("Kotlin")
    val selectedCodingLanguage: StateFlow<String> = _selectedCodingLanguage.asStateFlow()

    // 3. Web Search State
    val webSearches: StateFlow<List<WebSearchEntity>> = repository.webSearches
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isSearchingWeb = MutableStateFlow(false)
    val isSearchingWeb: StateFlow<Boolean> = _isSearchingWeb.asStateFlow()

    private val _selectedSearchMode = MutableStateFlow("All Web & Live")
    val selectedSearchMode: StateFlow<String> = _selectedSearchMode.asStateFlow()

    // 4. School Assistant State
    private val _selectedSchoolLevel = MutableStateFlow("Senior Secondary Level")
    val selectedSchoolLevel: StateFlow<String> = _selectedSchoolLevel.asStateFlow()

    private val _selectedSchoolSubject = MutableStateFlow("Physics")
    val selectedSchoolSubject: StateFlow<String> = _selectedSchoolSubject.asStateFlow()

    private val _schoolRecords = MutableStateFlow<List<SchoolStudyEntity>>(emptyList())
    val schoolRecords: StateFlow<List<SchoolStudyEntity>> = _schoolRecords.asStateFlow()

    private val _isSolvingSchoolQuestion = MutableStateFlow(false)
    val isSolvingSchoolQuestion: StateFlow<Boolean> = _isSolvingSchoolQuestion.asStateFlow()

    init {
        observeSchoolLevel("Senior Secondary Level")
    }

    // --- Actions ---

    fun switchTab(tab: CortexTab) {
        _activeTab.value = tab
    }

    fun setModel(modelName: String) {
        _selectedModel.value = modelName
    }

    // TTS Actions
    fun toggleSpeak(text: String, utteranceId: String) {
        ttsManager.speak(text, utteranceId)
    }

    fun stopSpeaking() {
        ttsManager.stop()
    }

    // Chat Actions
    fun sendChatMessage(
        text: String,
        attachmentUri: String? = null,
        attachmentName: String? = null,
        attachmentType: String? = null
    ) {
        if (text.isBlank() && attachmentUri == null) return
        if (_isSendingMessage.value) return

        viewModelScope.launch {
            _isSendingMessage.value = true
            repository.sendChatMessage(
                userText = text.trim().ifEmpty { "Analyze the attached $attachmentType." },
                modelName = _selectedModel.value,
                attachmentUri = attachmentUri,
                attachmentName = attachmentName,
                attachmentType = attachmentType
            )
            _isSendingMessage.value = false
        }
    }

    fun clearChat() {
        viewModelScope.launch {
            repository.clearChat()
        }
    }

    // Coding Actions
    fun setCodingLanguage(lang: String) {
        _selectedCodingLanguage.value = lang
    }

    fun generateCodingProject(promptText: String) {
        if (promptText.isBlank() || _isGeneratingCode.value) return
        viewModelScope.launch {
            _isGeneratingCode.value = true
            repository.generateCodingProject(promptText.trim(), _selectedCodingLanguage.value)
            _isGeneratingCode.value = false
        }
    }

    // Web Search Actions
    fun setSearchMode(mode: String) {
        _selectedSearchMode.value = mode
    }

    fun performWebSearch(query: String) {
        if (query.isBlank() || _isSearchingWeb.value) return
        viewModelScope.launch {
            _isSearchingWeb.value = true
            repository.performWebSearch(query.trim(), _selectedSearchMode.value)
            _isSearchingWeb.value = false
        }
    }

    // School Assistant Actions
    fun selectSchoolLevel(level: String) {
        _selectedSchoolLevel.value = level
        val defaultSub = when (level) {
            "Primary Level" -> "Basic Mathematics"
            "Junior Secondary Level" -> "General Mathematics"
            "Senior Secondary Level" -> "Physics"
            "University Level" -> "Higher Calculus"
            else -> "General Studies"
        }
        _selectedSchoolSubject.value = defaultSub
        observeSchoolLevel(level)
    }

    fun selectSchoolSubject(subject: String) {
        _selectedSchoolSubject.value = subject
    }

    fun solveSchoolQuestion(question: String) {
        if (question.isBlank() || _isSolvingSchoolQuestion.value) return
        viewModelScope.launch {
            _isSolvingSchoolQuestion.value = true
            repository.solveSchoolQuestion(
                question = question.trim(),
                level = _selectedSchoolLevel.value,
                subject = _selectedSchoolSubject.value
            )
            _isSolvingSchoolQuestion.value = false
        }
    }

    fun toggleSchoolMastery(record: SchoolStudyEntity) {
        viewModelScope.launch {
            repository.updateCardMastery(record, !record.isMastered)
        }
    }

    private fun observeSchoolLevel(level: String) {
        viewModelScope.launch {
            repository.getSchoolRecords(level).collect { records ->
                _schoolRecords.value = records
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        ttsManager.shutdown()
    }
}
