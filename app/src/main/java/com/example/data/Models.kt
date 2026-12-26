package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class OpportunityCategory(val label: String) {
    SCHOLARSHIP("Scholarship"),
    UNIVERSITY("University"),
    INTERNSHIP("Internship"),
    FELLOWSHIP("Fellowship"),
    JOB("Job"),
    DEVELOPMENT("Prof. Dev");

    companion object {
        fun fromRaw(raw: String): OpportunityCategory =
            entries.firstOrNull { it.name == raw } ?: SCHOLARSHIP
    }
}

enum class StudyLevel(val label: String) {
    UNDERGRADUATE("Undergraduate"),
    MASTERS("Master's"),
    PHD("PhD"),
    POSTDOC("Postdoc"),
    PROFESSIONAL("Professional");

    companion object {
        fun fromRaw(raw: String): StudyLevel =
            entries.firstOrNull { it.name == raw } ?: MASTERS
    }
}

enum class FundingType(val label: String) {
    FULL("Full Funding"),
    PARTIAL("Partial Funding"),
    TUITION_ONLY("Tuition Waiver"),
    STIPEND_ONLY("Paid Stipend"),
    UNSPECIFIED("Check Portal");

    companion object {
        fun fromRaw(raw: String): FundingType =
            entries.firstOrNull { it.name == raw } ?: UNSPECIFIED
    }
}

enum class FundingPreference(val label: String) {
    FULL_ONLY("Full Scholarships Only"),
    FULL_OR_PARTIAL("Full or Partial Funding"),
    SELF_OR_PARTIAL("Partial / Self-Funded Open");

    companion object {
        fun fromRaw(raw: String): FundingPreference =
            entries.firstOrNull { it.name == raw } ?: FULL_ONLY
    }
}

enum class VerificationStatus(val label: String) {
    VERIFIED("Verified"),
    NEEDS_REVIEW("Verify Portal"),
    UNVERIFIED("Unverified");

    companion object {
        fun fromRaw(raw: String): VerificationStatus =
            entries.firstOrNull { it.name == raw } ?: NEEDS_REVIEW
    }
}

enum class ApplicationStatus(val label: String) {
    RESEARCHING("Researching"),
    DRAFTING("Drafting"),
    SUBMITTED("Submitted"),
    INTERVIEW("Interview"),
    AWARDED("Awarded"),
    REJECTED("Rejected");

    companion object {
        fun fromRaw(raw: String): ApplicationStatus =
            entries.firstOrNull { it.name == raw } ?: RESEARCHING
    }
}

enum class EligibilityStatus(val label: String) {
    ELIGIBLE("Eligible"),
    PARTIALLY_ELIGIBLE("Partial Match"),
    INELIGIBLE("Ineligible"),
    CHECK_OFFICIAL_PORTAL("Check Portal");

    companion object {
        fun fromRaw(raw: String): EligibilityStatus =
            entries.firstOrNull { it.name == raw } ?: CHECK_OFFICIAL_PORTAL
    }
}

enum class ConfidenceLevel(val label: String) {
    HIGH("High Confidence"),
    MEDIUM("Medium Confidence"),
    LOW_NEEDS_VERIFICATION("Needs Verification");

    companion object {
        fun fromRaw(raw: String): ConfidenceLevel =
            entries.firstOrNull { it.name == raw } ?: LOW_NEEDS_VERIFICATION
    }
}

enum class EssayTone(val label: String) {
    ACADEMIC("Academic"),
    LEADERSHIP("Leadership"),
    IMPACT_FOCUSED("Impact-Focused");

    companion object {
        fun fromRaw(raw: String): EssayTone =
            entries.firstOrNull { it.name == raw } ?: ACADEMIC
    }
}

enum class VaultDocType(val label: String) {
    TRANSCRIPT("Transcript"),
    CV("CV / Resume"),
    MOTIVATION_LETTER("Motivation Letter"),
    LANGUAGE_CERT("Language Certificate"),
    ID_PASSPORT("Passport / ID"),
    REFERENCE("Reference Letter"),
    OTHER("Other");

    companion object {
        fun fromRaw(raw: String): VaultDocType =
            entries.firstOrNull { it.name == raw } ?: OTHER
    }
}

@Keep
@IgnoreExtraProperties
data class Opportunity(
    @DocumentId val id: String = "",
    val title: String = "",
    val provider: String = "",
    val category: String = OpportunityCategory.SCHOLARSHIP.name,
    val studyLevel: String = StudyLevel.MASTERS.name,
    val fundingType: String = FundingType.FULL.name,
    val fundingCoverage: String = "",
    val country: String = "",
    val eligibleCountries: String = "",
    val fieldOfStudy: String = "",
    val summary: String = "",
    val eligibilityCriteria: String = "",
    val requiredDocuments: String = "",
    val deadlineIso: String = "",
    val deadlineNote: String = "",
    val cycleOpen: Boolean = true,
    val officialUrl: String = "",
    val verificationStatus: String = VerificationStatus.VERIFIED.name,
    val lastVerifiedDate: String = "",
    val verificationNotes: String = "",
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val categoryEnum: OpportunityCategory get() = OpportunityCategory.fromRaw(category)
    val studyLevelEnum: StudyLevel get() = StudyLevel.fromRaw(studyLevel)
    val fundingTypeEnum: FundingType get() = FundingType.fromRaw(fundingType)
    val verificationEnum: VerificationStatus get() = VerificationStatus.fromRaw(verificationStatus)
}

