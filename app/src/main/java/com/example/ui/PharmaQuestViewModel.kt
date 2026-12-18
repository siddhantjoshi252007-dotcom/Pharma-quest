package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.JourneyNode
import com.example.data.NodeKind
import com.example.data.NodeProgress
import com.example.data.PharmaRepository
import com.example.data.StudyLog
import com.example.data.StudyNote
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.local.LocalPharmaRepository
import com.example.data.local.OfflineDbSummary
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.UUID

class PharmaQuestViewModel(
    private val repository: PharmaRepository,
    private val localRepository: LocalPharmaRepository,
    private val currentUserId: String,
    private val initialDisplayName: String
) : ViewModel() {

    private val _selectedSemester = MutableStateFlow(1)
    val selectedSemester: StateFlow<Int> = _selectedSemester.asStateFlow()

    private val _feedback = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val feedback: SharedFlow<String> = _feedback.asSharedFlow()

    // Reactive UI state backed by local Room SQLite (works offline + mirrors Firestore cloud sync)
    val profileState: StateFlow<UiState<UserProfile?>> = localRepository.observeProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { error ->
            handleStreamError("localObserveProfile", error) { emit(it) }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading
        )

    val nodeProgressState: StateFlow<UiState<List<NodeProgress>>> = localRepository.observeNodeProgress(currentUserId)
        .map<List<NodeProgress>, UiState<List<NodeProgress>>> { UiState.Success(it) }
        .catch { error ->
            handleStreamError("localObserveNodeProgress", error) { emit(it) }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading
        )

    val studyLogsState: StateFlow<UiState<List<StudyLog>>> = localRepository.observeStudyLogs(currentUserId)
        .map<List<StudyLog>, UiState<List<StudyLog>>> { UiState.Success(it) }
        .catch { error ->
            handleStreamError("localObserveStudyLogs", error) { emit(it) }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading
        )

    val notesState: StateFlow<UiState<List<StudyNote>>> = localRepository.observeNotes(currentUserId)
        .map<List<StudyNote>, UiState<List<StudyNote>>> { UiState.Success(it) }
        .catch { error ->
            handleStreamError("localObserveNotes", error) { emit(it) }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading
        )

    val offlineSummary: StateFlow<OfflineDbSummary> = localRepository.observeOfflineSummary(currentUserId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = OfflineDbSummary()
        )

    init {
        viewModelScope.launch {
            localRepository.seedSyllabusIfNeeded()
            localRepository.ensureLocalProfile(currentUserId, initialDisplayName, PharmaRepository.todayKey())
            val res = repository.ensureProfileExists(currentUserId, initialDisplayName)
            res.onFailure {
                Log.w(TAG, "Cloud profile init deferred (offline mode active): ${it.localizedMessage}")
            }
        }
        startCloudToLocalSync()
    }

    private fun startCloudToLocalSync() {
        viewModelScope.launch {
            repository.observeProfile(currentUserId)
                .catch { error -> logCloudSyncError("syncProfile", error) }
                .collect { remote ->
                    if (remote != null) localRepository.cacheRemoteProfile(remote)
                }
        }
        viewModelScope.launch {
            repository.observeNodeProgress(currentUserId)
                .catch { error -> logCloudSyncError("syncNodeProgress", error) }
                .collect { remoteList ->
                    localRepository.cacheRemoteNodeProgress(currentUserId, remoteList)
                }
        }
        viewModelScope.launch {
            repository.observeStudyLogs(currentUserId)
                .catch { error -> logCloudSyncError("syncStudyLogs", error) }
                .collect { remoteLogs ->
                    localRepository.cacheRemoteStudyLogs(currentUserId, remoteLogs)
                }
        }
        viewModelScope.launch {
            repository.observeNotes(currentUserId)
                .catch { error -> logCloudSyncError("syncNotes", error) }
                .collect { remoteNotes ->
                    localRepository.cacheRemoteNotes(currentUserId, remoteNotes)
                }
        }
    }

    private fun logCloudSyncError(op: String, error: Throwable) {
        val fsError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (fsError == null && error is CancellationException) throw error
        Log.w(TAG, "Cloud sync paused for $op", fsError ?: error)
    }

    private suspend fun handleStreamError(
        op: String,
        error: Throwable,
        emitError: suspend (UiState.Error) -> Unit
    ) {
        val fsError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (fsError == null && error is CancellationException) throw error
        val root = fsError ?: error
        Log.w(TAG, "Error in $op", root)
        emitError(UiState.Error(root.localizedMessage ?: "Failed to read local database"))
    }

    private fun currentProfile(): UserProfile? =
        (profileState.value as? UiState.Success)?.data

    private fun currentProgressList(): List<NodeProgress> =
        (nodeProgressState.value as? UiState.Success)?.data.orEmpty()

    fun selectSemester(semester: Int) {
        val clamped = semester.coerceIn(1, 8)
        _selectedSemester.value = clamped
        viewModelScope.launch {
            localRepository.updateLocalProfile(currentUserId) { it.copy(currentSemester = clamped) }
            repository.updateProfileFields(currentUserId, mapOf("currentSemester" to clamped))
        }
    }

    fun reseedOfflineSyllabus() {
        viewModelScope.launch {
            localRepository.resetAndReseedSyllabus()
            _feedback.tryEmit("Offline NEP 2020 syllabus refreshed! 📦")
        }
    }

    private fun computeNextStreak(profile: UserProfile): Pair<Long, String> {
        val today = PharmaRepository.todayKey()
        if (profile.lastStudyDayKey == today) {
            return profile.streakDays.coerceAtLeast(1L) to today
        }
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        val yesterday = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
        val next = when {
            profile.lastStudyDayKey == yesterday -> profile.streakDays + 1L
            profile.streakFreezes > 0L -> profile.streakDays + 1L
            else -> 1L
        }
        return next to today
    }

    private fun evaluateBadges(
        profile: UserProfile,
        xp: Long,
        streak: Long,
        minutes: Long,
        questsWon: Long,
        claimedChests: List<String>,
        addedNote: Boolean = false
    ): List<String> {
        val badges = profile.unlockedBadges.toMutableSet()
        if (questsWon >= 1) badges.add("first_quest")
        if (streak >= 3) badges.add("streak_3")
        if (streak >= 7) badges.add("streak_7")
        if (minutes >= 60) badges.add("focus_60")
        if (questsWon >= 5) badges.add("quests_5")
        if (questsWon >= 15) badges.add("quests_15")
        if (claimedChests.isNotEmpty()) badges.add("chest_hunter")
        if (xp >= 1000) badges.add("xp_1000")
        if (addedNote) badges.add("note_taker")
        return badges.toList().take(40)
    }

    fun toggleTopicCompleted(node: JourneyNode, topicId: String) {
        val existing = currentProgressList().firstOrNull { it.nodeId == node.id }
        val currentTopics = existing?.completedTopics.orEmpty().toMutableSet()
        val adding = !currentTopics.contains(topicId)
        if (adding) currentTopics.add(topicId) else currentTopics.remove(topicId)
        val stars = (existing?.stars ?: 0L).toInt()
        val bestScore = (existing?.bestScore ?: 0L).toInt()
        val cleared = existing?.questCleared ?: false
        val fcReviewed = (existing?.flashcardsReviewed ?: 0L).toInt()
        val topicsList = currentTopics.toList()

        viewModelScope.launch {
            localRepository.upsertLocalNodeProgress(
                userId = currentUserId,
                nodeId = node.id,
                semester = node.semester,
                stars = stars,
                bestScore = bestScore,
                completedTopics = topicsList,
                questCleared = cleared,
                flashcardsReviewed = fcReviewed,
                pendingSync = true
            )
            if (adding) {
                val profile = currentProfile()
                if (profile != null) {
                    val (streak, dayKey) = computeNextStreak(profile)
                    val newXp = (profile.xp + 15L).coerceAtMost(10_000_000L)
                    val newCoins = (profile.coins + 5L).coerceAtMost(10_000_000L)
                    val badges = evaluateBadges(profile, newXp, streak, profile.totalStudyMinutes, profile.totalQuestsWon, profile.claimedChestIds)
                    localRepository.updateLocalProfile(currentUserId) {
                        it.copy(
                            xp = newXp,
                            coins = newCoins,
                            streakDays = streak,
                            lastStudyDayKey = dayKey,
                            unlockedBadgesCsv = badges.joinToString("|")
                        )
                    }
                    repository.updateProfileFields(
                        currentUserId,
                        mapOf(
                            "xp" to newXp,
                            "coins" to newCoins,
                            "streakDays" to streak,
                            "lastStudyDayKey" to dayKey,
                            "unlockedBadges" to badges
                        )
                    )
                }
                _feedback.tryEmit("Topic mastered! +15 XP • +5 🪙")
            }
            val res = repository.upsertNodeProgress(
                userId = currentUserId,
                nodeId = node.id,
                semester = node.semester,
                stars = stars,
                bestScore = bestScore,
                completedTopics = topicsList,
                questCleared = cleared,
                flashcardsReviewed = fcReviewed
            )
            if (res.isSuccess) {
                localRepository.upsertLocalNodeProgress(
                    currentUserId, node.id, node.semester, stars, bestScore, topicsList, cleared, fcReviewed, pendingSync = false
                )
            }
        }
    }

    fun completeStoryQuest(node: JourneyNode, scorePercent: Int, heartsLeft: Int) {
        val existing = currentProgressList().firstOrNull { it.nodeId == node.id }
        val earnedStars = when {
            scorePercent >= 95 -> 3
            scorePercent >= 65 -> 2
            scorePercent >= 30 -> 1
            else -> 0
        }
        val passed = earnedStars >= 1
        val bestStars = maxOf((existing?.stars ?: 0L).toInt(), earnedStars)
        val bestScore = maxOf((existing?.bestScore ?: 0L).toInt(), scorePercent)
        val wasCleared = existing?.questCleared == true
        val finalCleared = wasCleared || passed
        val topics = existing?.completedTopics.orEmpty()
        val fcReviewed = (existing?.flashcardsReviewed ?: 0L).toInt()

        viewModelScope.launch {
            localRepository.upsertLocalNodeProgress(
                currentUserId, node.id, node.semester, bestStars, bestScore, topics, finalCleared, fcReviewed, pendingSync = true
            )
            val profile = currentProfile()
            if (profile != null) {
                val (streak, dayKey) = computeNextStreak(profile)
                val xpGain = if (passed) node.xpReward.toLong() else 10L
                val coinGain = if (passed) node.coinReward.toLong() else 5L
                val newXp = (profile.xp + xpGain).coerceAtMost(10_000_000L)
                val newCoins = (profile.coins + coinGain).coerceAtMost(10_000_000L)
                val newQuestsWon = if (passed && !wasCleared) profile.totalQuestsWon + 1L else profile.totalQuestsWon
                val nextHearts = heartsLeft.coerceIn(1, 5).toLong()
                val badges = evaluateBadges(profile, newXp, streak, profile.totalStudyMinutes, newQuestsWon, profile.claimedChestIds)
                localRepository.updateLocalProfile(currentUserId) {
                    it.copy(
                        xp = newXp,
                        coins = newCoins,
                        hearts = nextHearts.toInt(),
                        streakDays = streak,
                        lastStudyDayKey = dayKey,
                        totalQuestsWon = newQuestsWon,
                        unlockedBadgesCsv = badges.joinToString("|")
                    )
                }
                repository.updateProfileFields(
                    currentUserId,
                    mapOf(
                        "xp" to newXp,
                        "coins" to newCoins,
                        "hearts" to nextHearts,
                        "streakDays" to streak,
                        "lastStudyDayKey" to dayKey,
                        "totalQuestsWon" to newQuestsWon,
                        "unlockedBadges" to badges
                    )
                )
                _feedback.tryEmit(
                    if (passed) "${node.emoji} Quest cleared! +$xpGain XP • +$coinGain 🪙"
                    else "Nice try! +10 XP practice bonus 💪"
                )
            }
            val sync = repository.upsertNodeProgress(
                currentUserId, node.id, node.semester, bestStars, bestScore, topics, finalCleared, fcReviewed
            )
            if (sync.isSuccess) {
                localRepository.upsertLocalNodeProgress(
                    currentUserId, node.id, node.semester, bestStars, bestScore, topics, finalCleared, fcReviewed, pendingSync = false
                )
            }
        }
    }

    fun recordFlashcardsReviewed(node: JourneyNode, count: Int) {
        val existing = currentProgressList().firstOrNull { it.nodeId == node.id }
        val newTotal = ((existing?.flashcardsReviewed ?: 0L).toInt() + count).coerceAtMost(10_000)
        val stars = (existing?.stars ?: 0L).toInt()
        val bestScore = (existing?.bestScore ?: 0L).toInt()
        val topics = existing?.completedTopics.orEmpty()
        val cleared = existing?.questCleared ?: false

        viewModelScope.launch {
            localRepository.upsertLocalNodeProgress(
                currentUserId, node.id, node.semester, stars, bestScore, topics, cleared, newTotal, pendingSync = true
            )
            val profile = currentProfile()
            if (profile != null) {
                val newXp = (profile.xp + 25L).coerceAtMost(10_000_000L)
                val newCoins = (profile.coins + 10L).coerceAtMost(10_000_000L)
                localRepository.updateLocalProfile(currentUserId) { it.copy(xp = newXp, coins = newCoins) }
                repository.updateProfileFields(currentUserId, mapOf("xp" to newXp, "coins" to newCoins))
            }
            repository.upsertNodeProgress(
                currentUserId, node.id, node.semester, stars, bestScore, topics, cleared, newTotal
            )
            _feedback.tryEmit("Deck revised! +25 XP • +10 🪙")
        }
    }

    fun claimTreasureChest(node: JourneyNode) {
        if (node.kind != NodeKind.TREASURE) return
        val profile = currentProfile() ?: return
        if (profile.claimedChestIds.contains(node.id)) {
            _feedback.tryEmit("Already claimed this treasure chest! 🎁")
            return
        }
        viewModelScope.launch {
            val newClaimed = (profile.claimedChestIds + node.id).distinct().take(40)
            val newXp = (profile.xp + node.xpReward).coerceAtMost(10_000_000L)
            val newCoins = (profile.coins + node.coinReward).coerceAtMost(10_000_000L)
            val (streak, dayKey) = computeNextStreak(profile)
            val badges = evaluateBadges(profile, newXp, streak, profile.totalStudyMinutes, profile.totalQuestsWon, newClaimed)
            localRepository.upsertLocalNodeProgress(
                currentUserId, node.id, node.semester, 3, 100, listOf("claimed"), true, 0, pendingSync = true
            )
            localRepository.updateLocalProfile(currentUserId) {
                it.copy(
                    xp = newXp,
                    coins = newCoins,
                    claimedChestIdsCsv = newClaimed.joinToString("|"),
                    streakDays = streak,
                    lastStudyDayKey = dayKey,
                    unlockedBadgesCsv = badges.joinToString("|")
                )
            }
            repository.upsertNodeProgress(
                currentUserId, node.id, node.semester, 3, 100, listOf("claimed"), true, 0
            )
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "xp" to newXp,
                    "coins" to newCoins,
                    "claimedChestIds" to newClaimed,
                    "streakDays" to streak,
                    "lastStudyDayKey" to dayKey,
                    "unlockedBadges" to badges
                )
            )
            _feedback.tryEmit("🎁 Treasure opened! +${node.coinReward} Coins & +${node.xpReward} XP!")
        }
    }

    fun logFocusBrew(subjectCode: String, subjectTitle: String, emoji: String, minutes: Int) {
        val safeMinutes = minutes.coerceIn(1, 240)
        val xpGain = (safeMinutes * 3).coerceIn(10, 1000)
        val coinGain = safeMinutes.coerceIn(5, 400)
        val dayKey = PharmaRepository.todayKey()
        val localId = "brew_${UUID.randomUUID().toString().take(12)}"
        viewModelScope.launch {
            localRepository.insertLocalStudyLog(
                id = localId,
                userId = currentUserId,
                subjectCode = subjectCode,
                subjectTitle = subjectTitle,
                emoji = emoji,
                minutes = safeMinutes,
                xpEarned = xpGain,
                coinsEarned = coinGain,
                dayKey = dayKey
            )
            val profile = currentProfile()
            if (profile != null) {
                val (streak, nextDay) = computeNextStreak(profile)
                val newXp = (profile.xp + xpGain).coerceAtMost(10_000_000L)
                val newCoins = (profile.coins + coinGain).coerceAtMost(10_000_000L)
                val newTotalMin = (profile.totalStudyMinutes + safeMinutes).coerceAtMost(10_000_000L)
                val badges = evaluateBadges(profile, newXp, streak, newTotalMin, profile.totalQuestsWon, profile.claimedChestIds)
                localRepository.updateLocalProfile(currentUserId) {
                    it.copy(
                        xp = newXp,
                        coins = newCoins,
                        totalStudyMinutes = newTotalMin,
                        streakDays = streak,
                        lastStudyDayKey = nextDay,
                        unlockedBadgesCsv = badges.joinToString("|")
                    )
                }
                repository.updateProfileFields(
                    currentUserId,
                    mapOf(
                        "xp" to newXp,
                        "coins" to newCoins,
                        "totalStudyMinutes" to newTotalMin,
                        "streakDays" to streak,
                        "lastStudyDayKey" to nextDay,
                        "unlockedBadges" to badges
                    )
                )
            }
            repository.addStudyLog(
                currentUserId, subjectCode, subjectTitle, emoji, safeMinutes, xpGain, coinGain, logId = localId
            )
            _feedback.tryEmit("⚗️ Potion brewed! +$xpGain XP • +$coinGain 🪙")
        }
    }

    fun addNote(title: String, body: String, subjectCode: String, emoji: String) {
        if (title.isBlank()) {
            _feedback.tryEmit("Please enter a note title first 📝")
            return
        }
        val localId = "note_${UUID.randomUUID().toString().take(12)}"
        viewModelScope.launch {
            localRepository.upsertLocalNote(
                id = localId,
                userId = currentUserId,
                title = title.trim().take(100),
                body = body.trim().take(1000),
                subjectCode = subjectCode.trim().ifBlank { "GEN" }.take(24),
                emoji = emoji.trim().ifBlank { "📝" }.take(16),
                done = false
            )
            val profile = currentProfile()
            if (profile != null) {
                val badges = evaluateBadges(
                    profile, profile.xp + 10L, profile.streakDays,
                    profile.totalStudyMinutes, profile.totalQuestsWon, profile.claimedChestIds, addedNote = true
                )
                val newXp = (profile.xp + 10L).coerceAtMost(10_000_000L)
                localRepository.updateLocalProfile(currentUserId) {
                    it.copy(xp = newXp, unlockedBadgesCsv = badges.joinToString("|"))
                }
                repository.updateProfileFields(
                    currentUserId,
                    mapOf("xp" to newXp, "unlockedBadges" to badges)
                )
            }
            repository.addNote(currentUserId, title, body, subjectCode, emoji, noteId = localId)
            _feedback.tryEmit("Note saved offline & syncing! +10 XP ✨")
        }
    }

    fun toggleNoteDone(note: StudyNote) {
        val nextDone = !note.done
        viewModelScope.launch {
            localRepository.upsertLocalNote(
                note.id, currentUserId, note.title, note.body, note.subjectCode, note.emoji, nextDone
            )
            repository.toggleNoteDone(currentUserId, note.id, nextDone)
        }
    }

    fun deleteNote(note: StudyNote) {
        viewModelScope.launch {
            localRepository.deleteLocalNote(currentUserId, note.id)
            repository.deleteNote(currentUserId, note.id)
            _feedback.tryEmit("Note removed")
        }
    }

    fun buyHeartRefill() {
        val profile = currentProfile() ?: return
        if (profile.hearts >= 5L) {
            _feedback.tryEmit("Hearts are already full! ❤️")
            return
        }
        if (profile.coins < 40L) {
            _feedback.tryEmit("Need 40 🪙 to refill hearts!")
            return
        }
        viewModelScope.launch {
            val nextCoins = profile.coins - 40L
            localRepository.updateLocalProfile(currentUserId) { it.copy(coins = nextCoins, hearts = 5) }
            repository.updateProfileFields(currentUserId, mapOf("coins" to nextCoins, "hearts" to 5L))
            _feedback.tryEmit("Hearts refilled to 5/5! ❤️")
        }
    }

    fun buyStreakFreeze() {
        val profile = currentProfile() ?: return
        if (profile.coins < 80L) {
            _feedback.tryEmit("Need 80 🪙 for a Streak Freeze! 🧊")
            return
        }
        viewModelScope.launch {
            val nextCoins = profile.coins - 80L
            val nextFreezes = (profile.streakFreezes + 1L).coerceAtMost(99L)
            localRepository.updateLocalProfile(currentUserId) { it.copy(coins = nextCoins, streakFreezes = nextFreezes.toInt()) }
            repository.updateProfileFields(currentUserId, mapOf("coins" to nextCoins, "streakFreezes" to nextFreezes))
            _feedback.tryEmit("Streak Freeze added to inventory! 🧊")
        }
    }

    fun selectOrBuyTheme(themeKey: String, price: Int) {
        val profile = currentProfile() ?: return
        val owned = profile.unlockedThemes
        if (owned.contains(themeKey)) {
            viewModelScope.launch {
                localRepository.updateLocalProfile(currentUserId) { it.copy(avatarTheme = themeKey) }
                repository.updateProfileFields(currentUserId, mapOf("avatarTheme" to themeKey))
                _feedback.tryEmit("Theme switched! ✨")
            }
            return
        }
        if (profile.coins < price.toLong()) {
            _feedback.tryEmit("Need $price 🪙 to unlock this theme!")
            return
        }
        viewModelScope.launch {
            val nextOwned = (owned + themeKey).distinct().take(10)
            val nextCoins = profile.coins - price.toLong()
            localRepository.updateLocalProfile(currentUserId) {
                it.copy(coins = nextCoins, unlockedThemesCsv = nextOwned.joinToString("|"), avatarTheme = themeKey)
            }
            repository.updateProfileFields(
                currentUserId,
                mapOf("coins" to nextCoins, "unlockedThemes" to nextOwned, "avatarTheme" to themeKey)
            )
            _feedback.tryEmit("Unlocked & applied new theme! 🎨")
        }
    }

    fun updateDailyGoal(minutes: Int) {
        val clamped = minutes.coerceIn(5, 480)
        viewModelScope.launch {
            localRepository.updateLocalProfile(currentUserId) { it.copy(dailyGoalMinutes = clamped) }
            repository.updateProfileFields(currentUserId, mapOf("dailyGoalMinutes" to clamped))
            _feedback.tryEmit("Daily goal set to $clamped min 🎯")
        }
    }

    private companion object {
        const val TAG = "PharmaQuestVM"
        const val STOP_TIMEOUT_MS = 5000L
    }
}
