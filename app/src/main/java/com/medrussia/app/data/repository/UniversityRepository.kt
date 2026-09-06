package com.medrussia.app.data.repository

import com.medrussia.app.data.model.UniversityDto
import com.medrussia.app.data.remote.platform.model.UniversityDetailResponse
import com.medrussia.app.data.remote.platform.model.UniversitySummaryResponse
import com.medrussia.app.data.remote.platform.repository.PlatformUniversityRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Authoritative University Repository for fetching verified Russian Medical Universities
 * with fees, rankings, and filters via MedRussia Platform API.
 */
class UniversityRepository(
    private val platformUniRepo: PlatformUniversityRepository = PlatformUniversityRepository()
) {

    suspend fun getUniversities(
        query: String? = null,
        city: String? = null
    ): Result<List<UniversityDto>> = withContext(Dispatchers.IO) {
        try {
            val result = platformUniRepo.getUniversities(
                page = 1,
                pageSize = 100,
                query = query,
                city = city
            )
            if (result.isSuccess) {
                val paginated = result.getOrThrow()
                val dtoList = paginated.items.map { it.toUniversityDto() }
                Result.success(dtoList)
            } else {
                Result.failure(result.exceptionOrNull() ?: Exception("Failed to fetch universities from Platform"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getUniversityById(id: String): Result<UniversityDto> = withContext(Dispatchers.IO) {
        try {
            val result = platformUniRepo.getUniversityById(id)
            if (result.isSuccess) {
                val detail = result.getOrThrow()
                Result.success(detail.toUniversityDto())
            } else {
                Result.failure(result.exceptionOrNull() ?: Exception("University not found"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getUniversityDetail(id: String): Result<UniversityDetailResponse> = withContext(Dispatchers.IO) {
        platformUniRepo.getUniversityById(id)
    }

    suspend fun getShortlistedUniversities(): Result<List<UniversitySummaryResponse>> = withContext(Dispatchers.IO) {
        platformUniRepo.getShortlistedUniversities()
    }

    suspend fun addShortlist(universityId: String): Result<Unit> = withContext(Dispatchers.IO) {
        val res = platformUniRepo.addShortlist(universityId)
        if (res.isSuccess) Result.success(Unit) else Result.failure(res.exceptionOrNull() ?: Exception("Failed to add shortlist"))
    }

    suspend fun removeShortlist(universityId: String): Result<Unit> = withContext(Dispatchers.IO) {
        val res = platformUniRepo.removeShortlist(universityId)
        if (res.isSuccess) Result.success(Unit) else Result.failure(res.exceptionOrNull() ?: Exception("Failed to remove shortlist"))
    }
}

fun UniversitySummaryResponse.toUniversityDto(): UniversityDto = UniversityDto(
    id = this.id,
    code = this.code,
    name = this.name,
    city = this.city,
    annualTuitionRub = 0L,
    annualHostelRub = 0L,
    ranking = this.rankingWorld?.let { "#$it Global" } ?: this.rankingRussia?.let { "#$it in Russia" },
    imageUrl = this.heroImageUrl,
    isNmcRecognized = this.isNmcCompliant,
    hasIndianMess = this.hasIndianMess
)

fun UniversityDetailResponse.toUniversityDto(): UniversityDto {
    val activeFee = feeSchedules?.firstOrNull { it.isActive == true } ?: feeSchedules?.firstOrNull()
    return UniversityDto(
        id = this.id,
        code = this.code,
        name = this.name,
        city = this.city,
        annualTuitionRub = activeFee?.annualTuitionRub?.toLong() ?: 0L,
        annualHostelRub = activeFee?.annualHostelRub?.toLong() ?: 0L,
        ranking = this.rankingWorld?.let { "#$it Global" } ?: this.rankingRussia?.let { "#$it in Russia" },
        imageUrl = this.heroImageUrl,
        isNmcRecognized = this.isNmcCompliant,
        hasIndianMess = this.hasIndianMess,
        establishedYear = this.establishedYear,
        courseDurationYears = (this.courseDurationMonths / 12.0).takeIf { it > 0 } ?: 6.0,
        description = this.description,
        websiteUrl = this.websiteUrl
    )
}
