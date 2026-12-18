package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Pharma Explorer",
    val currentSemester: Long = 1L,
    val xp: Long = 0L,
    val coins: Long = 50L,
    val hearts: Long = 5L,
    val streakDays: Long = 1L,
    val streakFreezes: Long = 0L,
    val lastStudyDayKey: String = "",
    val dailyGoalMinutes: Long = 30L,
    val avatarTheme: String = "EMERALD",
    val unlockedThemes: List<String> = listOf("EMERALD"),
    val unlockedBadges: List<String> = emptyList(),
    val claimedChestIds: List<String> = emptyList(),
    val totalStudyMinutes: Long = 0L,
    val totalQuestsWon: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class NodeProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val nodeId: String = "",
    val semester: Long = 1L,
    val stars: Long = 0L,
    val bestScore: Long = 0L,
    val completedTopics: List<String> = emptyList(),
    val questCleared: Boolean = false,
    val flashcardsReviewed: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudyLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val subjectCode: String = "",
    val subjectTitle: String = "",
    val emoji: String = "💊",
    val minutes: Long = 0L,
    val xpEarned: Long = 0L,
    val coinsEarned: Long = 0L,
    val dayKey: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudyNote(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val body: String = "",
    val subjectCode: String = "",
    val emoji: String = "📝",
    val done: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

// --- Static NEP 2020 Curriculum & Journey Map Models ---

enum class NodeKind {
    LESSON,
    LAB,
    TREASURE,
    BOSS
}

enum class CourseCategory(val label: String, val emoji: String) {
    CORE("Core", "📘"),
    PRACTICAL("Lab", "🧪"),
    NEP_AEC("AEC/VAC", "🌱"),
    ELECTIVE("Elective", "✨"),
    PROJECT("Project", "🎓")
}

data class SyllabusSubject(
    val code: String,
    val title: String,
    val shortTitle: String,
    val emoji: String,
    val semester: Int,
    val credits: Int,
    val category: CourseCategory,
    val accentHex: Long,
    val units: List<JourneyNode>
)

data class JourneyNode(
    val id: String,
    val semester: Int,
    val subjectCode: String,
    val subjectTitle: String,
    val title: String,
    val subtitle: String,
    val emoji: String,
    val kind: NodeKind,
    val topics: List<String>,
    val xpReward: Int,
    val coinReward: Int
)

data class SemesterRealm(
    val semester: Int,
    val realmName: String,
    val emoji: String,
    val tagline: String,
    val accentHex: Long,
    val softBgHex: Long,
    val totalCredits: Int,
    val subjects: List<SyllabusSubject>
) {
    val journeyNodes: List<JourneyNode>
        get() = subjects.flatMap { it.units }
}

data class StoryStep(
    val npcEmoji: String,
    val npcName: String,
    val sceneBadge: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class FlashcardItem(
    val id: String,
    val frontEmoji: String,
    val frontTerm: String,
    val backAnswer: String,
    val hint: String
)

data class BadgeDefinition(
    val id: String,
    val emoji: String,
    val title: String,
    val description: String,
    val accentHex: Long
)

data class ShopTheme(
    val key: String,
    val emoji: String,
    val title: String,
    val description: String,
    val price: Int,
    val previewHex: Long
)

object LevelRules {
    data class Rank(val level: Int, val title: String, val emoji: String, val minXp: Int, val nextXp: Int)

    fun rankForXp(xp: Int): Rank = when {
        xp < 150 -> Rank(1, "Herb Apprentice", "🌱", 0, 150)
        xp < 400 -> Rank(2, "Mortar Novice", "⚗️", 150, 400)
        xp < 800 -> Rank(3, "Capsule Scout", "💊", 400, 800)
        xp < 1400 -> Rank(4, "Potion Alchemist", "🧪", 800, 1400)
        xp < 2200 -> Rank(5, "Receptor Ranger", "🧬", 1400, 2200)
        xp < 3200 -> Rank(6, "Lab Virtuoso", "🔬", 2200, 3200)
        xp < 4500 -> Rank(7, "Chief Apothecary", "🏥", 3200, 4500)
        else -> Rank(8, "Grand Pharma Master", "👑", 4500, ((xp / 1000) + 1) * 1000)
    }

    val allBadges = listOf(
        BadgeDefinition("first_quest", "🌟", "First Spark", "Clear your first story quest", 0xFFF59E0B),
        BadgeDefinition("streak_3", "🔥", "Hot Mortar", "Reach a 3-day study streak", 0xFFFF6B4A),
        BadgeDefinition("streak_7", "⚡", "Unstoppable Lab", "Hit a 7-day study streak", 0xFFEA580C),
        BadgeDefinition("focus_60", "⏳", "Potion Brewer", "Brew 60+ minutes in Focus Lab", 0xFF0E9F6E),
        BadgeDefinition("quests_5", "🛡️", "Quest Champion", "Clear 5 journey encounters", 0xFF7C5CFC),
        BadgeDefinition("quests_15", "🐉", "Viva Slayer", "Clear 15 journey encounters", 0xFFDB2777),
        BadgeDefinition("chest_hunter", "🎁", "Treasure Seeker", "Open a realm treasure chest", 0xFFD97706),
        BadgeDefinition("xp_1000", "👑", "Golden Mortar", "Earn 1,000 total XP", 0xFFF59E0B),
        BadgeDefinition("note_taker", "📝", "Lab Chronicler", "Save a personal study note", 0xFF0891B2)
    )

    val shopThemes = listOf(
        ShopTheme("EMERALD", "🌿", "Botanical Mint", "Fresh emerald & sunlit cream", 0, 0xFF0E9F6E),
        ShopTheme("CORAL", "🍑", "Citrus Coral", "Warm peachy energy & amber", 120, 0xFFFF6B4A),
        ShopTheme("HONEY", "🍯", "Golden Honey", "Sunny turmeric glow & mint", 160, 0xFFF59E0B),
        ShopTheme("LAVENDER", "🪻", "Lavender Lab", "Playful pastel iris & coral", 200, 0xFF7C5CFC),
        ShopTheme("AQUA", "💧", "Crystal Aqua", "Cool distilled reagent teal", 240, 0xFF0891B2)
    )
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
