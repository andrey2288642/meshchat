package com.meshmessenger.domain.usecase

import com.meshmessenger.domain.model.Message
import com.meshmessenger.domain.repository.ChatRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use case to get all chats
 */
class GetAllChats @Inject constructor(
    private val chatRepository: ChatRepository
) {
    operator fun invoke(): Flow<List<com.meshmessenger.domain.model.Chat>> {
        return chatRepository.getChats()
    }
}

/**
 * Use case to get messages for a chat
 */
class GetChatMessages @Inject constructor(
    private val chatRepository: ChatRepository
) {
    operator fun invoke(chatId: String, limit: Int = 50): Flow<List<Message>> {
        return chatRepository.getMessages(chatId, limit)
    }
}

/**
 * Use case to send a text message
 */
class SendMessage @Inject constructor(
    private val chatRepository: ChatRepository
) {
    suspend operator fun invoke(
        chatId: String,
        content: String
    ): Result<Message> {
        // Validate content
        if (content.isBlank()) {
            return Result.failure(IllegalArgumentException("Message content cannot be empty"))
        }
        
        return chatRepository.sendMessage(chatId, content)
    }
}

/**
 * Use case to mark message as read
 */
class MarkMessageAsRead @Inject constructor(
    private val chatRepository: ChatRepository
) {
    suspend operator fun invoke(messageId: String): Result<Unit> {
        return chatRepository.markAsRead(messageId)
    }
}

/**
 * Use case to sync pending messages when online
 */
class SyncPendingMessages @Inject constructor(
    private val chatRepository: ChatRepository
) {
    suspend operator fun invoke(): Result<Int> {
        return chatRepository.syncPendingMessages()
    }
}
