package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.util.Calendar
import java.util.concurrent.TimeUnit

enum class Platform(val label: String) {
    LEETCODE("LeetCode"),
    CODEFORCES("Codeforces"),
    GFG("GFG"),
    HACKERRANK("HackerRank"),
    OTHER("Other");

    companion object {
        fun fromRaw(raw: String?): Platform =
            entries.firstOrNull { it.name == raw } ?: LEETCODE
    }
}

enum class Difficulty(val label: String, val xpReward: Int) {
    EASY("Easy", 10),
    MEDIUM("Medium", 25),
    HARD("Hard", 50);

    companion object {
        fun fromRaw(raw: String?): Difficulty =
            entries.firstOrNull { it.name == raw } ?: MEDIUM
    }
}

enum class ProblemStatus(val label: String) {
    TODO("To Do"),
    IN_PROGRESS("Solving"),
    SOLVED("Solved"),
    REVIEW("Review");

    companion object {
        fun fromRaw(raw: String?): ProblemStatus =
            entries.firstOrNull { it.name == raw } ?: TODO
    }
}

enum class CoachMode(val label: String, val shortHint: String) {
    EXPLAIN("Explain", "Intuition, analogy & Big-O"),
    HINTS("Hints", "Progressive nudges, no spoilers"),
    REVIEW("Review", "Feedback on notes or code"),
    QUIZ("Quiz Me", "Quick concept check"),
    CHAT("Ask Tutor", "Open follow-up Q&A");

    companion object {
        fun fromRaw(raw: String?): CoachMode =
            entries.firstOrNull { it.name == raw } ?: EXPLAIN
    }
}

enum class LeaderboardSort(val label: String) {
    XP("XP"),
    SOLVED("Solved"),
    STREAK("Streak"),
    HARD("Hard")
}

object DsaCatalog {
    val ALL_TAGS = listOf(
        "Arrays",
        "Hash Map",
        "Two Pointers",
        "Sliding Window",
        "Binary Search",
        "Linked List",
        "Stack",
        "Queue",
        "Trees",
        "Graphs",
        "Dynamic Programming",
        "Greedy",
        "Backtracking",
        "Heap",
        "Trie",
        "Intervals",
        "Math",
        "Bit Manipulation"
    )

    val COMPLEXITY_PRESETS = listOf(
        "O(1)",
        "O(log n)",
        "O(n)",
        "O(n log n)",
        "O(n²)",
        "O(V + E)",
        "O(2ⁿ)"
    )

    val TARGET_TRACKS = listOf(
        "FAANG Prep",
        "Foundations",
        "Blind 75",
        "CP Grind",
        "Daily Habit"
    )

    data class EssentialTemplate(
        val problemNumber: Int,
        val title: String,
        val difficulty: Difficulty,
        val tags: List<String>,
        val timeComplexity: String,
        val spaceComplexity: String,
        val url: String
    )

