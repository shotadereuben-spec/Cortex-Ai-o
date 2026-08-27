package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CortexDao {

    // --- Chat Messages ---
    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC")
    fun getAllMessages(): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessageEntity): Long

    @Query("DELETE FROM chat_messages")
    suspend fun clearChatHistory()

    // --- School Study Records ---
    @Query("SELECT * FROM school_study_records WHERE level = :level ORDER BY timestamp DESC")
    fun getSchoolRecordsByLevel(level: String): Flow<List<SchoolStudyEntity>>

    @Query("SELECT * FROM school_study_records ORDER BY timestamp DESC")
    fun getAllSchoolRecords(): Flow<List<SchoolStudyEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSchoolRecord(record: SchoolStudyEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSchoolRecords(records: List<SchoolStudyEntity>)

    @Update
    suspend fun updateSchoolRecord(record: SchoolStudyEntity)

    // --- Web Searches ---
    @Query("SELECT * FROM web_search_records ORDER BY timestamp DESC")
    fun getAllWebSearches(): Flow<List<WebSearchEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWebSearch(search: WebSearchEntity): Long

    @Query("DELETE FROM web_search_records WHERE id = :id")
    suspend fun deleteWebSearch(id: Long)

    // --- Coding Projects ---
    @Query("SELECT * FROM coding_projects ORDER BY timestamp DESC")
    fun getAllCodingProjects(): Flow<List<CodingProjectEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCodingProject(project: CodingProjectEntity): Long

    @Query("DELETE FROM coding_projects WHERE id = :id")
    suspend fun deleteCodingProject(id: Long)
}
