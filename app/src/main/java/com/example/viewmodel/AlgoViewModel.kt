package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiCoachRepository
import com.example.data.AlgoRepository
import com.example.data.ChatTurn
import com.example.data.CoachMode
import com.example.data.CoachUiState
import com.example.data.DashboardStats
import com.example.data.Difficulty
import com.example.data.DsaCatalog
import com.example.data.LeaderboardSort
import com.example.data.Platform
import com.example.data.Problem
import com.example.data.ProblemStatus
import com.example.data.PublicProfile
import com.example.data.SavedExplanation
import com.example.data.Sprint
import com.example.data.StatsCalculator
import com.example.data.UiState
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProblemFilterState(
    val query: String = "",
    val selectedDifficulties: Set<Difficulty> = emptySet(),
    val selectedStatus: ProblemStatus? = null,
    val selectedTags: Set<String> = emptySet(),
    val matchAllTags: Boolean = false,
    val onlyBookmarked: Boolean = false
) {
    val activeFilterCount: Int
        get() = selectedDifficulties.size +
            selectedTags.size +
            (if (selectedStatus != null) 1 else 0) +
            (if (onlyBookmarked) 1 else 0) +
            (if (query.isNotBlank()) 1 else 0)
}

class AlgoViewModel(
    private val repository: AlgoRepository,
    private val aiRepository: AiCoachRepository,
    val currentUserId: String
) : ViewModel() {

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val events: SharedFlow<String> = _events.asSharedFlow()

    // Two-tier Flow error handling unwrapping FirebaseFirestoreException before stateIn
    val problemsState: StateFlow<UiState<List<Problem>>> = repository.observeProblems(currentUserId)
        .map<List<Problem>, UiState<List<Problem>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = unwrapFirestoreError(error)
            if (firestoreError == null && error is CancellationException) throw error
            Log.w(TAG, "Error observing problems", firestoreError ?: error)
            emit(UiState.Error((firestoreError ?: error).message ?: "Failed to load problems."))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val explanationsState: StateFlow<UiState<List<SavedExplanation>>> =
        repository.observeExplanations(currentUserId)
            .map<List<SavedExplanation>, UiState<List<SavedExplanation>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = unwrapFirestoreError(error)
                if (firestoreError == null && error is CancellationException) throw error
                Log.w(TAG, "Error observing explanations", firestoreError ?: error)
                emit(UiState.Error((firestoreError ?: error).message ?: "Failed to load saved explanations."))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val leaderboardState: StateFlow<UiState<List<PublicProfile>>> =
        repository.observeLeaderboard(currentUserId)
            .map<List<PublicProfile>, UiState<List<PublicProfile>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = unwrapFirestoreError(error)
                if (firestoreError == null && error is CancellationException) throw error
                Log.w(TAG, "Error observing leaderboard", firestoreError ?: error)
                emit(UiState.Error((firestoreError ?: error).message ?: "Failed to load leaderboard."))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val myProfileState: StateFlow<PublicProfile?> =
        repository.observeMyPublicProfile(currentUserId)
            .catch { error ->
                val firestoreError = unwrapFirestoreError(error)
                if (firestoreError == null && error is CancellationException) throw error
                Log.w(TAG, "Error observing public profile", firestoreError ?: error)
                emit(null)
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val sprintsState: StateFlow<UiState<List<Sprint>>> =
        repository.observeMySprints(currentUserId)
            .map<List<Sprint>, UiState<List<Sprint>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = unwrapFirestoreError(error)
                if (firestoreError == null && error is CancellationException) throw error
                Log.w(TAG, "Error observing sprints", firestoreError ?: error)
                emit(UiState.Error((firestoreError ?: error).message ?: "Failed to load sprints."))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val statsState: StateFlow<DashboardStats> = problemsState
        .map { state ->
            if (state is UiState.Success) StatsCalculator.compute(state.data) else DashboardStats()
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DashboardStats())

    private val _filterState = MutableStateFlow(ProblemFilterState())
    val filterState: StateFlow<ProblemFilterState> = _filterState.asStateFlow()

    val filteredProblems: StateFlow<List<Problem>> = combine(problemsState, _filterState) { state, filter ->
        val items = (state as? UiState.Success)?.data ?: return@combine emptyList()
        val q = filter.query.trim().lowercase()
        items.filter { p ->
            val matchesQuery = q.isEmpty() ||
                p.title.lowercase().contains(q) ||
                (p.problemNumber?.toString()?.contains(q) == true) ||
                p.tags.any { it.lowercase().contains(q) } ||
                (p.notes?.lowercase()?.contains(q) == true)
            val matchesDiff = filter.selectedDifficulties.isEmpty() || p.difficultyEnum in filter.selectedDifficulties
            val matchesStatus = filter.selectedStatus == null || p.statusEnum == filter.selectedStatus
            val matchesBookmark = !filter.onlyBookmarked || p.bookmarked
            val matchesTags = if (filter.selectedTags.isEmpty()) true
            else if (filter.matchAllTags) filter.selectedTags.all { it in p.tags }
            else filter.selectedTags.any { it in p.tags }

            matchesQuery && matchesDiff && matchesStatus && matchesBookmark && matchesTags
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val tagCounts: StateFlow<Map<String, Int>> = problemsState
        .map { state ->
            val items = (state as? UiState.Success)?.data ?: return@map emptyMap()
            val map = mutableMapOf<String, Int>()
            items.forEach { p -> p.tags.forEach { t -> map[t] = (map[t] ?: 0) + 1 } }
            map
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyMap())

    private val _leaderboardSort = MutableStateFlow(LeaderboardSort.XP)
    val leaderboardSort: StateFlow<LeaderboardSort> = _leaderboardSort.asStateFlow()

    val sortedLeaderboard: StateFlow<List<PublicProfile>> = combine(
        leaderboardState,
        myProfileState,
        _leaderboardSort
    ) { state, myProfile, sort ->
        val list = ((state as? UiState.Success)?.data ?: emptyList()).toMutableList()
        if (myProfile != null && list.none { it.userId == myProfile.userId }) {
            list.add(myProfile)
        }
        when (sort) {
            LeaderboardSort.XP -> list.sortedByDescending { it.xpScore }
            LeaderboardSort.SOLVED -> list.sortedByDescending { it.solvedCount }
            LeaderboardSort.STREAK -> list.sortedByDescending { it.streakDays }
            LeaderboardSort.HARD -> list.sortedByDescending { it.hardCount }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    // AI Coach State
    private val _coachMode = MutableStateFlow(CoachMode.EXPLAIN)
    val coachMode: StateFlow<CoachMode> = _coachMode.asStateFlow()

    private val _coachUiState = MutableStateFlow<CoachUiState>(CoachUiState.Idle)
    val coachUiState: StateFlow<CoachUiState> = _coachUiState.asStateFlow()

    private val _chatHistory = MutableStateFlow<List<ChatTurn>>(emptyList())
    val chatHistory: StateFlow<List<ChatTurn>> = _chatHistory.asStateFlow()

    private val _coachTopicInput = MutableStateFlow("")
    val coachTopicInput: StateFlow<String> = _coachTopicInput.asStateFlow()

    private val _coachContextInput = MutableStateFlow("")
    val coachContextInput: StateFlow<String> = _coachContextInput.asStateFlow()

    private val _coachLinkedProblem = MutableStateFlow<Problem?>(null)
    val coachLinkedProblem: StateFlow<Problem?> = _coachLinkedProblem.asStateFlow()

    private val _pendingNavCoach = MutableStateFlow(false)
    val pendingNavCoach: StateFlow<Boolean> = _pendingNavCoach.asStateFlow()

    private var hasSyncedInitialProfile = false

    init {
        // Auto-sync user's public leaderboard profile whenever stats change after initial load
        viewModelScope.launch {
            combine(problemsState, myProfileState) { probState, profile ->
                if (probState is UiState.Success) Pair(StatsCalculator.compute(probState.data), profile) else null
            }.collect { pair ->
                if (pair != null && !hasSyncedInitialProfile) {
                    hasSyncedInitialProfile = true
                    val (stats, profile) = pair
                    repository.upsertPublicProfile(stats = stats, existingProfile = profile)
                }
            }
        }
    }

    private fun unwrapFirestoreError(error: Throwable): FirebaseFirestoreException? =
        generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()

    // --- FILTER ACTIONS ---
    fun setSearchQuery(query: String) { _filterState.update { it.copy(query = query) } }
    fun toggleDifficultyFilter(diff: Difficulty) {
        _filterState.update {
            val next = if (diff in it.selectedDifficulties) it.selectedDifficulties - diff else it.selectedDifficulties + diff
            it.copy(selectedDifficulties = next)
        }
    }
    fun setStatusFilter(status: ProblemStatus?) {
        _filterState.update { it.copy(selectedStatus = if (it.selectedStatus == status) null else status) }
    }
    fun toggleTagFilter(tag: String) {
        _filterState.update {
            val next = if (tag in it.selectedTags) it.selectedTags - tag else it.selectedTags + tag
            it.copy(selectedTags = next)
        }
    }
    fun toggleMatchAllTags() { _filterState.update { it.copy(matchAllTags = !it.matchAllTags) } }
    fun toggleBookmarkedFilter() { _filterState.update { it.copy(onlyBookmarked = !it.onlyBookmarked) } }
    fun clearFilters() { _filterState.value = ProblemFilterState() }
    fun applyQuickTagFilter(tag: String) {
        _filterState.value = ProblemFilterState(selectedTags = setOf(tag))
    }

    fun setLeaderboardSort(sort: LeaderboardSort) { _leaderboardSort.value = sort }

    // --- PROBLEM CRUD ---
    fun saveProblem(
        existingId: String?,
        title: String,
        problemNumber: Int?,
        platform: Platform,
        difficulty: Difficulty,
        status: ProblemStatus,
        tags: List<String>,
        url: String?,
        timeComplexity: String?,
        spaceComplexity: String?,
        notes: String?,
        solutionSnippet: String?,
        attempts: Int,
        confidence: Int,
        bookmarked: Boolean,
        preserveSolvedAt: com.google.firebase.Timestamp? = null,
        onSaved: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val res = repository.saveProblem(
                existingId = existingId,
                title = title,
                problemNumber = problemNumber,
                platform = platform,
                difficulty = difficulty,
                status = status,
                tags = tags,
                url = url,
                timeComplexity = timeComplexity,
                spaceComplexity = spaceComplexity,
                notes = notes,
                solutionSnippet = solutionSnippet,
                attempts = attempts,
                confidence = confidence,
                bookmarked = bookmarked,
                preserveSolvedAt = preserveSolvedAt
            )
            res.onSuccess {
                _events.tryEmit(if (existingId == null) "Problem logged!" else "Problem updated.")
                syncLeaderboardNow()
                onSaved()
            }.onFailure { err ->
                _events.tryEmit(err.message ?: "Failed to save problem.")
            }
        }
    }

    fun quickAddEssential(template: DsaCatalog.EssentialTemplate) {
        saveProblem(
            existingId = null,
            title = template.title,
            problemNumber = template.problemNumber,
            platform = Platform.LEETCODE,
            difficulty = template.difficulty,
            status = ProblemStatus.TODO,
            tags = template.tags,
            url = template.url,
            timeComplexity = template.timeComplexity,
            spaceComplexity = template.spaceComplexity,
            notes = null,
            solutionSnippet = null,
            attempts = 0,
            confidence = 3,
            bookmarked = false
        )
    }

    fun cycleProblemStatus(problem: Problem) {
        val next = when (problem.statusEnum) {
            ProblemStatus.TODO -> ProblemStatus.SOLVED
            ProblemStatus.IN_PROGRESS -> ProblemStatus.SOLVED
            ProblemStatus.REVIEW -> ProblemStatus.SOLVED
            ProblemStatus.SOLVED -> ProblemStatus.REVIEW
        }
        viewModelScope.launch {
            repository.updateProblemFields(problemId = problem.id, status = next)
                .onSuccess {
                    _events.tryEmit("Marked as ${next.label}")
                    syncLeaderboardNow()
                }
                .onFailure { _events.tryEmit(it.message ?: "Could not update status.") }
        }
    }

    fun updateProblemStatus(problemId: String, status: ProblemStatus) {
        viewModelScope.launch {
            repository.updateProblemFields(problemId = problemId, status = status)
                .onSuccess {
                    _events.tryEmit("Status set to ${status.label}")
                    syncLeaderboardNow()
                }
                .onFailure { _events.tryEmit(it.message ?: "Update failed.") }
        }
    }

    fun updateProblemConfidence(problemId: String, confidence: Int) {
        viewModelScope.launch {
            repository.updateProblemFields(problemId = problemId, confidence = confidence)
                .onFailure { _events.tryEmit(it.message ?: "Update failed.") }
        }
    }

    fun updateProblemAttempts(problemId: String, attempts: Int) {
        viewModelScope.launch {
            repository.updateProblemFields(problemId = problemId, attempts = attempts)
                .onFailure { _events.tryEmit(it.message ?: "Update failed.") }
        }
    }

    fun toggleBookmark(problem: Problem) {
        viewModelScope.launch {
            repository.updateProblemFields(problemId = problem.id, bookmarked = !problem.bookmarked)
                .onFailure { _events.tryEmit(it.message ?: "Update failed.") }
        }
    }

    fun deleteProblem(problemId: String, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteProblem(problemId)
                .onSuccess {
                    _events.tryEmit("Problem removed.")
                    syncLeaderboardNow()
                    onDeleted()
                }
                .onFailure { _events.tryEmit(it.message ?: "Failed to delete problem.") }
        }
    }

    // --- LEADERBOARD & SPRINTS ---
    fun syncLeaderboardNow() {
        viewModelScope.launch {
            val stats = when (val st = problemsState.value) {
                is UiState.Success -> StatsCalculator.compute(st.data)
                else -> statsState.value
            }
            repository.upsertPublicProfile(stats = stats, existingProfile = myProfileState.value)
        }
    }

    fun updatePublicProfileSettings(
        displayName: String,
        handle: String,
        dailyGoal: Int,
        targetTrack: String,
        isPublic: Boolean,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val res = repository.upsertPublicProfile(
                stats = statsState.value,
                displayNameOverride = displayName,
                handleOverride = handle,
                dailyGoalOverride = dailyGoal,
                targetTrackOverride = targetTrack,
                visibilityOverride = if (isPublic) "public" else "private",
                existingProfile = myProfileState.value
            )
            res.onSuccess {
                _events.tryEmit("Profile updated.")
                onDone()
            }.onFailure { _events.tryEmit(it.message ?: "Failed to update profile.") }
        }
    }

    fun createSprint(title: String, tagFocus: String, targetCount: Int, onCreated: (String) -> Unit = {}) {
        viewModelScope.launch {
            repository.createSprint(title, tagFocus, targetCount)
                .onSuccess { code ->
                    _events.tryEmit("Sprint created! Share code: $code")
                    onCreated(code)
                }
                .onFailure { _events.tryEmit(it.message ?: "Failed to create sprint.") }
        }
    }

    fun joinSprint(code: String, onJoined: () -> Unit = {}) {
        viewModelScope.launch {
            repository.joinSprintByCode(code)
                .onSuccess { joinedCode ->
                    _events.tryEmit("Joined sprint $joinedCode!")
                    onJoined()
                }
                .onFailure { _events.tryEmit(it.message ?: "Could not join sprint.") }
        }
    }

    fun deleteSprint(sprintId: String) {
        viewModelScope.launch {
            repository.deleteSprint(sprintId)
                .onSuccess { _events.tryEmit("Sprint deleted.") }
                .onFailure { _events.tryEmit(it.message ?: "Failed to delete sprint.") }
        }
    }

    // --- AI COACH ---
    fun setCoachMode(mode: CoachMode) { _coachMode.value = mode }
    fun setCoachTopic(topic: String) { _coachTopicInput.value = topic }
    fun setCoachContext(ctx: String) { _coachContextInput.value = ctx }
    fun consumePendingCoachNav() { _pendingNavCoach.value = false }
    fun clearChat() {
        _chatHistory.value = emptyList()
        _coachUiState.value = CoachUiState.Idle
    }

    fun launchCoachForProblem(problem: Problem, mode: CoachMode) {
        _coachLinkedProblem.value = problem
        _coachMode.value = mode
        val title = if (problem.problemNumber != null) {
            "LeetCode #${problem.problemNumber}: ${problem.title}"
        } else problem.title
        _coachTopicInput.value = title
        val contextParts = buildList {
            add("Difficulty: ${problem.difficultyEnum.label}")
            if (problem.tags.isNotEmpty()) add("Tags: ${problem.tags.joinToString(", ")}")
            if (!problem.notes.isNullOrBlank()) add("My notes: ${problem.notes}")
            if (!problem.solutionSnippet.isNullOrBlank() && mode == CoachMode.REVIEW) {
                add("My code:\n${problem.solutionSnippet}")
            }
        }
        _coachContextInput.value = contextParts.joinToString("\n")
        _pendingNavCoach.value = true
        askCoach(overrideMode = mode, overrideTopic = title, overrideContext = _coachContextInput.value)
    }

    fun launchCoachForTopic(topic: String, mode: CoachMode = CoachMode.EXPLAIN) {
        _coachLinkedProblem.value = null
        _coachMode.value = mode
        _coachTopicInput.value = topic
        _coachContextInput.value = ""
        _pendingNavCoach.value = true
        askCoach(overrideMode = mode, overrideTopic = topic, overrideContext = "")
    }

    fun askCoach(
        overrideMode: CoachMode? = null,
        overrideTopic: String? = null,
        overrideContext: String? = null
    ) {
        val mode = overrideMode ?: _coachMode.value
        val topic = (overrideTopic ?: _coachTopicInput.value).trim()
        val extra = (overrideContext ?: _coachContextInput.value).trim()
        if (topic.isEmpty()) {
            _events.tryEmit("Enter a problem name or DSA concept first.")
            return
        }

        if (mode == CoachMode.CHAT) {
            sendChatMessage(topic)
            return
        }

        val prompt = aiRepository.buildPrompt(mode, topic, extra)
        _coachUiState.value = CoachUiState.Loading
        viewModelScope.launch {
            try {
                val result = aiRepository.streamResponse(prompt) { partial ->
                    _coachUiState.value = CoachUiState.Streaming(partial, mode, topic, prompt)
                }
                if (result.isNotBlank()) {
                    _coachUiState.value = CoachUiState.Success(result, mode, topic, prompt)
                } else {
                    _coachUiState.value = CoachUiState.Error("Mentor returned an empty response. Try again.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI Coach timed out", e)
                _coachUiState.value = CoachUiState.Error("Mentor timed out after waiting. Please retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI Coach failed", e)
                _coachUiState.value = CoachUiState.Error(e.localizedMessage ?: "Unable to reach AI Mentor.")
            }
        }
    }

    fun sendChatMessage(message: String) {
        val trimmed = message.trim()
        if (trimmed.isEmpty()) return
        val historyBefore = _chatHistory.value
        _chatHistory.value = historyBefore + ChatTurn(isUser = true, text = trimmed)
        _coachTopicInput.value = ""
        _coachUiState.value = CoachUiState.Loading

        viewModelScope.launch {
            try {
                val reply = aiRepository.streamChatTurn(historyBefore, trimmed) { partial ->
                    _coachUiState.value = CoachUiState.Streaming(partial, CoachMode.CHAT, trimmed, trimmed)
                }
                if (reply.isNotBlank()) {
                    _chatHistory.value = _chatHistory.value + ChatTurn(isUser = false, text = reply)
                    _coachUiState.value = CoachUiState.Success(reply, CoachMode.CHAT, "Chat Session", trimmed)
                } else {
                    _coachUiState.value = CoachUiState.Error("Empty response from AI Mentor.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Chat timed out", e)
                _coachUiState.value = CoachUiState.Error("Response timed out. Please retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Chat failed", e)
                _coachUiState.value = CoachUiState.Error(e.localizedMessage ?: "Failed to send message.")
            }
        }
    }

    fun saveCurrentExplanationToJournal() {
        val current = _coachUiState.value as? CoachUiState.Success ?: return
        val linked = _coachLinkedProblem.value
        val tags = linked?.tags?.takeIf { it.isNotEmpty() }
            ?: DsaCatalog.ALL_TAGS.filter { current.topic.contains(it, ignoreCase = true) }.ifEmpty { listOf("General") }
        viewModelScope.launch {
            repository.saveExplanation(
                topic = current.topic,
                mode = current.mode,
                prompt = current.prompt,
                content = current.text,
                tags = tags,
                problemId = linked?.id,
                problemTitle = linked?.title
            ).onSuccess {
                _events.tryEmit("Saved to your study journal!")
            }.onFailure {
                _events.tryEmit(it.message ?: "Failed to save note.")
            }
        }
    }

    fun deleteExplanation(explanationId: String) {
        viewModelScope.launch {
            repository.deleteExplanation(explanationId)
                .onSuccess { _events.tryEmit("Saved note removed.") }
                .onFailure { _events.tryEmit(it.message ?: "Failed to remove note.") }
        }
    }

    private companion object {
        const val TAG = "AlgoViewModel"
    }
}
