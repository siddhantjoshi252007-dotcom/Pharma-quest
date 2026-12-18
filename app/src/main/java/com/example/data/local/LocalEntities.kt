package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "syllabus_topics",
    indices = [Index(value = ["semester"]), Index(value = ["nodeId"])]
)
data class SyllabusTopicEntity(
    @PrimaryKey val topicKey: String,
    val semester: Int,
    val realmName: String,
    val subjectCode: String,
    val subjectTitle: String,
    val credits: Int,
    val categoryLabel: String,
    val nodeId: String,
    val nodeTitle: String,
    val nodeKind: String,
    val emoji: String,
    val topicIndex: Int,
    val topicText: String,
    val xpReward: Int,
    val coinReward: Int
)

@Entity(
    tableName = "node_progress",
    indices = [Index(value = ["userId", "semester"])]
)
data class LocalNodeProgressEntity(
    @PrimaryKey val storageKey: String,
    val userId: String,
    val nodeId: String,
    val semester: Int,
    val stars: Int,
    val bestScore: Int,
    val completedTopicsCsv: String,
    val questCleared: Boolean,
    val flashcardsReviewed: Int,
    val updatedAtMillis: Long,
    val pendingSync: Boolean = false
)

@Entity(tableName = "reward_profile")
data class LocalRewardProfileEntity(
    @PrimaryKey val userId: String,
    val displayName: String,
    val currentSemester: Int,
    val xp: Long,
    val coins: Long,
    val hearts: Int,
    val streakDays: Long,
    val streakFreezes: Int,
    val lastStudyDayKey: String,
    val dailyGoalMinutes: Int,
    val avatarTheme: String,
    val unlockedThemesCsv: String,
    val unlockedBadgesCsv: String,
    val claimedChestIdsCsv: String,
    val totalStudyMinutes: Long,
    val totalQuestsWon: Long,
    val updatedAtMillis: Long
)

@Entity(
    tableName = "study_logs",
    indices = [Index(value = ["userId", "dayKey"])]
)
data class LocalStudyLogEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val subjectCode: String,
    val subjectTitle: String,
    val emoji: String,
    val minutes: Int,
    val xpEarned: Int,
    val coinsEarned: Int,
    val dayKey: String,
    val createdAtMillis: Long
)

@Entity(
    tableName = "study_notes",
    indices = [Index(value = ["userId"])]
)
data class LocalStudyNoteEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val title: String,
    val body: String,
    val subjectCode: String,
    val emoji: String,
    val done: Boolean,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
)

data class OfflineDbSummary(
    val syllabusTopicsCount: Int = 0,
    val trackedNodesCount: Int = 0,
    val studyLogsCount: Int = 0,
    val notesCount: Int = 0
)
