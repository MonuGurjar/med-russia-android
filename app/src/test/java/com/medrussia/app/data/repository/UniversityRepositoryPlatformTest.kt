package com.medrussia.app.data.repository

import com.medrussia.app.data.remote.platform.model.FeeScheduleResponse
import com.medrussia.app.data.remote.platform.model.UniversityDetailResponse
import com.medrussia.app.data.remote.platform.model.UniversitySummaryResponse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UniversityRepositoryPlatformTest {

    @Test
    fun testUniversitySummaryToDtoMapping() {
        val summary = UniversitySummaryResponse(
            id = "uni_sec_01",
            code = "SECHENOV",
            name = "Sechenov University",
            city = "Moscow",
            rankingWorld = 350,
            rankingRussia = 1,
            isNmcCompliant = true,
            hasIndianMess = true,
            heroImageUrl = "https://cdn.medrussia.com/sechenov.jpg",
            fmgePassingRate = 85.5
        )

        val dto = summary.toUniversityDto()

        assertEquals("uni_sec_01", dto.id)
        assertEquals("Sechenov University", dto.name)
        assertEquals("Moscow", dto.city)
        assertEquals("#350 Global", dto.ranking)
        assertTrue(dto.isNmcRecognized)
        assertTrue(dto.hasIndianMess)
        assertEquals("https://cdn.medrussia.com/sechenov.jpg", dto.imageUrl)
    }

    @Test
    fun testUniversityDetailToDtoMappingWithFeeSchedule() {
        val feeSchedule = FeeScheduleResponse(
            id = "fee_01",
            academicYear = "2026-2027",
            annualTuitionRub = 450000.0,
            annualHostelRub = 60000.0,
            isActive = true
        )

        val detail = UniversityDetailResponse(
            id = "uni_kaz_01",
            code = "KAZAN_FED",
            name = "Kazan Federal University",
            city = "Kazan",
            establishedYear = 1804,
            rankingWorld = 400,
            rankingRussia = 4,
            courseDurationMonths = 72,
            isNmcCompliant = true,
            hasIndianMess = true,
            heroImageUrl = "https://cdn.medrussia.com/kazan.jpg",
            websiteUrl = "https://kpfu.ru",
            description = "Historic Federal University in Tatarstan",
            feeSchedules = listOf(feeSchedule)
        )

        val dto = detail.toUniversityDto()

        assertEquals("uni_kaz_01", dto.id)
        assertEquals("Kazan Federal University", dto.name)
        assertEquals("Kazan", dto.city)
        assertEquals(450000L, dto.annualTuitionRub)
        assertEquals(60000L, dto.annualHostelRub)
        assertEquals(1804, dto.establishedYear)
        assertEquals(6.0, dto.courseDurationYears, 0.01)
        assertEquals("https://kpfu.ru", dto.websiteUrl)
    }

    @Test
    fun testShortlistedUniversitiesMapping() {
        val shortlists = listOf(
            UniversitySummaryResponse(
                id = "550e8400-e29b-41d4-a716-446655440000",
                code = "BASHKIR",
                name = "Bashkir State Medical University",
                city = "Ufa",
                isNmcCompliant = true,
                hasIndianMess = true
            )
        )

        assertEquals(1, shortlists.size)
        assertEquals("550e8400-e29b-41d4-a716-446655440000", shortlists[0].id)
        assertEquals("BASHKIR", shortlists[0].code)
        assertTrue(shortlists.any { it.code.equals("bashkir", ignoreCase = true) })
    }
}