    // Built-in reference catalog for 1-tap adding into the user's own tracker
    val CURATED_ESSENTIALS = listOf(
        EssentialTemplate(1, "Two Sum", Difficulty.EASY, listOf("Arrays", "Hash Map"), "O(n)", "O(n)", "https://leetcode.com/problems/two-sum/"),
        EssentialTemplate(121, "Best Time to Buy and Sell Stock", Difficulty.EASY, listOf("Arrays", "Sliding Window"), "O(n)", "O(1)", "https://leetcode.com/problems/best-time-to-buy-and-sell-stock/"),
        EssentialTemplate(20, "Valid Parentheses", Difficulty.EASY, listOf("Stack"), "O(n)", "O(n)", "https://leetcode.com/problems/valid-parentheses/"),
        EssentialTemplate(21, "Merge Two Sorted Lists", Difficulty.EASY, listOf("Linked List"), "O(n + m)", "O(1)", "https://leetcode.com/problems/merge-two-sorted-lists/"),
        EssentialTemplate(704, "Binary Search", Difficulty.EASY, listOf("Binary Search", "Arrays"), "O(log n)", "O(1)", "https://leetcode.com/problems/binary-search/"),
        EssentialTemplate(15, "3Sum", Difficulty.MEDIUM, listOf("Arrays", "Two Pointers"), "O(n²)", "O(1)", "https://leetcode.com/problems/3sum/"),
        EssentialTemplate(3, "Longest Substring Without Repeating Characters", Difficulty.MEDIUM, listOf("Sliding Window", "Hash Map"), "O(n)", "O(min(n,m))", "https://leetcode.com/problems/longest-substring-without-repeating-characters/"),
        EssentialTemplate(53, "Maximum Subarray", Difficulty.MEDIUM, listOf("Arrays", "Dynamic Programming"), "O(n)", "O(1)", "https://leetcode.com/problems/maximum-subarray/"),
        EssentialTemplate(102, "Binary Tree Level Order Traversal", Difficulty.MEDIUM, listOf("Trees", "Queue"), "O(n)", "O(n)", "https://leetcode.com/problems/binary-tree-level-order-traversal/"),
        EssentialTemplate(200, "Number of Islands", Difficulty.MEDIUM, listOf("Graphs"), "O(m·n)", "O(m·n)", "https://leetcode.com/problems/number-of-islands/"),
        EssentialTemplate(146, "LRU Cache", Difficulty.MEDIUM, listOf("Hash Map", "Linked List"), "O(1)", "O(capacity)", "https://leetcode.com/problems/lru-cache/"),
        EssentialTemplate(322, "Coin Change", Difficulty.MEDIUM, listOf("Dynamic Programming"), "O(n·amount)", "O(amount)", "https://leetcode.com/problems/coin-change/"),
        EssentialTemplate(207, "Course Schedule", Difficulty.MEDIUM, listOf("Graphs"), "O(V + E)", "O(V + E)", "https://leetcode.com/problems/course-schedule/"),
        EssentialTemplate(56, "Merge Intervals", Difficulty.MEDIUM, listOf("Intervals", "Arrays"), "O(n log n)", "O(n)", "https://leetcode.com/problems/merge-intervals/"),
        EssentialTemplate(208, "Implement Trie (Prefix Tree)", Difficulty.MEDIUM, listOf("Trie"), "O(L)", "O(L)", "https://leetcode.com/problems/implement-trie-prefix-tree/"),
        EssentialTemplate(78, "Subsets", Difficulty.MEDIUM, listOf("Backtracking"), "O(n·2ⁿ)", "O(n)", "https://leetcode.com/problems/subsets/"),
        EssentialTemplate(23, "Merge k Sorted Lists", Difficulty.HARD, listOf("Heap", "Linked List"), "O(N log k)", "O(k)", "https://leetcode.com/problems/merge-k-sorted-lists/"),
        EssentialTemplate(42, "Trapping Rain Water", Difficulty.HARD, listOf("Two Pointers", "Stack", "Arrays"), "O(n)", "O(1)", "https://leetcode.com/problems/trapping-rain-water/"),
        EssentialTemplate(76, "Minimum Window Substring", Difficulty.HARD, listOf("Sliding Window", "Hash Map"), "O(n)", "O(k)", "https://leetcode.com/problems/minimum-window-substring/"),
        EssentialTemplate(295, "Find Median from Data Stream", Difficulty.HARD, listOf("Heap"), "O(log n)", "O(n)", "https://leetcode.com/problems/find-median-from-data-stream/")
    )
}

@Keep
@IgnoreExtraProperties
data class Problem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val problemNumber: Long? = null,
    val platform: String = Platform.LEETCODE.name,
    val difficulty: String = Difficulty.MEDIUM.name,
    val status: String = ProblemStatus.TODO.name,
    val tags: List<String> = emptyList(),
    val url: String? = null,
    val timeComplexity: String? = null,
    val spaceComplexity: String? = null,
    val notes: String? = null,
    val solutionSnippet: String? = null,
    val attempts: Long = 1L,
    val confidence: Long = 3L,
    val bookmarked: Boolean = false,
    val solvedAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val platformEnum: Platform get() = Platform.fromRaw(platform)
    val difficultyEnum: Difficulty get() = Difficulty.fromRaw(difficulty)
    val statusEnum: ProblemStatus get() = ProblemStatus.fromRaw(status)
}

@Keep
@IgnoreExtraProperties
data class SavedExplanation(
    @DocumentId val id: String = "",
    val userId: String = "",
    val problemId: String? = null,
    val problemTitle: String? = null,
    val topic: String = "",
    val mode: String = CoachMode.EXPLAIN.name,
    val prompt: String = "",
    val content: String = "",
    val tags: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val modeEnum: CoachMode get() = CoachMode.fromRaw(mode)
}

