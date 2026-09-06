package com.medrussia.app.data.remote.platform.repository

import com.medrussia.app.data.remote.platform.PlatformApiClient
import com.medrussia.app.data.remote.platform.model.ChatMessageCreateDto
import com.medrussia.app.data.remote.platform.model.ChatMessageResponse
import com.medrussia.app.data.remote.platform.model.ChatThreadResponse
import com.medrussia.app.data.remote.platform.model.CreateThreadDto
import com.medrussia.app.data.remote.platform.model.MessageResponse
import com.medrussia.app.data.remote.platform.model.PaginatedData
import com.medrussia.app.data.remote.platform.model.ResponseEnvelope
import io.ktor.http.HttpMethod
import kotlinx.serialization.builtins.ListSerializer

/**
 * Dedicated Repository for Realtime Messaging & Chat Threads on MedRussia Platform.
 */
class PlatformChatRepository(
    private val client: PlatformApiClient = PlatformApiClient.getDefault()
) {
    suspend fun getMyThreads(): Result<List<ChatThreadResponse>> {
        return try {
            val response = client.execute(
                method = HttpMethod.Get,
                path = "/api/v1/chats/threads",
                body = null as String?,
                requestSerializer = null,
                responseSerializer = ResponseEnvelope.serializer(
                    ListSerializer(ChatThreadResponse.serializer())
                ),
                requiresAuth = true
            )
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createThread(dto: CreateThreadDto): Result<ChatThreadResponse> {
        return try {
            val response = client.execute(
                method = HttpMethod.Post,
                path = "/api/v1/chats/threads",
                body = dto,
                requestSerializer = CreateThreadDto.serializer(),
                responseSerializer = ResponseEnvelope.serializer(ChatThreadResponse.serializer()),
                requiresAuth = true
            )
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getThreadMessages(
        threadId: String,
        page: Int = 1,
        pageSize: Int = 50
    ): Result<PaginatedData<ChatMessageResponse>> {
        return try {
            val response = client.execute(
                method = HttpMethod.Get,
                path = "/api/v1/chats/threads/$threadId/messages?page=$page&page_size=$pageSize",
                body = null as String?,
                requestSerializer = null,
                responseSerializer = ResponseEnvelope.serializer(
                    PaginatedData.serializer(ChatMessageResponse.serializer())
                ),
                requiresAuth = true
            )
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun sendMessage(threadId: String, dto: ChatMessageCreateDto): Result<ChatMessageResponse> {
        return try {
            val response = client.execute(
                method = HttpMethod.Post,
                path = "/api/v1/chats/threads/$threadId/messages",
                body = dto,
                requestSerializer = ChatMessageCreateDto.serializer(),
                responseSerializer = ResponseEnvelope.serializer(ChatMessageResponse.serializer()),
                requiresAuth = true
            )
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun markThreadRead(threadId: String): Result<MessageResponse> {
        return try {
            val response = client.execute(
                method = HttpMethod.Post,
                path = "/api/v1/chats/threads/$threadId/read",
                body = null as String?,
                requestSerializer = null,
                responseSerializer = ResponseEnvelope.serializer(MessageResponse.serializer()),
                requiresAuth = true
            )
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
