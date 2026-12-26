package com.example.ui

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.unwrapFirestoreError
import com.example.data.AdvisorMessage
import com.example.data.ApplicationStatus
import com.example.data.CvProfile
import com.example.data.DocumentRecord
import com.example.data.EssayTone
import com.example.data.GameProgress
import com.example.data.GeminiAiRepository
import com.example.data.GlobalPathRepository
import com.example.data.HiddenSecret
import com.example.data.LocalVaultStorage
import com.example.data.MatchAssessment
import com.example.data.MotivationDraft
import com.example.data.OfficialOpportunityCatalog
import com.example.data.Opportunity
import com.example.data.QuestChallenge
import com.example.data.StudentProfile
import com.example.data.TrackedApplication
import com.example.data.UiState
import com.example.data.VaultDocType
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val VM_TAG = "GlobalPathVM"
private const val STOP_TIMEOUT_MS = 5000L

sealed interface AiTaskState {
    data object Idle : AiTaskState
    data object Loading : AiTaskState
    data class Success(val message: String) : AiTaskState
    data class Error(val message: String) : AiTaskState
}

sealed interface EssayStreamState {
    data object Idle : EssayStreamState
    data object Loading : EssayStreamState
    data class Streaming(val text: String) : EssayStreamState
    data class Complete(val text: String) : EssayStreamState
    data class Error(val message: String) : EssayStreamState
}

data class ScoreEvent(
    val deltaPoints: Int,
    val label: String,
    val isSecret: Boolean = false
)

