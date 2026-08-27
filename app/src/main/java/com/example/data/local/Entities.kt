package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val text: String,
    val isFromUser: Boolean,
    val timestamp: Long = System.currentTimeMillis(),
    val modelUsed: String = "Gemini 3.5 Flash",
    val attachmentUri: String? = null,
    val attachmentName: String? = null,
    val attachmentType: String? = null // "image", "video", "file"
)

@Entity(tableName = "school_study_records")
data class SchoolStudyEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val level: String, // "Primary Level", "Junior Secondary Level", "Senior Secondary Level", "University Level"
    val subject: String,
    val question: String,
    val solutionText: String,
    val finalAnswer: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val isMastered: Boolean = false
)

@Entity(tableName = "web_search_records")
data class WebSearchEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val query: String,
    val searchMode: String = "All Web & Live", // "All Web & Live", "Wikipedia Knowledge", "Google & Chrome"
    val summaryText: String,
    val sourceTags: String = "Google • Wikipedia • Chrome",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "coding_projects")
data class CodingProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val promptText: String,
    val language: String = "Kotlin",
    val architectureGuide: String,
    val codeContent: String,
    val timestamp: Long = System.currentTimeMillis()
)