@Keep
@IgnoreExtraProperties
data class PublicProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Coder",
    val handle: String = "coder",
    val photoUrl: String? = null,
    val visibility: String = "public",
    val solvedCount: Long = 0L,
    val easyCount: Long = 0L,
    val mediumCount: Long = 0L,
    val hardCount: Long = 0L,
    val streakDays: Long = 0L,
    val xpScore: Long = 0L,
    val dailyGoal: Long = 2L,
    val topTag: String = "Arrays",
    val targetTrack: String = "FAANG Prep",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Sprint(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val title: String = "",
    val tagFocus: String = "Arrays",
    val targetCount: Long = 10L,
    val memberUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class TopicMastery(
    val tag: String,
    val solved: Int,
    val total: Int,
    val avgConfidence: Float
)

data class DashboardStats(
    val totalTracked: Int = 0,
    val totalSolved: Int = 0,
    val easySolved: Int = 0,
    val mediumSolved: Int = 0,
    val hardSolved: Int = 0,
    val reviewCount: Int = 0,
    val inProgressCount: Int = 0,
    val solvedToday: Int = 0,
    val streakDays: Int = 0,
    val xpScore: Int = 0,
    val topTag: String = "Arrays",
    val weakestTag: String? = null,
    val heatmapCounts: List<Int> = List(84) { 0 }, // 12 weeks x 7 days
    val topicMastery: List<TopicMastery> = emptyList(),
    val reviewQueue: List<Problem> = emptyList()
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface CoachUiState {
    data object Idle : CoachUiState
    data object Loading : CoachUiState
    data class Streaming(val text: String, val mode: CoachMode, val topic: String, val prompt: String) : CoachUiState
    data class Success(val text: String, val mode: CoachMode, val topic: String, val prompt: String) : CoachUiState
    data class Error(val message: String) : CoachUiState
}

data class ChatTurn(
    val isUser: Boolean,
    val text: String
)

object StatsCalculator {
    private fun dayEpoch(timeMillis: Long): Long {
        val cal = Calendar.getInstance().apply {
            this.timeInMillis = timeMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return TimeUnit.MILLISECONDS.toDays(cal.timeInMillis)
    }

    fun compute(problems: List<Problem>): DashboardStats {
        val solvedProblems = problems.filter { it.statusEnum == ProblemStatus.SOLVED }
        val easy = solvedProblems.count { it.difficultyEnum == Difficulty.EASY }
        val medium = solvedProblems.count { it.difficultyEnum == Difficulty.MEDIUM }
        val hard = solvedProblems.count { it.difficultyEnum == Difficulty.HARD }
        val reviewQueue = problems.filter {
            it.statusEnum == ProblemStatus.REVIEW || it.statusEnum == ProblemStatus.IN_PROGRESS
        }.sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }

        val todayEpoch = dayEpoch(System.currentTimeMillis())
        val activityByDay = mutableMapOf<Long, Int>()
        problems.forEach { p ->
            val ts = (if (p.statusEnum == ProblemStatus.SOLVED) p.solvedAt else null)
                ?: p.updatedAt
                ?: p.createdAt
            if (ts != null) {
                val d = dayEpoch(ts.toDate().time)
                activityByDay[d] = (activityByDay[d] ?: 0) + 1
            }
        }

        val solvedToday = solvedProblems.count { p ->
            val ts = p.solvedAt ?: p.updatedAt ?: p.createdAt
            ts != null && dayEpoch(ts.toDate().time) == todayEpoch
        }

        // Streak: count consecutive active days ending today or yesterday
        var streak = 0
        var checkDay = if ((activityByDay[todayEpoch] ?: 0) > 0) todayEpoch else todayEpoch - 1
        while ((activityByDay[checkDay] ?: 0) > 0) {
            streak++
            checkDay--
        }

        // 12-week (84 day) heatmap oldest -> newest
        val heatmap = (83 downTo 0).map { offset ->
            activityByDay[todayEpoch - offset] ?: 0
        }

        val tagStats = mutableMapOf<String, MutableList<Problem>>()
        problems.forEach { p ->
            p.tags.forEach { tag ->
                tagStats.getOrPut(tag) { mutableListOf() }.add(p)
            }
        }

        val topicMastery = tagStats.entries
            .map { (tag, list) ->
                val solvedCount = list.count { it.statusEnum == ProblemStatus.SOLVED }
                val avgConf = if (list.isEmpty()) 0f else list.map { it.confidence.toInt() }.average().toFloat()
                TopicMastery(tag = tag, solved = solvedCount, total = list.size, avgConfidence = avgConf)
            }
            .sortedWith(compareByDescending<TopicMastery> { it.solved }.thenByDescending { it.total })

        val topTag = topicMastery.firstOrNull()?.tag ?: "Arrays"
        val weakestTag = topicMastery
            .filter { it.total > 0 }
            .minWithOrNull(compareBy<TopicMastery> { it.solved.toFloat() / it.total }.thenBy { it.avgConfidence })
            ?.tag
            ?: DsaCatalog.ALL_TAGS.firstOrNull { t -> topicMastery.none { it.tag == t } }

        val xp = easy * Difficulty.EASY.xpReward +
            medium * Difficulty.MEDIUM.xpReward +
            hard * Difficulty.HARD.xpReward +
            streak * 5

        return DashboardStats(
            totalTracked = problems.size,
            totalSolved = solvedProblems.size,
            easySolved = easy,
            mediumSolved = medium,
            hardSolved = hard,
            reviewCount = problems.count { it.statusEnum == ProblemStatus.REVIEW },
            inProgressCount = problems.count { it.statusEnum == ProblemStatus.IN_PROGRESS },
            solvedToday = solvedToday,
            streakDays = streak,
            xpScore = xp,
            topTag = topTag,
            weakestTag = weakestTag,
            heatmapCounts = heatmap,
            topicMastery = topicMastery,
            reviewQueue = reviewQueue
        )
    }
}
