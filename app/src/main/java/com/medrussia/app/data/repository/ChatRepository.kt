package com.medrussia.app.data.repository

import com.medrussia.app.data.model.ChatMessageDto
import com.medrussia.app.data.remote.SupabaseClientProvider
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.postgresChangeFlow
import io.github.jan.supabase.realtime.realtime
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * Chat Repository handling real-time 1-on-1 counselor messaging via Supabase Realtime Channels.
 */
class ChatRepository {

    private val postgrest = SupabaseClientProvider.postgrest
    private val realtime = SupabaseClientProvider.realtime

    suspend fun getMessageHistory(userId: String): Result<List<ChatMessageDto>> = withContext(Dispatchers.IO) {
        try {
            val messages = postgrest["direct_chats"]
                .select {
                    filter {
                        or {
                            eq("sender_id", userId)
                            eq("receiver_id", userId)
                        }
                    }
                }
                .decodeList<ChatMessageDto>()
            Result.success(messages)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun sendMessage(message: ChatMessageDto): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            postgrest["direct_chats"].insert(message)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
