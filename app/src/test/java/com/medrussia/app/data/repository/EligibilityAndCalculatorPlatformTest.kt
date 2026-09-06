package com.medrussia.app.data.repository

import com.medrussia.app.data.remote.platform.model.BudgetEstimateRequest
import com.medrussia.app.data.remote.platform.model.BudgetEstimateResponse
import com.medrussia.app.data.remote.platform.model.EligibilityInputDto
import com.medrussia.app.data.remote.platform.model.EligibilityReportResponse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EligibilityAndCalculatorPlatformTest {

    @Test
    fun testEligibilityInputDtoCreation() {
        val input = EligibilityInputDto(
            physicsMarks = 65.0,
            chemistryMarks = 70.0,
            biologyMarks = 75.0,
            englishPassed = true,
            studentAge = 18,
            category = "general",
            neetStatus = "qualified",
            neetScore = 380,
            targetUniversityId = "uni_sec_01"
        )

        assertEquals(65.0, input.physicsMarks, 0.01)
        assertEquals(70.0, input.chemistryMarks, 0.01)
        assertEquals(75.0, input.biologyMarks, 0.01)
        assertTrue(input.englishPassed)
        assertEquals(18, input.studentAge)
        assertEquals(380, input.neetScore)
    }

    @Test
    fun testEligibilityReportResponseStructure() {
        val report = EligibilityReportResponse(
            isEligible = true,
            isProvisional = false,
            pcbPercentage = 70.0,
            pcbCutoffRequired = 50.0,
            pcbPassed = true,
            agePassed = true,
            neetPassed = true,
            englishPassed = true,
            summary = "Candidate satisfies statutory NMC FMGL 2021 regulations."
        )

        assertTrue(report.isEligible)
        assertEquals(70.0, report.pcbPercentage, 0.01)
        assertEquals(50.0, report.pcbCutoffRequired, 0.01)
        assertTrue(report.pcbPassed)
        assertTrue(report.agePassed)
    }

    @Test
    fun testBudgetEstimateCalculationStructure() {
        val estimate = BudgetEstimateResponse(
            universityId = "uni_sec_01",
            universityName = "Sechenov University",
            hedgedForexRate = 1.05,
            total6YearInr = 3850000.0,
            total6YearRub = 3666666.0,
            total6YearUsd = 46000.0,
            savingsVsIndianPrivateInr = 4650000.0,
            annualBreakdown = emptyList()
        )

        assertEquals("uni_sec_01", estimate.universityId)
        assertEquals(3850000.0, estimate.total6YearInr, 0.01)
        assertEquals(4650000.0, estimate.savingsVsIndianPrivateInr, 0.01)
    }
}
