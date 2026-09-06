package com.medrussia.app.data.repository

import com.medrussia.app.data.model.ChatMessageDto
import com.medrussia.app.data.remote.platform.model.ChatMessageCreateDto
import com.medrussia.app.data.remote.platform.model.ChatMessageResponse
import com.medrussia.app.data.remote.platform.model.CreateThreadDto
import com.medrussia.app.data.remote.platform.repository.PlatformChatRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Chat Repository handling 1-on-1 counselor and student messaging backed by MedRussia Platform API.
 */
class ChatRepository(
    private val platformChatRepo: PlatformChatRepository = PlatformChatRepository()
) {

    @Volatile
    private var cachedThreadId: String? = null

    suspend fun getOrCreateThread(): Result<String> = withContext(Dispatchers.IO) {
        if (!cachedThreadId.isNullOrBlank()) {
            return@withContext Result.success(cachedThreadId!!)
        }

        try {
            val threadsRes = platformChatRepo.getMyThreads()
            if (threadsRes.isSuccess && threadsRes.getOrThrow().isNotEmpty()) {
                val threadId = threadsRes.getOrThrow().first().id
                cachedThreadId = threadId
                return@withContext Result.success(threadId)
            }

            val newThreadRes = platformChatRepo.createThread(CreateThreadDto(subject = "Admissions Counseling"))
            if (newThreadRes.isSuccess) {
                val threadId = newThreadRes.getOrThrow().id
                cachedThreadId = threadId
                Result.success(threadId)
            } else {
                Result.failure(newThreadRes.exceptionOrNull() ?: Exception("Failed to initialize chat thread"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getMessageHistory(userId: String): Result<List<ChatMessageDto>> = withContext(Dispatchers.IO) {
        try {
            val threadIdRes = getOrCreateThread()
            if (threadIdRes.isFailure) {
                return@withContext Result.success(emptyList())
            }

            val threadId = threadIdRes.getOrThrow()
            val messagesRes = platformChatRepo.getThreadMessages(threadId, page = 1, pageSize = 50)
            if (messagesRes.isSuccess) {
                val dtos = messagesRes.getOrThrow().items.map { it.toChatMessageDto(userId) }
                Result.success(dtos)
            } else {
                Result.success(emptyList())
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun sendMessage(message: ChatMessageDto): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val threadIdRes = getOrCreateThread()
            if (threadIdRes.isFailure) {
                return@withContext Result.failure(threadIdRes.exceptionOrNull() ?: Exception("Thread unavailable"))
            }

            val threadId = threadIdRes.getOrThrow()
            val dto = ChatMessageCreateDto(
                messageText = message.messageText,
                attachments = message.attachmentUrl?.let { listOf(it) }
            )

            val sendRes = platformChatRepo.sendMessage(threadId, dto)
            if (sendRes.isSuccess) {
                Result.success(Unit)
            } else {
                Result.failure(sendRes.exceptionOrNull() ?: Exception("Failed to send message"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

fun ChatMessageResponse.toChatMessageDto(currentUserId: String): ChatMessageDto {
    return ChatMessageDto(
        id = this.id,
        senderId = this.senderId,
        receiverId = if (this.senderId == currentUserId) "counselor" else currentUserId,
        senderName = if (this.senderId == currentUserId) "You" else "Counselor",
        messageText = this.messageText,
        attachmentUrl = this.attachments?.firstOrNull(),
        isRead = this.isRead,
        createdAt = this.createdAt
    )
}
