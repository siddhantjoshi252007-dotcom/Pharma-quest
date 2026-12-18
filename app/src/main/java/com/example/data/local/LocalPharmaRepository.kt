package com.example.data.local

import com.example.data.NepSyllabusData
import com.example.data.NodeProgress
import com.example.data.StudyLog
import com.example.data.StudyNote
import com.example.data.UserProfile
import com.google.firebase.Timestamp
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.util.Date

class LocalPharmaRepository(private val dao: PharmaDao) {

    fun observeProfile(userId: String): Flow<UserProfile?> =
        dao.observeRewardProfile(userId).map { it?.toDomain() }

    fun observeNodeProgress(userId: String): Flow<List<NodeProgress>> =
        dao.observeNodeProgress(userId).map { list -> list.map { it.toDomain() } }

    fun observeStudyLogs(userId: String): Flow<List<StudyLog>> =
        dao.observeStudyLogs(userId).map { list -> list.map { it.toDomain() } }

    fun observeNotes(userId: String): Flow<List<StudyNote>> =
        dao.observeNotes(userId).map { list -> list.map { it.toDomain() } }

    fun observeOfflineSummary(userId: String): Flow<OfflineDbSummary> =
        combine(
            dao.observeSyllabusTopicCount(),
            dao.observeTrackedNodeCount(userId),
            dao.observeStudyLogCount(userId),
            dao.observeNoteCount(userId)
        ) { topics, nodes, logs, notes ->
            OfflineDbSummary(
                syllabusTopicsCount = topics,
                trackedNodesCount = nodes,
                studyLogsCount = logs,
                notesCount = notes
            )
        }

    suspend fun seedSyllabusIfNeeded(forceReseed: Boolean = false) {
        if (!forceReseed && dao.getSyllabusTopicCount() > 0) return
        val rows = buildList {
            NepSyllabusData.realms.forEach { realm ->
                realm.subjects.forEach { subject ->
                    subject.units.forEach { node ->
                        node.topics.forEachIndexed { idx, topicText ->
                            add(
                                SyllabusTopicEntity(
                                    topicKey = "${node.id}_t$idx",
                                    semester = realm.semester,
                                    realmName = realm.realmName,
                                    subjectCode = subject.code,
                                    subjectTitle = subject.title,
                                    credits = subject.credits,
                                    categoryLabel = subject.category.label,
                                    nodeId = node.id,
                                    nodeTitle = node.title,
                                    nodeKind = node.kind.name,
                                    emoji = node.emoji,
                                    topicIndex = idx,
                                    topicText = topicText,
                                    xpReward = node.xpReward,
                                    coinReward = node.coinReward
                                )
                            )
                        }
                    }
                }
            }
        }
        if (forceReseed) dao.clearSyllabusTopics()
        dao.upsertSyllabusTopics(rows)
    }