@Keep
@IgnoreExtraProperties
data class StudentProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val nationality: String = "",
    val countryOfResidence: String = "",
    val age: Long = 0L,
    val currentEducationLevel: String = "",
    val targetStudyLevel: String = StudyLevel.MASTERS.name,
    val highestQualification: String = "",
    val institutionName: String = "",
    val gpaOrGrade: String = "",
    val graduationYear: Long = 0L,
    val englishProficiency: String = "IELTS",
    val englishScore: String = "",
    val workExperienceMonths: Long = 0L,
    val intendedCourse: String = "",
    val preferredDestinations: List<String> = emptyList(),
    val financialNeedSummary: String = "",
    val fundingPreference: String = FundingPreference.FULL_ONLY.name,
    val leadershipSummary: String = "",
    val careerGoals: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val completenessPercent: Int
        get() {
            val checks = listOf(
                nationality.isNotBlank(),
                countryOfResidence.isNotBlank(),
                currentEducationLevel.isNotBlank(),
                gpaOrGrade.isNotBlank(),
                englishProficiency.isNotBlank(),
                intendedCourse.isNotBlank(),
                financialNeedSummary.isNotBlank(),
                leadershipSummary.isNotBlank()
            )
            return ((checks.count { it } * 100) / checks.size)
        }
}

@Keep
@IgnoreExtraProperties
data class TrackedApplication(
    @DocumentId val id: String = "",
    val userId: String = "",
    val opportunityId: String = "",
    val opportunityTitle: String = "",
    val provider: String = "",
    val country: String = "",
    val deadlineNote: String = "",
    val officialUrl: String = "",
    val status: String = ApplicationStatus.RESEARCHING.name,
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val statusEnum: ApplicationStatus get() = ApplicationStatus.fromRaw(status)
}

@Keep
@IgnoreExtraProperties
data class MatchAssessment(
    @DocumentId val id: String = "",
    val userId: String = "",
    val opportunityId: String = "",
    val opportunityTitle: String = "",
    val provider: String = "",
    val country: String = "",
    val fundingCoverage: String = "",
    val deadlineNote: String = "",
    val officialUrl: String = "",
    val verificationStatus: String = VerificationStatus.NEEDS_REVIEW.name,
    val cycleOpen: Boolean = true,
    val matchScore: Long = 0L,
    val eligibilityStatus: String = EligibilityStatus.CHECK_OFFICIAL_PORTAL.name,
    val whyQualified: String = "",
    val eligibilitySummary: String = "",
    val missingRequirements: String = "",
    val confidenceLevel: String = ConfidenceLevel.LOW_NEEDS_VERIFICATION.name,
    val aiDisclaimer: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val eligibilityEnum: EligibilityStatus get() = EligibilityStatus.fromRaw(eligibilityStatus)
    val confidenceEnum: ConfidenceLevel get() = ConfidenceLevel.fromRaw(confidenceLevel)
    val verificationEnum: VerificationStatus get() = VerificationStatus.fromRaw(verificationStatus)
}

@Keep
@IgnoreExtraProperties
data class MotivationDraft(
    @DocumentId val id: String = "",
    val userId: String = "",
    val opportunityId: String = "",
    val title: String = "",
    val targetProgram: String = "",
    val tone: String = EssayTone.ACADEMIC.name,
    val promptNotes: String = "",
    val content: String = "",
    val wordCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val toneEnum: EssayTone get() = EssayTone.fromRaw(tone)
}

@Keep
@IgnoreExtraProperties
data class CvProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val headline: String = "",
    val phone: String = "",
    val location: String = "",
    val linkedinUrl: String = "",
    val summary: String = "",
    val educationItems: List<Map<String, String>> = emptyList(),
    val experienceItems: List<Map<String, String>> = emptyList(),
    val skills: List<String> = emptyList(),
    val awards: List<String> = emptyList(),
    val languages: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DocumentRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val docType: String = VaultDocType.OTHER.name,
    val originalName: String = "",
    val storedFileName: String = "",
    val mimeType: String = "application/octet-stream",
    val sizeBytes: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val docTypeEnum: VaultDocType get() = VaultDocType.fromRaw(docType)
}

@Keep
@IgnoreExtraProperties
data class GameProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val score: Long = 0L,
    val streak: Long = 0L,
    val answeredChoiceIds: List<String> = emptyList(),
    val correctChoiceIds: List<String> = emptyList(),
    val discoveredSecretIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val rankTitle: String
        get() = when {
            score >= 450L -> "Global Laureate"
            score >= 300L -> "Verified Fellow"
            score >= 175L -> "Strong Contender"
            score >= 50L -> "Rising Scholar"
            else -> "New Explorer"
        }
}

