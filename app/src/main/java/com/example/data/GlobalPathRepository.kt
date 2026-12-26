package com.example.data

import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.example.core.unwrapFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class GlobalPathRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        check(!uid.isNullOrBlank()) { "User must be signed in with Google before accessing cloud data." }
        return uid
    }

    private fun checkOwner(userId: String) {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in account changed; refusing cross-user operation." }
    }

    private fun sanitizeId(raw: String): String {
        val cleaned = raw.lowercase().replace(Regex("[^a-z0-9_\\-]"), "-")
            .replace(Regex("-+"), "-")
            .trim('-')
            .take(96)
        return cleaned.ifBlank { "id-${UUID.randomUUID().toString().take(12)}" }
    }

    // --- User Account Sync ---
    suspend fun ensureUserAccount(): Result<Unit> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("Not signed in."))
        val path = "users/${user.uid}"
        return try {
            val docRef = db.collection("users").document(user.uid)
            val snap = docRef.get().await()
            val displayName = user.displayName?.take(120)?.ifBlank { null }
                ?: user.email?.substringBefore("@")?.take(120)
                ?: "GlobalPath Scholar"
            val email = user.email?.take(160)
            val photoUrl = user.photoUrl?.toString()?.take(600)

            if (!snap.exists()) {
                val payload = mapOf(
                    "userId" to user.uid,
                    "displayName" to displayName,
                    "email" to email,
                    "photoUrl" to photoUrl,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            } else {
                val updates = mutableMapOf<String, Any>(
                    "displayName" to displayName,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (!email.isNullOrBlank()) updates["email"] = email
                if (!photoUrl.isNullOrBlank()) updates["photoUrl"] = photoUrl
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun checkAdminMarker(userId: String): Boolean {
        return try {
            if (auth.currentUser?.uid != userId) return false
            val doc = db.collection("admins").document(userId).get().await()
            doc.exists()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            false
        }
    }

    // --- Opportunities (Shared Directory + Admin Overrides) ---
    fun observeOpportunities(): Flow<List<Opportunity>> = flow {
        requireUserId()
        emitAll(
            db.collection("opportunities")
                .snapshots()
                .map { snapshot ->
                    val remote = snapshot.toObjects(
                        Opportunity::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                    val mergedById = LinkedHashMap<String, Opportunity>()
                    OfficialOpportunityCatalog.items.forEach { mergedById[it.id] = it }
                    remote.forEach { if (it.id.isNotBlank()) mergedById[it.id] = it }
                    mergedById.values.sortedWith(
                        compareByDescending<Opportunity> { it.cycleOpen }
                            .thenBy { it.deadlineIso.ifBlank { "9999-99-99" } }
                            .thenBy { it.title }
                    )
                }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    if (auth.currentUser != null) {
                        handleFirestoreError(root, OperationType.LIST, "opportunities")
                    }
                    throw root
                }
        )
    }

    suspend fun upsertOpportunity(opp: Opportunity): Result<String> {
        val docId = if (opp.id.isNotBlank()) sanitizeId(opp.id) else sanitizeId(opp.title)
        val path = "opportunities/$docId"
        return try {
            val uid = requireUserId()
            val title = opp.title.trim().take(220)
            val provider = opp.provider.trim().take(180)
            val officialUrl = opp.officialUrl.trim().take(600)
            require(title.length >= 3) { "Title must be at least 3 characters." }
            require(provider.length >= 2) { "Provider must be at least 2 characters." }
            require(officialUrl.startsWith("http://") || officialUrl.startsWith("https://")) {
                "Official URL must start with https://"
            }

            val docRef = db.collection("opportunities").document(docId)
            val exists = docRef.get().await().exists()
            val common = mapOf(
                "title" to title,
                "provider" to provider,
                "category" to OpportunityCategory.fromRaw(opp.category).name,
                "studyLevel" to StudyLevel.fromRaw(opp.studyLevel).name,
                "fundingType" to FundingType.fromRaw(opp.fundingType).name,
                "fundingCoverage" to opp.fundingCoverage.trim().ifBlank { "Check official portal." }.take(1000),
                "country" to opp.country.trim().ifBlank { "Global" }.take(120),
                "eligibleCountries" to opp.eligibleCountries.trim().ifBlank { "Check official portal." }.take(1000),
                "fieldOfStudy" to opp.fieldOfStudy.trim().ifBlank { "Multiple fields" }.take(500),
                "summary" to opp.summary.trim().ifBlank { "International opportunity — verify details on official portal." }.take(2000),
                "eligibilityCriteria" to opp.eligibilityCriteria.trim().ifBlank { "Check official portal criteria." }.take(3000),
                "requiredDocuments" to opp.requiredDocuments.trim().ifBlank { "Check official portal." }.take(1500),
                "deadlineIso" to opp.deadlineIso.trim().take(40),
                "deadlineNote" to opp.deadlineNote.trim().ifBlank { "Check official portal." }.take(500),
                "cycleOpen" to opp.cycleOpen,
                "officialUrl" to officialUrl,
                "verificationStatus" to VerificationStatus.fromRaw(opp.verificationStatus).name,
                "lastVerifiedDate" to opp.lastVerifiedDate.trim().ifBlank { "2026-12-26" }.take(40),
                "verificationNotes" to opp.verificationNotes.trim().take(1000),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!exists) {
                val createPayload = common + mapOf(
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp()
                )
                docRef.set(createPayload).await()
            } else {
                docRef.update(common).await()
            }
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteOpportunity(oppId: String): Result<Unit> {
        val path = "opportunities/$oppId"
        return try {
            requireUserId()
            require(oppId.isNotBlank()) { "Opportunity ID cannot be blank." }
            db.collection("opportunities").document(oppId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun seedCatalogToFirestore(): Result<Int> {
        return try {
            requireUserId()
            var count = 0
            for (item in OfficialOpportunityCatalog.items) {
                val res = upsertOpportunity(item)
                if (res.isSuccess) count++
                else return Result.failure(res.exceptionOrNull() ?: IllegalStateException("Seed failed"))
            }
            Result.success(count)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "opportunities")
            Result.failure(e)
        }
    }

    // --- Student Profile ---
    fun observeProfile(userId: String): Flow<StudentProfile?> = flow {
        checkOwner(userId)
        val path = "users/$userId/profile/main"
        emitAll(
            db.collection("users").document(userId).collection("profile").document("main")
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(StudentProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(root, OperationType.GET, path)
                    }
                    throw root
                }
        )
    }

    suspend fun saveProfile(userId: String, profile: StudentProfile): Result<Unit> {
        val path = "users/$userId/profile/main"
        return try {
            checkOwner(userId)
            val docRef = db.collection("users").document(userId).collection("profile").document("main")
            val exists = docRef.get().await().exists()
            val common = mapOf(
                "nationality" to profile.nationality.trim().take(100),
                "countryOfResidence" to profile.countryOfResidence.trim().take(100),
                "age" to profile.age.coerceIn(0L, 120L),
                "currentEducationLevel" to profile.currentEducationLevel.trim().take(120),
                "targetStudyLevel" to StudyLevel.fromRaw(profile.targetStudyLevel).name,
                "highestQualification" to profile.highestQualification.trim().take(200),
                "institutionName" to profile.institutionName.trim().take(200),
                "gpaOrGrade" to profile.gpaOrGrade.trim().take(100),
                "graduationYear" to profile.graduationYear.coerceIn(0L, 2040L),
                "englishProficiency" to profile.englishProficiency.trim().take(80),
                "englishScore" to profile.englishScore.trim().take(80),
                "workExperienceMonths" to profile.workExperienceMonths.coerceIn(0L, 600L),
                "intendedCourse" to profile.intendedCourse.trim().take(220),
                "preferredDestinations" to profile.preferredDestinations.map { it.trim() }.filter { it.isNotBlank() }.take(15),
                "financialNeedSummary" to profile.financialNeedSummary.trim().take(1000),
                "fundingPreference" to FundingPreference.fromRaw(profile.fundingPreference).name,
                "leadershipSummary" to profile.leadershipSummary.trim().take(1500),
                "careerGoals" to profile.careerGoals.trim().take(1500),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!exists) {
                docRef.set(common + mapOf("userId" to userId, "createdAt" to FieldValue.serverTimestamp())).await()
            } else {
                docRef.update(common).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- Tracked Applications ---
    fun observeApplications(userId: String): Flow<List<TrackedApplication>> = flow {
        checkOwner(userId)
        val path = "users/$userId/applications"
        emitAll(
            db.collection("users").document(userId).collection("applications")
                .snapshots()
                .map { snap ->
                    snap.toObjects(TrackedApplication::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(root, OperationType.LIST, path)
                    }
                    throw root
                }
        )
    }

    suspend fun trackOpportunity(
        userId: String,
        opportunity: Opportunity,
        status: ApplicationStatus = ApplicationStatus.RESEARCHING,
        notes: String = ""
    ): Result<Unit> {
        val docId = sanitizeId(opportunity.id)
        val path = "users/$userId/applications/$docId"
        return try {
            checkOwner(userId)
            val docRef = db.collection("users").document(userId).collection("applications").document(docId)
            val exists = docRef.get().await().exists()
            if (!exists) {
                val payload = mapOf(
                    "userId" to userId,
                    "opportunityId" to docId,
                    "opportunityTitle" to opportunity.title.take(240),
                    "provider" to opportunity.provider.take(180),
                    "country" to opportunity.country.take(120),
                    "deadlineNote" to opportunity.deadlineNote.take(500),
                    "officialUrl" to opportunity.officialUrl.take(600),
                    "status" to status.name,
                    "notes" to notes.take(2000),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                val updates = mapOf(
                    "status" to status.name,
                    "notes" to notes.take(2000),
                    "deadlineNote" to opportunity.deadlineNote.take(500),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateApplication(
        userId: String,
        applicationId: String,
        status: ApplicationStatus,
        notes: String
    ): Result<Unit> {
        val path = "users/$userId/applications/$applicationId"
        return try {
            checkOwner(userId)
            require(applicationId.isNotBlank()) { "Application ID must not be blank." }
            db.collection("users").document(userId).collection("applications").document(applicationId)
                .update(
                    mapOf(
                        "status" to status.name,
                        "notes" to notes.trim().take(2000),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteApplication(userId: String, applicationId: String): Result<Unit> {
        val path = "users/$userId/applications/$applicationId"
        return try {
            checkOwner(userId)
            db.collection("users").document(userId).collection("applications").document(applicationId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- AI Match Assessments ---
    fun observeMatches(userId: String): Flow<List<MatchAssessment>> = flow {
        checkOwner(userId)
        val path = "users/$userId/matches"
        emitAll(
            db.collection("users").document(userId).collection("matches")
                .snapshots()
                .map { snap ->
                    snap.toObjects(MatchAssessment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.matchScore }
                }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(root, OperationType.LIST, path)
                    }
                    throw root
                }
        )
    }

    suspend fun saveMatches(userId: String, matches: List<MatchAssessment>): Result<Unit> {
        return try {
            checkOwner(userId)
            val col = db.collection("users").document(userId).collection("matches")
            for (match in matches) {
                val docId = sanitizeId(match.opportunityId)
                val docRef = col.document(docId)
                val exists = docRef.get().await().exists()
                val common = mapOf(
                    "opportunityTitle" to match.opportunityTitle.take(240),
                    "provider" to match.provider.take(180),
                    "country" to match.country.take(120),
                    "fundingCoverage" to match.fundingCoverage.take(1000),
                    "deadlineNote" to match.deadlineNote.take(500),
                    "officialUrl" to match.officialUrl.take(600),
                    "verificationStatus" to VerificationStatus.fromRaw(match.verificationStatus).name,
                    "cycleOpen" to match.cycleOpen,
                    "matchScore" to match.matchScore.coerceIn(0L, 100L),
                    "eligibilityStatus" to EligibilityStatus.fromRaw(match.eligibilityStatus).name,
                    "whyQualified" to match.whyQualified.take(2000),
                    "eligibilitySummary" to match.eligibilitySummary.take(2000),
                    "missingRequirements" to match.missingRequirements.take(2000),
                    "confidenceLevel" to ConfidenceLevel.fromRaw(match.confidenceLevel).name,
                    "aiDisclaimer" to match.aiDisclaimer.take(1000),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (!exists) {
                    docRef.set(
                        common + mapOf(
                            "userId" to userId,
                            "opportunityId" to docId,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } else {
                    docRef.update(common).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$userId/matches")
            Result.failure(e)
        }
    }

    // --- Motivation Letter Drafts ---
    fun observeDrafts(userId: String): Flow<List<MotivationDraft>> = flow {
        checkOwner(userId)
        val path = "users/$userId/drafts"
        emitAll(
            db.collection("users").document(userId).collection("drafts")
                .snapshots()
                .map { snap ->
                    snap.toObjects(MotivationDraft::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(root, OperationType.LIST, path)
                    }
                    throw root
                }
        )
    }

    suspend fun saveDraft(userId: String, draft: MotivationDraft): Result<String> {
        val docId = if (draft.id.isNotBlank()) sanitizeId(draft.id) else "draft-${UUID.randomUUID().toString().take(12)}"
        val path = "users/$userId/drafts/$docId"
        return try {
            checkOwner(userId)
            val content = draft.content.trim().take(15000)
            require(content.isNotBlank()) { "Draft content cannot be empty." }
            val words = content.split(Regex("\\s+")).count { it.isNotBlank() }.toLong().coerceIn(0L, 5000L)
            val docRef = db.collection("users").document(userId).collection("drafts").document(docId)
            val exists = docRef.get().await().exists()
            val common = mapOf(
                "opportunityId" to draft.opportunityId.take(128),
                "title" to draft.title.trim().ifBlank { draft.targetProgram.trim() }.ifBlank { "Motivation Letter" }.take(260),
                "targetProgram" to draft.targetProgram.trim().ifBlank { "International Program" }.take(220),
                "tone" to EssayTone.fromRaw(draft.tone).name,
                "promptNotes" to draft.promptNotes.trim().take(2000),
                "content" to content,
                "wordCount" to words,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!exists) {
                docRef.set(common + mapOf("userId" to userId, "createdAt" to FieldValue.serverTimestamp())).await()
            } else {
                docRef.update(common).await()
            }
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteDraft(userId: String, draftId: String): Result<Unit> {
        val path = "users/$userId/drafts/$draftId"
        return try {
            checkOwner(userId)
            db.collection("users").document(userId).collection("drafts").document(draftId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- CV Profile ---
    fun observeCvProfile(userId: String): Flow<CvProfile?> = flow {
        checkOwner(userId)
        val path = "users/$userId/cv/main"
        emitAll(
            db.collection("users").document(userId).collection("cv").document("main")
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(CvProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(root, OperationType.GET, path)
                    }
                    throw root
                }
        )
    }

    suspend fun saveCvProfile(userId: String, cv: CvProfile): Result<Unit> {
        val path = "users/$userId/cv/main"
        return try {
            checkOwner(userId)
            val docRef = db.collection("users").document(userId).collection("cv").document("main")
            val exists = docRef.get().await().exists()
            val common = mapOf(
                "headline" to cv.headline.trim().take(200),
                "phone" to cv.phone.trim().take(60),
                "location" to cv.location.trim().take(120),
                "linkedinUrl" to cv.linkedinUrl.trim().take(250),
                "summary" to cv.summary.trim().take(2500),
                "educationItems" to cv.educationItems.take(15),
                "experienceItems" to cv.experienceItems.take(20),
                "skills" to cv.skills.map { it.trim() }.filter { it.isNotBlank() }.take(40),
                "awards" to cv.awards.map { it.trim() }.filter { it.isNotBlank() }.take(25),
                "languages" to cv.languages.map { it.trim() }.filter { it.isNotBlank() }.take(15),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!exists) {
                docRef.set(common + mapOf("userId" to userId, "createdAt" to FieldValue.serverTimestamp())).await()
            } else {
                docRef.update(common).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- Document Vault Metadata ---
    fun observeDocuments(userId: String): Flow<List<DocumentRecord>> = flow {
        checkOwner(userId)
        val path = "users/$userId/documents"
        emitAll(
            db.collection("users").document(userId).collection("documents")
                .snapshots()
                .map { snap ->
                    snap.toObjects(DocumentRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(root, OperationType.LIST, path)
                    }
                    throw root
                }
        )
    }

    suspend fun addDocumentMetadata(userId: String, doc: DocumentRecord): Result<String> {
        val docId = "doc-${UUID.randomUUID().toString().take(12)}"
        val path = "users/$userId/documents/$docId"
        return try {
            checkOwner(userId)
            val payload = mapOf(
                "userId" to userId,
                "title" to doc.title.trim().ifBlank { doc.originalName }.take(200),
                "docType" to VaultDocType.fromRaw(doc.docType).name,
                "originalName" to doc.originalName.trim().ifBlank { "document" }.take(240),
                "storedFileName" to doc.storedFileName.trim().take(200),
                "mimeType" to doc.mimeType.trim().ifBlank { "application/octet-stream" }.take(120),
                "sizeBytes" to doc.sizeBytes.coerceIn(0L, 20_971_520L),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(userId).collection("documents").document(docId)
                .set(payload).await()
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteDocumentMetadata(userId: String, documentId: String): Result<Unit> {
        val path = "users/$userId/documents/$documentId"
        return try {
            checkOwner(userId)
            db.collection("users").document(userId).collection("documents").document(documentId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Scholar Quest Score Tracking ---
    fun observeGameProgress(userId: String): Flow<GameProgress> = flow {
        checkOwner(userId)
        val path = "users/$userId/gameProgress/main"
        emitAll(
            db.collection("users").document(userId).collection("gameProgress").document("main")
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(GameProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            ?: GameProgress(userId = userId, score = 0L)
                    } else {
                        GameProgress(userId = userId, score = 0L)
                    }
                }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(root, OperationType.GET, path)
                    }
                    throw root
                }
        )
    }

    suspend fun saveGameProgress(userId: String, progress: GameProgress): Result<Unit> {
        val path = "users/$userId/gameProgress/main"
        return try {
            checkOwner(userId)
            val docRef = db.collection("users").document(userId).collection("gameProgress").document("main")
            val exists = docRef.get().await().exists()
            val common = mapOf(
                "score" to progress.score.coerceIn(0L, 100_000L),
                "streak" to progress.streak.coerceIn(0L, 100L),
                "answeredChoiceIds" to progress.answeredChoiceIds.distinct().take(50),
                "correctChoiceIds" to progress.correctChoiceIds.distinct().take(50),
                "discoveredSecretIds" to progress.discoveredSecretIds.distinct().take(20),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!exists) {
                docRef.set(common + mapOf("userId" to userId, "createdAt" to FieldValue.serverTimestamp())).await()
            } else {
                docRef.update(common).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun resetGameProgress(userId: String): Result<Unit> =
        saveGameProgress(
            userId = userId,
            progress = GameProgress(
                userId = userId,
                score = 0L,
                streak = 0L,
                answeredChoiceIds = emptyList(),
                correctChoiceIds = emptyList(),
                discoveredSecretIds = emptyList()
            )
        )
}
