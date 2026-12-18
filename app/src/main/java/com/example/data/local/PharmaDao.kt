package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PharmaDao {

    // --- Syllabus Topics ---
    @Query("SELECT * FROM syllabus_topics ORDER BY semester ASC, subjectCode ASC, nodeId ASC, topicIndex ASC")
    fun observeAllSyllabusTopics(): Flow<List<SyllabusTopicEntity>>

    @Query("SELECT * FROM syllabus_topics WHERE semester = :semester ORDER BY subjectCode ASC, nodeId ASC, topicIndex ASC")
    fun observeSyllabusBySemester(semester: Int): Flow<List<SyllabusTopicEntity>>

    @Query("SELECT COUNT(*) FROM syllabus_topics")
    fun observeSyllabusTopicCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM syllabus_topics")
    suspend fun getSyllabusTopicCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSyllabusTopics(topics: List<SyllabusTopicEntity>)

    // --- Reward Profile ---
    @Query("SELECT * FROM reward_profile WHERE userId = :userId LIMIT 1")
    fun observeRewardProfile(userId: String): Flow<LocalRewardProfileEntity?>

    @Query("SELECT * FROM reward_profile WHERE userId = :userId LIMIT 1")
    suspend fun getRewardProfile(userId: String): LocalRewardProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRewardProfile(profile: LocalRewardProfileEntity)

    // --- Node Progress ---
    @Query("SELECT * FROM node_progress WHERE userId = :userId ORDER BY semester ASC, nodeId ASC")
    fun observeNodeProgress(userId: String): Flow<List<LocalNodeProgressEntity>>

    @Query("SELECT COUNT(*) FROM node_progress WHERE userId = :userId")
    fun observeTrackedNodeCount(userId: String): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNodeProgress(entry: LocalNodeProgressEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAllNodeProgress(entries: List<LocalNodeProgressEntity>)

    // --- Study Logs ---
    @Query("SELECT * FROM study_logs WHERE userId = :userId ORDER BY createdAtMillis DESC")
    fun observeStudyLogs(userId: String): Flow<List<LocalStudyLogEntity>>

    @Query("SELECT COUNT(*) FROM study_logs WHERE userId = :userId")
    fun observeStudyLogCount(userId: String): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStudyLog(log: LocalStudyLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAllStudyLogs(logs: List<LocalStudyLogEntity>)

    // --- Notes ---
    @Query("SELECT * FROM study_notes WHERE userId = :userId ORDER BY updatedAtMillis DESC")
    fun observeNotes(userId: String): Flow<List<LocalStudyNoteEntity>>

    @Query("SELECT COUNT(*) FROM study_notes WHERE userId = :userId")
    fun observeNoteCount(userId: String): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNote(note: LocalStudyNoteEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAllNotes(notes: List<LocalStudyNoteEntity>)

    @Query("DELETE FROM study_notes WHERE userId = :userId AND id = :noteId")
    suspend fun deleteNoteById(userId: String, noteId: String)

    // --- Maintenance / Play Store Data Controls ---
    @Query("DELETE FROM node_progress WHERE userId = :userId")
    suspend fun clearProgressForUser(userId: String)

    @Query("DELETE FROM study_logs WHERE userId = :userId")
    suspend fun clearStudyLogsForUser(userId: String)

    @Query("DELETE FROM study_notes WHERE userId = :userId")
    suspend fun clearNotesForUser(userId: String)

    @Query("DELETE FROM reward_profile WHERE userId = :userId")
    suspend fun clearProfileForUser(userId: String)

    @Query("DELETE FROM syllabus_topics")
    suspend fun clearSyllabusTopics()
}
