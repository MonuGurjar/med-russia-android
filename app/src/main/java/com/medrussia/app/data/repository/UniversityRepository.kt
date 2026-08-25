package com.medrussia.app.data.repository

import com.medrussia.app.data.model.UniversityDto
import com.medrussia.app.data.remote.SupabaseClientProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * University Repository for fetching verified Russian Medical Universities
 * with fees, rankings, and filters via Supabase PostgREST.
 */
class UniversityRepository {

    private val postgrest = SupabaseClientProvider.postgrest

    suspend fun getUniversities(): Result<List<UniversityDto>> = withContext(Dispatchers.IO) {
        try {
            val list = postgrest["universities"]
                .select()
                .decodeList<UniversityDto>()
            Result.success(list)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getUniversityById(id: String): Result<UniversityDto> = withContext(Dispatchers.IO) {
        try {
            val uni = postgrest["universities"]
                .select {
                    filter {
                        eq("id", id)
                    }
                }
                .decodeSingle<UniversityDto>()
            Result.success(uni)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