    suspend fun ensureLocalProfile(userId: String, displayName: String, todayKey: String) {
        if (dao.getRewardProfile(userId) != null) return
        val safeName = displayName.trim().ifBlank { "Pharma Explorer" }.take(60)
        dao.upsertRewardProfile(
            LocalRewardProfileEntity(
                userId = userId,
                displayName = safeName,
                currentSemester = 1,
                xp = 0L,
                coins = 60L,
                hearts = 5,
                streakDays = 1L,
                streakFreezes = 0,
                lastStudyDayKey = todayKey,
                dailyGoalMinutes = 30,
                avatarTheme = "EMERALD",
                unlockedThemesCsv = "EMERALD",
                unlockedBadgesCsv = "",
                claimedChestIdsCsv = "",
                totalStudyMinutes = 0L,
                totalQuestsWon = 0L,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun cacheRemoteProfile(profile: UserProfile) {
        dao.upsertRewardProfile(profile.toEntity())
    }

    suspend fun updateLocalProfile(userId: String, transform: (LocalRewardProfileEntity) -> LocalRewardProfileEntity) {
        val current = dao.getRewardProfile(userId) ?: return
        dao.upsertRewardProfile(transform(current).copy(updatedAtMillis = System.currentTimeMillis()))
    }

    suspend fun cacheRemoteNodeProgress(userId: String, list: List<NodeProgress>) {
        if (list.isEmpty()) return
        dao.upsertAllNodeProgress(list.map { it.toEntity(userId, pendingSync = false) })
    }

    suspend fun upsertLocalNodeProgress(
        userId: String,
        nodeId: String,
        semester: Int,
        stars: Int,
        bestScore: Int,
        completedTopics: List<String>,
        questCleared: Boolean,
        flashcardsReviewed: Int,
        pendingSync: Boolean
    ) {
        dao.upsertNodeProgress(
            LocalNodeProgressEntity(
                storageKey = "${userId}_$nodeId",
                userId = userId,
                nodeId = nodeId,
                semester = semester.coerceIn(1, 8),
                stars = stars.coerceIn(0, 3),
                bestScore = bestScore.coerceIn(0, 100),
                completedTopicsCsv = completedTopics.distinct().take(30).joinToString("|"),
                questCleared = questCleared,
                flashcardsReviewed = flashcardsReviewed.coerceIn(0, 10_000),
                updatedAtMillis = System.currentTimeMillis(),
                pendingSync = pendingSync
            )
        )
    }

    suspend fun cacheRemoteStudyLogs(userId: String, logs: List<StudyLog>) {
        if (logs.isEmpty()) return
        dao.upsertAllStudyLogs(logs.mapIndexed { idx, log ->
            val id = log.id.ifBlank { "remote_${idx}_${log.createdAt?.seconds ?: 0L}" }
            LocalStudyLogEntity(
                id = id,
                userId = userId,
                subjectCode = log.subjectCode,
                subjectTitle = log.subjectTitle,
                emoji = log.emoji,
                minutes = log.minutes.toInt(),
                xpEarned = log.xpEarned.toInt(),
                coinsEarned = log.coinsEarned.toInt(),
                dayKey = log.dayKey,
                createdAtMillis = (log.createdAt?.seconds ?: 0L) * 1000L
            )
        })
    }

    suspend fun insertLocalStudyLog(
        id: String,
        userId: String,
        subjectCode: String,
        subjectTitle: String,
        emoji: String,
        minutes: Int,
        xpEarned: Int,
        coinsEarned: Int,
        dayKey: String
    ) {
        dao.upsertStudyLog(
            LocalStudyLogEntity(
                id = id,
                userId = userId,
                subjectCode = subjectCode,
                subjectTitle = subjectTitle,
                emoji = emoji,
                minutes = minutes,
                xpEarned = xpEarned,
                coinsEarned = coinsEarned,
                dayKey = dayKey,
                createdAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun cacheRemoteNotes(userId: String, notes: List<StudyNote>) {
        if (notes.isEmpty()) return
        dao.upsertAllNotes(notes.map { note ->
            val now = System.currentTimeMillis()
            LocalStudyNoteEntity(
                id = note.id.ifBlank { "local_$now" },
                userId = userId,
                title = note.title,
                body = note.body,
                subjectCode = note.subjectCode,
                emoji = note.emoji,
                done = note.done,
                createdAtMillis = note.createdAt?.toDate()?.time ?: now,
                updatedAtMillis = note.updatedAt?.toDate()?.time ?: now
            )
        })
    }

    suspend fun upsertLocalNote(
        id: String,
        userId: String,
        title: String,
        body: String,
        subjectCode: String,
        emoji: String,
        done: Boolean
    ) {
        val now = System.currentTimeMillis()
        dao.upsertNote(
            LocalStudyNoteEntity(
                id = id,
                userId = userId,
                title = title,
                body = body,
                subjectCode = subjectCode,
                emoji = emoji,
                done = done,
                createdAtMillis = now,
                updatedAtMillis = now
            )
        )
    }

    suspend fun deleteLocalNote(userId: String, noteId: String) {
        dao.deleteNoteById(userId, noteId)
    }

    suspend fun resetAndReseedSyllabus() {
        seedSyllabusIfNeeded(forceReseed = true)
    }

    // --- Mappers ---
    private fun LocalRewardProfileEntity.toDomain(): UserProfile = UserProfile(
        id = userId,
        userId = userId,
        displayName = displayName,
        currentSemester = currentSemester.toLong(),
        xp = xp,
        coins = coins,
        hearts = hearts.toLong(),
        streakDays = streakDays,
        streakFreezes = streakFreezes.toLong(),
        lastStudyDayKey = lastStudyDayKey,
        dailyGoalMinutes = dailyGoalMinutes.toLong(),
        avatarTheme = avatarTheme,
        unlockedThemes = splitCsv(unlockedThemesCsv).ifEmpty { listOf("EMERALD") },
        unlockedBadges = splitCsv(unlockedBadgesCsv),
        claimedChestIds = splitCsv(claimedChestIdsCsv),
        totalStudyMinutes = totalStudyMinutes,
        totalQuestsWon = totalQuestsWon,
        updatedAt = Timestamp(Date(updatedAtMillis))
    )

    private fun UserProfile.toEntity(): LocalRewardProfileEntity = LocalRewardProfileEntity(
        userId = userId.ifBlank { id },
        displayName = displayName,
        currentSemester = currentSemester.toInt().coerceIn(1, 8),
        xp = xp,
        coins = coins,
        hearts = hearts.toInt().coerceIn(0, 5),
        streakDays = streakDays,
        streakFreezes = streakFreezes.toInt().coerceIn(0, 99),
        lastStudyDayKey = lastStudyDayKey,
        dailyGoalMinutes = dailyGoalMinutes.toInt().coerceIn(5, 480),
        avatarTheme = avatarTheme,
        unlockedThemesCsv = unlockedThemes.distinct().joinToString("|"),
        unlockedBadgesCsv = unlockedBadges.distinct().joinToString("|"),
        claimedChestIdsCsv = claimedChestIds.distinct().joinToString("|"),
        totalStudyMinutes = totalStudyMinutes,
        totalQuestsWon = totalQuestsWon,
        updatedAtMillis = System.currentTimeMillis()
    )

    private fun LocalNodeProgressEntity.toDomain(): NodeProgress = NodeProgress(
        id = nodeId,
        userId = userId,
        nodeId = nodeId,
        semester = semester.toLong(),
        stars = stars.toLong(),
        bestScore = bestScore.toLong(),
        completedTopics = splitCsv(completedTopicsCsv),
        questCleared = questCleared,
        flashcardsReviewed = flashcardsReviewed.toLong(),
        updatedAt = Timestamp(Date(updatedAtMillis))
    )

    private fun NodeProgress.toEntity(userId: String, pendingSync: Boolean): LocalNodeProgressEntity =
        LocalNodeProgressEntity(
            storageKey = "${userId}_$nodeId",
            userId = userId,
            nodeId = nodeId,
            semester = semester.toInt().coerceIn(1, 8),
            stars = stars.toInt().coerceIn(0, 3),
            bestScore = bestScore.toInt().coerceIn(0, 100),
            completedTopicsCsv = completedTopics.distinct().take(30).joinToString("|"),
            questCleared = questCleared,
            flashcardsReviewed = flashcardsReviewed.toInt().coerceIn(0, 10_000),
            updatedAtMillis = updatedAt?.toDate()?.time ?: System.currentTimeMillis(),
            pendingSync = pendingSync
        )

    private fun LocalStudyLogEntity.toDomain(): StudyLog = StudyLog(
        id = id,
        userId = userId,
        subjectCode = subjectCode,
        subjectTitle = subjectTitle,
        emoji = emoji,
        minutes = minutes.toLong(),
        xpEarned = xpEarned.toLong(),
        coinsEarned = coinsEarned.toLong(),
        dayKey = dayKey,
        createdAt = Timestamp(Date(createdAtMillis))
    )

    private fun LocalStudyNoteEntity.toDomain(): StudyNote = StudyNote(
        id = id,
        userId = userId,
        title = title,
        body = body,
        subjectCode = subjectCode,
        emoji = emoji,
        done = done,
        createdAt = Timestamp(Date(createdAtMillis)),
        updatedAt = Timestamp(Date(updatedAtMillis))
    )

    private fun splitCsv(raw: String): List<String> =
        if (raw.isBlank()) emptyList() else raw.split("|").filter { it.isNotBlank() }
}
