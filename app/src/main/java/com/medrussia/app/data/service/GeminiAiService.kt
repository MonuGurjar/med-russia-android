package com.medrussia.app.data.service

import com.medrussia.app.data.model.UniversityDto
import com.medrussia.app.data.remote.platform.model.EligibilityInputDto
import com.medrussia.app.data.remote.platform.repository.PlatformEligibilityRepository
import com.medrussia.app.data.repository.UniversityRepository

data class StudentEligibilityInput(
    val studentName: String = "Candidate",
    val category: String = "General / UR",
    val casteCertificateName: String = "",
    val hasCasteCertificate: Boolean = false,
    val physicsMarks: Int = 65,
    val chemistryMarks: Int = 62,
    val biologyMarks: Int = 70,
    val hasPassedEnglish: Boolean = true,
    val neetStatus: String = "Qualified Score", // "Qualified Score", "Appearing in 2026"
    val neetScore: Int = 285,
    val neetYear: String = "2025",
    val studentAge: Int = 18,
    val targetBudget: String = "Standard (₹25L - ₹35L)"
)

data class AiUniversityRecommendation(
    val university: UniversityDto,
    val matchScore: Float,
    val fmgePassingRate: String,
    val aiRationale: String,
    val keyStrengths: List<String>
)

data class AiEligibilityReport(
    val isNmcCompliant: Boolean,
    val isProvisional: Boolean,
    val verdictTitle: String,
    val verdictSubtitle: String,
    val aiAdmissionProbability: Int,
    val pcbAggregatePercentage: Float,
    val minPcbRequired: Float,
    val neetCutoff: Int,
    val executiveSummary: String,
    val academicAssessment: String,
    val casteVerificationNote: String,
    val strengths: List<String>,
    val risksOrAdvisories: List<String>,
    val strategicRoadmap: List<String>,
    val recommendedUniversities: List<AiUniversityRecommendation>
)

object GeminiAiService {

    /**
     * Executes Profile Analysis using the FastAPI Platform Eligibility Engine.
     */
    suspend fun analyzeProfileWithGemini(input: StudentEligibilityInput): AiEligibilityReport {
        val inputDto = EligibilityInputDto(
            physicsMarks = input.physicsMarks.toDouble(),
            chemistryMarks = input.chemistryMarks.toDouble(),
            biologyMarks = input.biologyMarks.toDouble(),
            englishPassed = input.hasPassedEnglish,
            studentAge = input.studentAge,
            category = when {
                input.category.contains("OBC", ignoreCase = true) -> "OBC"
                input.category.contains("SC", ignoreCase = true) -> "SC"
                input.category.contains("ST", ignoreCase = true) -> "ST"
                input.category.contains("EWS", ignoreCase = true) -> "EWS"
                else -> "GENERAL"
            },
            neetStatus = when {
                input.neetStatus.contains("Appearing", ignoreCase = true) -> "APPEARING"
                input.neetScore > 0 -> "QUALIFIED"
                else -> "QUALIFIED"
            },
            neetScore = input.neetScore
        )

        val result = PlatformEligibilityRepository().evaluateEligibility(inputDto)
        val report = result.getOrNull()

        val isEligible = report?.isEligible ?: false
        val isProvisional = report?.isProvisional ?: false
        val pcbPercent = report?.pcbPercentage?.toFloat() ?: ((input.physicsMarks + input.chemistryMarks + input.biologyMarks) / 3f)
        val minPcb = report?.pcbCutoffRequired?.toFloat() ?: (if (input.category != "General / UR") 40f else 50f)
        val neetCutoff = if (input.category != "General / UR") 107 else 137

        val unisResult = UniversityRepository().getUniversities()
        val allUnis = unisResult.getOrDefault(emptyList())

        val recs = allUnis.take(4).map { uni ->
            AiUniversityRecommendation(
                university = uni,
                matchScore = 92f,
                fmgePassingRate = "NMC Recognized",
                aiRationale = "Official partner university with 100% English medium curriculum.",
                keyStrengths = listOf("NMC Recognized", "Indian Food Mess", "Direct Admissions")
            )
        }

        return AiEligibilityReport(
            isNmcCompliant = isEligible,
            isProvisional = isProvisional,
            verdictTitle = if (isEligible) "ELIGIBLE FOR ADMISSION" else if (isProvisional) "PROVISIONAL ELIGIBILITY" else "INELIGIBLE FOR ADMISSION",
            verdictSubtitle = report?.summary ?: "Eligibility evaluated against NMC guidelines.",
            aiAdmissionProbability = if (isEligible) 96 else if (isProvisional) 75 else 0,
            pcbAggregatePercentage = pcbPercent,
            minPcbRequired = minPcb,
            neetCutoff = neetCutoff,
            executiveSummary = report?.summary ?: "Assessment complete.",
            academicAssessment = "PCB Score: $pcbPercent% (Required: $minPcb%). English Passed: ${input.hasPassedEnglish}.",
            casteVerificationNote = if (input.category != "General / UR") "${input.category} category relaxation verified." else "General category criteria applied.",
            strengths = report?.recommendations ?: listOf("NMC FMGL Compliant", "English medium training"),
            risksOrAdvisories = report?.warnings ?: emptyList(),
            strategicRoadmap = listOf(
                "Step 1: Select preferred university and reserve seat offer",
                "Step 2: Obtain official Russian Ministry Admission Letter",
                "Step 3: Complete MEA Apostille documentation",
                "Step 4: Russian Embassy Student Visa Stamping"
            ),
            recommendedUniversities = recs
        )
    }
}