class GlobalPathViewModel(
    private val repository: GlobalPathRepository,
    private val aiRepository: GeminiAiRepository,
    val currentUserId: String,
    val userDisplayName: String,
    val userEmail: String,
    private val verifiedBootstrappedAdmin: Boolean
) : ViewModel() {

    private val _hasAdminMarker = MutableStateFlow(verifiedBootstrappedAdmin)
    val isAdmin: StateFlow<Boolean> = _hasAdminMarker.asStateFlow()

    val opportunitiesState: StateFlow<UiState<List<Opportunity>>> =
        repository.observeOpportunities()
            .map<List<Opportunity>, UiState<List<Opportunity>>> { UiState.Success(it) }
            .catch { error ->
                val root = unwrapFirestoreError(error)
                Log.w(VM_TAG, "Error observing opportunities", root)
                emit(UiState.Success(OfficialOpportunityCatalog.items))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Success(OfficialOpportunityCatalog.items)
            )

    val profileState: StateFlow<StudentProfile> =
        repository.observeProfile(currentUserId)
            .map { it ?: StudentProfile(userId = currentUserId) }
            .catch { error ->
                val root = unwrapFirestoreError(error)
                Log.w(VM_TAG, "Error observing profile", root)
                emit(StudentProfile(userId = currentUserId))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = StudentProfile(userId = currentUserId)
            )

    val applicationsState: StateFlow<List<TrackedApplication>> =
        repository.observeApplications(currentUserId)
            .catch { error ->
                val root = unwrapFirestoreError(error)
                Log.w(VM_TAG, "Error observing applications", root)
                emit(emptyList())
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = emptyList()
            )

    val matchesState: StateFlow<List<MatchAssessment>> =
        repository.observeMatches(currentUserId)
            .catch { error ->
                val root = unwrapFirestoreError(error)
                Log.w(VM_TAG, "Error observing matches", root)
                emit(emptyList())
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = emptyList()
            )

    val draftsState: StateFlow<List<MotivationDraft>> =
        repository.observeDrafts(currentUserId)
            .catch { error ->
                val root = unwrapFirestoreError(error)
                Log.w(VM_TAG, "Error observing drafts", root)
                emit(emptyList())
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = emptyList()
            )

    val cvState: StateFlow<CvProfile> =
        repository.observeCvProfile(currentUserId)
            .map { it ?: CvProfile(userId = currentUserId) }
            .catch { error ->
                val root = unwrapFirestoreError(error)
                Log.w(VM_TAG, "Error observing CV", root)
                emit(CvProfile(userId = currentUserId))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = CvProfile(userId = currentUserId)
            )

    val documentsState: StateFlow<List<DocumentRecord>> =
        repository.observeDocuments(currentUserId)
            .catch { error ->
                val root = unwrapFirestoreError(error)
                Log.w(VM_TAG, "Error observing documents", root)
                emit(emptyList())
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = emptyList()
            )

    val gameProgressState: StateFlow<GameProgress> =
        repository.observeGameProgress(currentUserId)
            .catch { error ->
                val root = unwrapFirestoreError(error)
                Log.w(VM_TAG, "Error observing game progress", root)
                emit(GameProgress(userId = currentUserId, score = 0L))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = GameProgress(userId = currentUserId, score = 0L)
            )

    private val _aiMatchState = MutableStateFlow<AiTaskState>(AiTaskState.Idle)
    val aiMatchState: StateFlow<AiTaskState> = _aiMatchState.asStateFlow()

    private val _essayStreamState = MutableStateFlow<EssayStreamState>(EssayStreamState.Idle)
    val essayStreamState: StateFlow<EssayStreamState> = _essayStreamState.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _scoreEvent = MutableStateFlow<ScoreEvent?>(null)
    val scoreEvent: StateFlow<ScoreEvent?> = _scoreEvent.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _advisorMessages = MutableStateFlow(
        listOf(
            AdvisorMessage(
                id = "welcome",
                isUser = false,
                text = "Hi ${userDisplayName.substringBefore(" ").ifBlank { "there" }}! I'm your GlobalPath Advisor. I remember our conversation and know your profile, tracked applications, and verified opportunities. Ask me to check eligibility, plan deadlines, or troubleshoot an application step."
            )
        )
    )
    val advisorMessages: StateFlow<List<AdvisorMessage>> = _advisorMessages.asStateFlow()

    private val _advisorBusy = MutableStateFlow(false)
    val advisorBusy: StateFlow<Boolean> = _advisorBusy.asStateFlow()

    private val _advisorError = MutableStateFlow<String?>(null)
    val advisorError: StateFlow<String?> = _advisorError.asStateFlow()

    private var essayJob: Job? = null
    private var advisorJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureUserAccount()
            val marker = repository.checkAdminMarker(currentUserId)
            if (marker || verifiedBootstrappedAdmin) {
                _hasAdminMarker.value = true
            }
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun clearScoreEvent() {
        _scoreEvent.value = null
    }

    fun clearAiMatchState() {
        _aiMatchState.value = AiTaskState.Idle
    }

    // --- Profile ---
    fun saveProfile(profile: StudentProfile, onSaved: () -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.saveProfile(currentUserId, profile)
            _isBusy.value = false
            result.onSuccess {
                _statusMessage.value = "Academic & financial profile saved."
                onSaved()
            }.onFailure { e ->
                _statusMessage.value = e.localizedMessage ?: "Failed to save profile."
            }
        }
    }

    // --- Application Tracker ---
    fun trackOpportunity(
        opp: Opportunity,
        status: ApplicationStatus = ApplicationStatus.RESEARCHING,
        notes: String = ""
    ) {
        viewModelScope.launch {
            val result = repository.trackOpportunity(currentUserId, opp, status, notes)
            result.onSuccess {
                _statusMessage.value = "Saved \"${opp.title}\" to your Application Tracker."
            }.onFailure { e ->
                _statusMessage.value = e.localizedMessage ?: "Could not track opportunity."
            }
        }
    }

    fun updateApplication(appId: String, status: ApplicationStatus, notes: String) {
        viewModelScope.launch {
            val result = repository.updateApplication(currentUserId, appId, status, notes)
            result.onSuccess {
                _statusMessage.value = "Updated status to ${status.label}."
            }.onFailure { e ->
                _statusMessage.value = e.localizedMessage ?: "Failed to update application."
            }
        }
    }

    fun deleteApplication(appId: String) {
        viewModelScope.launch {
            repository.deleteApplication(currentUserId, appId)
                .onSuccess { _statusMessage.value = "Removed from tracker." }
                .onFailure { e -> _statusMessage.value = e.localizedMessage ?: "Failed to remove." }
        }
    }

    // --- AI Eligibility Matching ---
    fun runAiMatching(targetOpportunity: Opportunity? = null, onComplete: () -> Unit = {}) {
        val profile = profileState.value
        if (profile.nationality.isBlank() || profile.intendedCourse.isBlank()) {
            _aiMatchState.value = AiTaskState.Error(
                "Please complete at least your nationality and intended course in Profile before running AI matching."
            )
            return
        }

        val currentOpps = when (val state = opportunitiesState.value) {
            is UiState.Success -> state.data
            else -> OfficialOpportunityCatalog.items
        }
        val evalList = if (targetOpportunity != null) listOf(targetOpportunity) else currentOpps
        if (evalList.isEmpty()) {
            _aiMatchState.value = AiTaskState.Error("No opportunities available to evaluate.")
            return
        }

        viewModelScope.launch {
            _aiMatchState.value = AiTaskState.Loading
            try {
                val results = aiRepository.evaluateOpportunities(currentUserId, profile, evalList)
                val saveRes = repository.saveMatches(currentUserId, results)
                if (saveRes.isFailure) {
                    val err = saveRes.exceptionOrNull()
                    _aiMatchState.value = AiTaskState.Error(err?.localizedMessage ?: "Failed to save AI matches.")
                    return@launch
                }
                _aiMatchState.value = AiTaskState.Success(
                    "Evaluated ${results.size} ${if (results.size == 1) "opportunity" else "opportunities"} against your profile."
                )
                onComplete()
            } catch (e: TimeoutCancellationException) {
                Log.e(VM_TAG, "AI matching timed out", e)
                _aiMatchState.value = AiTaskState.Error("AI matching timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(VM_TAG, "AI matching failed", e)
                _aiMatchState.value = AiTaskState.Error(e.localizedMessage ?: "AI matching failed.")
            }
        }
    }

    // --- AI Motivation Letter Studio ---
    fun generateMotivationLetter(
        opportunity: Opportunity?,
        targetProgram: String,
        tone: EssayTone,
        targetWords: Int,
        notes: String,
        existingDraft: String
    ) {
        if (targetProgram.isBlank()) {
            _essayStreamState.value = EssayStreamState.Error("Enter a target program or scholarship name first.")
            return
        }
        essayJob?.cancel()
        essayJob = viewModelScope.launch {
            _essayStreamState.value = EssayStreamState.Loading
            val accumulated = StringBuilder()
            try {
                aiRepository.streamMotivationLetter(
                    studentName = userDisplayName.ifBlank { "Applicant" },
                    profile = profileState.value,
                    cvProfile = cvState.value,
                    opportunity = opportunity,
                    targetProgram = targetProgram,
                    tone = tone,
                    targetWords = targetWords,
                    notes = notes,
                    existingDraft = existingDraft
                ).collect { delta ->
                    accumulated.append(delta)
                    _essayStreamState.value = EssayStreamState.Streaming(accumulated.toString())
                }
                val finalText = accumulated.toString().trim()
                if (finalText.isNotEmpty()) {
                    _essayStreamState.value = EssayStreamState.Complete(finalText)
                } else {
                    _essayStreamState.value = EssayStreamState.Error("AI returned an empty essay draft.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(VM_TAG, "Essay stream timed out", e)
                _essayStreamState.value = EssayStreamState.Error("Generation timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(VM_TAG, "Essay generation failed", e)
                _essayStreamState.value = EssayStreamState.Error(e.localizedMessage ?: "Failed to draft letter.")
            }
        }
    }

    fun saveDraft(
        draftId: String = "",
        opportunityId: String = "",
        title: String,
        targetProgram: String,
        tone: EssayTone,
        notes: String,
        content: String
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.saveDraft(
                currentUserId,
                MotivationDraft(
                    id = draftId,
                    userId = currentUserId,
                    opportunityId = opportunityId,
                    title = title,
                    targetProgram = targetProgram,
                    tone = tone.name,
                    promptNotes = notes,
                    content = content
                )
            )
            _isBusy.value = false
            res.onSuccess { _statusMessage.value = "Draft saved to your cloud workspace." }
                .onFailure { e -> _statusMessage.value = e.localizedMessage ?: "Failed to save draft." }
        }
    }

    fun deleteDraft(draftId: String) {
        viewModelScope.launch {
            repository.deleteDraft(currentUserId, draftId)
                .onSuccess { _statusMessage.value = "Draft deleted." }
                .onFailure { e -> _statusMessage.value = e.localizedMessage ?: "Failed to delete draft." }
        }
    }

    // --- CV & Document Vault ---
    fun saveCvProfile(cv: CvProfile) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.saveCvProfile(currentUserId, cv)
            _isBusy.value = false
            res.onSuccess { _statusMessage.value = "Academic CV saved." }
                .onFailure { e -> _statusMessage.value = e.localizedMessage ?: "Failed to save CV." }
        }
    }

    fun importVaultDocument(
        context: Context,
        uri: Uri,
        title: String,
        docType: VaultDocType
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val fileResult = LocalVaultStorage.importDocument(context, currentUserId, uri)
            fileResult.onSuccess { imported ->
                val metaResult = repository.addDocumentMetadata(
                    currentUserId,
                    DocumentRecord(
                        userId = currentUserId,
                        title = title.ifBlank { imported.originalName },
                        docType = docType.name,
                        originalName = imported.originalName,
                        storedFileName = imported.storedFileName,
                        mimeType = imported.mimeType,
                        sizeBytes = imported.sizeBytes
                    )
                )
                metaResult.onSuccess {
                    _statusMessage.value = "Document added to your private vault."
                }.onFailure { e ->
                    LocalVaultStorage.deleteFile(context, currentUserId, imported.storedFileName)
                    _statusMessage.value = e.localizedMessage ?: "Failed to sync document metadata."
                }
            }.onFailure { e ->
                _statusMessage.value = e.localizedMessage ?: "Could not import document."
            }
            _isBusy.value = false
        }
    }

    fun deleteVaultDocument(context: Context, record: DocumentRecord) {
        viewModelScope.launch {
            LocalVaultStorage.deleteFile(context, currentUserId, record.storedFileName)
            repository.deleteDocumentMetadata(currentUserId, record.id)
                .onSuccess { _statusMessage.value = "Document removed." }
                .onFailure { e -> _statusMessage.value = e.localizedMessage ?: "Failed to delete metadata." }
        }
    }

    // --- Admin Console ---
    fun upsertOpportunity(opp: Opportunity, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.upsertOpportunity(opp)
            _isBusy.value = false
            res.onSuccess {
                _statusMessage.value = "Opportunity saved to verified directory."
                onSuccess()
            }.onFailure { e ->
                _statusMessage.value = e.localizedMessage ?: "Admin write failed."
            }
        }
    }

    fun deleteOpportunity(oppId: String) {
        viewModelScope.launch {
            repository.deleteOpportunity(oppId)
                .onSuccess { _statusMessage.value = "Opportunity deleted." }
                .onFailure { e -> _statusMessage.value = e.localizedMessage ?: "Failed to delete." }
        }
    }

    fun seedCatalogToFirestore() {
        viewModelScope.launch {
            _isBusy.value = true
            repository.seedCatalogToFirestore()
                .onSuccess { count -> _statusMessage.value = "Synced $count verified opportunities to Firestore." }
                .onFailure { e -> _statusMessage.value = e.localizedMessage ?: "Catalog sync failed." }
            _isBusy.value = false
        }
    }

    // --- Scholar Quest Score Tracking System ---
    fun submitQuestChoice(challenge: QuestChallenge, selectedIndex: Int) {
        val current = gameProgressState.value
        if (challenge.id in current.answeredChoiceIds) {
            _statusMessage.value = "Already answered this challenge."
            return
        }
        val isCorrect = selectedIndex == challenge.correctIndex
        val updatedScore = if (isCorrect) current.score + challenge.points else current.score
        val updatedStreak = if (isCorrect) current.streak + 1L else 0L
        val updatedProgress = current.copy(
            userId = currentUserId,
            score = updatedScore,
            streak = updatedStreak,
            answeredChoiceIds = current.answeredChoiceIds + challenge.id,
            correctChoiceIds = if (isCorrect) current.correctChoiceIds + challenge.id else current.correctChoiceIds
        )
        viewModelScope.launch {
            repository.saveGameProgress(currentUserId, updatedProgress)
                .onSuccess {
                    if (isCorrect) {
                        _scoreEvent.value = ScoreEvent(
                            deltaPoints = challenge.points,
                            label = "Correct choice: ${challenge.title}",
                            isSecret = false
                        )
                    } else {
                        _statusMessage.value = "Not quite — streak reset. Read the explanation to learn more!"
                    }
                }
                .onFailure { e ->
                    _statusMessage.value = e.localizedMessage ?: "Could not save score."
                }
        }
    }

    fun discoverSecret(secret: HiddenSecret) {
        val current = gameProgressState.value
        if (secret.id in current.discoveredSecretIds) {
            _statusMessage.value = "You already unlocked \"${secret.title}\"."
            return
        }
        val updatedProgress = current.copy(
            userId = currentUserId,
            score = current.score + secret.rewardPoints,
            discoveredSecretIds = current.discoveredSecretIds + secret.id
        )
        viewModelScope.launch {
            repository.saveGameProgress(currentUserId, updatedProgress)
                .onSuccess {
                    _scoreEvent.value = ScoreEvent(
                        deltaPoints = secret.rewardPoints,
                        label = "Secret found: ${secret.title}",
                        isSecret = true
                    )
                }
                .onFailure { e ->
                    _statusMessage.value = e.localizedMessage ?: "Could not save secret reward."
                }
        }
    }

    fun resetQuestScore() {
        viewModelScope.launch {
            repository.resetGameProgress(currentUserId)
                .onSuccess { _statusMessage.value = "Score reset to 0 points." }
                .onFailure { e -> _statusMessage.value = e.localizedMessage ?: "Could not reset score." }
        }
    }

    // --- Context-Aware Gemini Advisor Chat ---
    fun sendAdvisorMessage(rawText: String) {
        val text = rawText.trim()
        if (text.isBlank() || _advisorBusy.value) return
        val priorHistory = _advisorMessages.value
        val userMsg = AdvisorMessage(id = "u_${System.currentTimeMillis()}", isUser = true, text = text)
        val botId = "m_${System.currentTimeMillis() + 1}"
        _advisorError.value = null
        _advisorMessages.value = priorHistory + userMsg + AdvisorMessage(id = botId, isUser = false, text = "")
        _advisorBusy.value = true

        val opps = when (val state = opportunitiesState.value) {
            is UiState.Success -> state.data
            else -> OfficialOpportunityCatalog.items
        }

        advisorJob?.cancel()
        advisorJob = viewModelScope.launch {
            val buffer = StringBuilder()
            try {
                aiRepository.streamAdvisorChat(
                    studentName = userDisplayName,
                    profile = profileState.value,
                    trackedApps = applicationsState.value,
                    opportunities = opps,
                    history = priorHistory,
                    userMessage = text
                ).collect { delta ->
                    buffer.append(delta)
                    _advisorMessages.value = _advisorMessages.value.map { msg ->
                        if (msg.id == botId) msg.copy(text = buffer.toString()) else msg
                    }
                }
                if (buffer.isBlank()) {
                    _advisorMessages.value = _advisorMessages.value.filterNot { it.id == botId }
                    _advisorError.value = "Advisor returned an empty reply. Please try again."
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(VM_TAG, "Advisor chat timed out", e)
                _advisorMessages.value = _advisorMessages.value.filterNot { it.id == botId && it.text.isBlank() }
                _advisorError.value = "Response timed out. Please try again."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(VM_TAG, "Advisor chat failed", e)
                _advisorMessages.value = _advisorMessages.value.filterNot { it.id == botId && it.text.isBlank() }
                _advisorError.value = e.localizedMessage ?: "Failed to reach GlobalPath Advisor."
            } finally {
                _advisorBusy.value = false
            }
        }
    }

    fun clearAdvisorChat() {
        advisorJob?.cancel()
        _advisorBusy.value = false
        _advisorError.value = null
        _advisorMessages.value = listOf(
            AdvisorMessage(
                id = "welcome",
                isUser = false,
                text = "Conversation cleared! Ask me anything about your scholarship eligibility, deadlines, documents, or application troubleshooting."
            )
        )
    }
}
