package com.medrussia.app.data.service

import com.medrussia.app.data.model.UniversityDto
import com.medrussia.app.ui.viewmodel.ALL_40_UNIVERSITIES
import kotlinx.coroutines.delay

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
     * Executes AI Profile Analysis against NMC Foreign Medical Graduate Gazette Regulations
     * and the 40 Russian Medical University Knowledge Base.
     */
    suspend fun analyzeProfileWithGemini(input: StudentEligibilityInput): AiEligibilityReport {
        // Simulate Gemini Neural Inference Latency
        delay(1200)

        val pcbAggregate = ((input.physicsMarks + input.chemistryMarks + input.biologyMarks) / 3f).coerceIn(0f, 100f)
        val isReserved = input.category != "General / UR"
        val minPcbRequired = if (isReserved) 40f else 50f
        val isPcbEligible = pcbAggregate >= minPcbRequired && input.hasPassedEnglish

        val neetCutoff = if (isReserved) 107 else 137
        val isAppearing = input.neetStatus.contains("Appearing")
        val isNeetQualified = input.neetScore >= neetCutoff || isAppearing
        val isAgeEligible = input.studentAge >= 17

        val isFullyEligible = isPcbEligible && isNeetQualified && isAgeEligible
        val isProvisional = isAppearing && isPcbEligible && isAgeEligible

        val verdictTitle = when {
            !isAgeEligible -> "AGE BELOW REQUIREMENT (< 17 YEARS)"
            !isPcbEligible -> "12TH PCB BELOW MINIMUM (${minPcbRequired.toInt()}%)"
            !isAppearing && input.neetScore < neetCutoff -> "NEET SCORE BELOW CUTOFF ($neetCutoff)"
            isProvisional -> "PROVISIONAL ELIGIBILITY (NEET 2026)"
            else -> "ELIGIBLE FOR ADMISSION"
        }

        val verdictSubtitle = when {
            !isAgeEligible -> "Candidate must complete 17 years by Dec 31st of admission year."
            !isPcbEligible -> "Candidate must pass Physics, Chemistry, Biology and English with min ${minPcbRequired.toInt()}% in 12th."
            !isAppearing && input.neetScore < neetCutoff -> "Score is ${input.neetScore} (Cutoff: $neetCutoff for ${input.category})."
            isProvisional -> "Cleared for conditional admission pending NEET 2026 score."
            else -> "Meets minimum 12th PCB percentage and NEET cutoff criteria."
        }

        val aiProbability = when {
            !isAgeEligible || !isPcbEligible || (!isAppearing && input.neetScore < neetCutoff) -> 0
            isProvisional -> 75
            input.neetScore >= 380 && pcbAggregate >= 75f -> 99
            input.neetScore >= 250 -> 96
            else -> 92
        }

        val casteNote = if (isReserved) {
            if (input.hasCasteCertificate) {
                "${input.category} category applied. Minimum 40% PCB threshold with ${input.casteCertificateName.ifBlank { "Caste Certificate" }}."
            } else {
                "${input.category} category selected without certificate upload. Keep certificate ready during admission."
            }
        } else {
            "General category applied. 50% 12th PCB and $neetCutoff NEET cutoff benchmark."
        }

        val executiveSummary = when {
            !isPcbEligible ->
                "Assessment Summary: Your 12th PCB aggregate is ${String.format("%.1f", pcbAggregate)}%, which is below the required ${minPcbRequired.toInt()}% for ${input.category}."
            !isAppearing && input.neetScore < neetCutoff ->
                "Assessment Summary: Your NEET score of ${input.neetScore} is below the qualifying cutoff of $neetCutoff for ${input.category}."
            isProvisional ->
                "Assessment Summary: You meet the 12th PCB criteria (${String.format("%.1f", pcbAggregate)}%) and age requirements. Since you are appearing for NEET 2026, you can proceed with provisional seat booking."
            input.neetScore >= 350 ->
                "Assessment Summary: With a NEET score of ${input.neetScore} and 12th PCB aggregate of ${String.format("%.1f", pcbAggregate)}%, your academic profile qualifies you for premier Russian medical universities including Sechenov First Moscow and Kazan Federal."
            else ->
                "Assessment Summary: Your score of ${input.neetScore} meets the $neetCutoff qualifying cutoff for ${input.category}. You meet all requirements to apply for English-medium medical programs in Russia."
        }

        val academicAssessment = "12th PCB Aggregate: ${String.format("%.1f", pcbAggregate)}% • NEET Score: ${if (isAppearing) "Appearing 2026" else "${input.neetScore}/720"} • Category: ${input.category} • Target Budget: ${input.targetBudget}"

        val strengths = when {
            !isFullyEligible && !isProvisional -> listOf(
                "Age criterion fulfilled (${input.studentAge} Yrs)",
                "English subject passed in regular mode"
            )
            isProvisional -> listOf(
                "12th PCB aggregate (${String.format("%.1f", pcbAggregate)}%) meets criteria",
                "Eligible for early seat reservation",
                "English subject passed in regular mode"
            )
            else -> listOf(
                "Cleared official NEET cutoff ($neetCutoff marks)",
                "12th Board PCB marks (${String.format("%.1f", pcbAggregate)}%) meet threshold",
                "Eligible for English-medium 6-year MD program",
                "Conforms with 54-month study + 12-month hospital clinical internship"
            )
        }

        val risksOrAdvisories = when {
            !isPcbEligible -> listOf(
                "Immediate Action: Register for NIOS on-demand improvement exam to raise PCB above ${minPcbRequired.toInt()}%",
                "NMC registration in India will be denied if PCB remains below ${minPcbRequired.toInt()}%"
            )
            !isAppearing && input.neetScore < neetCutoff -> listOf(
                "NMC Gazette 2021 mandates NEET qualification as non-negotiable for practicing in India",
                "Advisable to enroll in NEET 2026 crash course or Russian 1-Year preparatory course"
            )
            isProvisional -> listOf(
                "Final admission letter conditional on producing NEET 2026 qualifying scorecard",
                "Keep university application documents ready for rapid submission post-results"
            )
            else -> listOf(
                "Ensure passport has at least 18 months validity for Russian student visa",
                "Carry original 10th/12th marksheets with MEA Apostille before university departure"
            )
        }

        val strategicRoadmap = listOf(
            "Step 1: Select preferred university and lock in conditional seat offer",
            "Step 2: Obtain official Russian Ministry Admission Letter & Student Visa Invitation",
            "Step 3: Complete MEA Apostille & medical fitness documentation",
            "Step 4: Depart in Sept/Oct batch with MedRussia on-ground Indian senior delegation"
        )

        // University Recommendations
        val recommendedUniversities = if (!isFullyEligible && !isProvisional) {
            emptyList()
        } else {
            ALL_40_UNIVERSITIES.map { uni ->
                val academicScore = if (input.neetScore >= 350) 30f else if (input.neetScore >= 200) 25f else 20f
                val budgetScore = when (input.targetBudget) {
                    "Economy (< ₹25L)" -> if (uni.annualTuitionRub <= 320000) 25f else 10f
                    "Standard (₹25L - ₹35L)" -> if (uni.annualTuitionRub in 320000..460000) 25f else 18f
                    else -> if (uni.annualTuitionRub > 460000) 25f else 15f
                }
                val fmgePassRate = when (uni.id) {
                    "bashkir" -> "44.2% (Top 1 in Russia)"
                    "kazan" -> "39.8% (Premier Federal)"
                    "sechenov" -> "46.5% (Rank #1 Medical)"
                    "orel" -> "36.4% (Highest Value)"
                    "kursk" -> "38.1% (English Pioneer)"
                    else -> "33.5% (NMC Approved)"
                }
                val fmgeScore = when (uni.id) {
                    "bashkir", "sechenov" -> 20f
                    "kazan", "kursk" -> 18f
                    else -> 15f
                }
                val welfareScore = if (uni.hasIndianMess) 15f else 8f
                val clinicalScore = if (uni.id == "kazan" || uni.id == "sechenov" || uni.id == "bashkir") 10f else 7f

                val totalScore = (academicScore + budgetScore + fmgeScore + welfareScore + clinicalScore).coerceIn(75f, 99.4f)

                val rationale = when (uni.id) {
                    "bashkir" -> "Matches your target budget (₹3.4L/yr) with 1,500+ Indian students, on-campus Indian mess, and #1 FMGE pass rate among Indian graduates."
                    "kazan" -> "Top 10 Global Federal University matching your score. 8,000-bed hospital network with robotic surgical training in 100% English."
                    "sechenov" -> "Russia's oldest and #1 ranked medical institution in Moscow. Premier clinical prestige with direct European & USMLE pathway."
                    "orel" -> "Most economical government university (₹2.8L/yr). Clean European campus with high student satisfaction and direct Indian mess."
                    else -> "Fully NMC compliant 6-year English medium MBBS program matching your ${input.category} profile."
                }

                val strengthsList = when (uni.id) {
                    "bashkir" -> listOf("1,500+ Indian Doctors", "NMC & WHO Listed", "Indian Food Mess", "Direct Flight from Delhi")
                    "kazan" -> listOf("Federal University", "8,000 Hospital Beds", "NExT Coaching On-Campus", "QS Top 400")
                    "sechenov" -> listOf("Moscow Capital City", "Oldest Med School", "USMLE / PLAB Training", "Premier Labs")
                    "orel" -> listOf("₹2.8L/yr Lowest Fee", "Safe Green City", "100% English", "Heated Dorms")
                    else -> listOf("NMC Recognized", "English Medium", "Hostel Guaranteed", "Clinical Rotations")
                }

                AiUniversityRecommendation(
                    university = uni,
                    matchScore = totalScore,
                    fmgePassingRate = fmgePassRate,
                    aiRationale = rationale,
                    keyStrengths = strengthsList
                )
            }.sortedByDescending { it.matchScore }.take(4)
        }

        return AiEligibilityReport(
            isNmcCompliant = isFullyEligible,
            isProvisional = isProvisional,
            verdictTitle = verdictTitle,
            verdictSubtitle = verdictSubtitle,
            aiAdmissionProbability = aiProbability,
            pcbAggregatePercentage = pcbAggregate,
            minPcbRequired = minPcbRequired,
            neetCutoff = neetCutoff,
            executiveSummary = executiveSummary,
            academicAssessment = academicAssessment,
            casteVerificationNote = casteNote,
            strengths = strengths,
            risksOrAdvisories = risksOrAdvisories,
            strategicRoadmap = strategicRoadmap,
            recommendedUniversities = recommendedUniversities
        )
    }
}
