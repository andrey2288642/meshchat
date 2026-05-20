package com.meshmessenger.data.local

import androidx.room.*
import com.meshmessenger.domain.model.DeliveryStatus
import com.meshmessenger.domain.model.MessageType
import com.meshmessenger.domain.model.NetworkMode
import kotlinx.datetime.Instant

/**
 * Room Entity for Message storage
 * Stores encrypted messages locally with SQLCipher encryption
 */
@Entity(
    tableName = "messages",
    indices = [
        Index(value = ["chatId"], name = "idx_messages_chat_id"),
        Index(value = ["senderId"], name = "idx_messages_sender_id"),
        Index(value = ["status"], name = "idx_messages_status"),
        Index(value = ["timestamp"], name = "idx_messages_timestamp")
    ],
    foreignKeys = [
        ForeignKey(
            entity = ChatEntity::class,
            parentColumns = ["id"],
            childColumns = ["chatId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class MessageEntity(
    @PrimaryKey val id: String,
    val chatId: String,
    val senderId: String,
    val content: String, // Encrypted content
    val type: MessageType,
    val status: DeliveryStatus,
    val networkMode: NetworkMode,
    val timestamp: Long, // Milliseconds since epoch
    val deliveredAt: Long?,
    val readAt: Long?,
    val metadataJson: String?, // JSON serialized MessageMetadata
    val isEncrypted: Boolean = true,
    val vectorClockJson: String? // JSON serialized vector clock for CRDT
) {
    fun toInstantTimestamp(): Instant = Instant.fromEpochMilliseconds(timestamp)
    
    fun toInstantDelivered(): Instant? = deliveredAt?.let { Instant.fromEpochMilliseconds(it) }
    
    fun toInstantRead(): Instant? = readAt?.let { Instant.fromEpochMilliseconds(it) }
}

/**
 * Room Entity for Chat storage
 */
@Entity(
    tableName = "chats",
    indices = [
        Index(value = ["lastMessageTime"], name = "idx_chats_last_time")
    ]
)
data class ChatEntity(
    @PrimaryKey val id: String,
    val type: String, // ChatType enum ordinal or name
    val name: String?,
    val avatarUrl: String?,
    val participantsJson: String, // JSON array of user IDs
    val lastMessageId: String?,
    val lastMessageTime: Long?,
    val unreadCount: Int = 0,
    val isMuted: Boolean = false,
    val isPinned: Boolean = false,
    val encryptionSessionId: String?
)

/**
 * Room Entity for Contact storage
 */
@Entity(
    tableName = "contacts",
    indices = [
        Index(value = ["email"], name = "idx_contacts_email"),
        Index(value = ["userId"], name = "idx_contacts_user_id")
    ]
)
data class ContactEntity(
    @PrimaryKey val userId: String,
    val email: String,
    val displayName: String?,
    val avatarUrl: String?,
    val publicKey: String,
    val addedAt: Long,
    val isBlocked: Boolean = false,
    val isFavorite: Boolean = false
)

/**
 * Room Entity for File Transfer tracking
 */
@Entity(
    tableName = "file_transfers",
    indices = [
        Index(value = ["messageId"], name = "idx_transfers_message"),
        Index(value = ["status"], name = "idx_transfers_status")
    ]
)
data class FileTransferEntity(
    @PrimaryKey val id: String,
    val messageId: String,
    val fromUserId: String,
    val toUserId: String,
    val fileName: String,
    val fileSize: Long,
    val mimeType: String,
    val progress: Int,
    val status: String, // TransferStatus enum name
    val localPath: String?,
    val remoteDeviceId: String?,
    val createdAt: Long,
    val completedAt: Long?
)

/**
 * DAO interface for Message operations
 */
@Dao
interface MessageDao {
    
    @Query("SELECT * FROM messages WHERE chatId = :chatId ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getMessages(chatId: String, limit: Int = 50): List<MessageEntity>
    
    @Query("SELECT * FROM messages WHERE chatId = :chatId ORDER BY timestamp DESC")
    fun getMessagesFlow(chatId: String, limit: Int = 50): androidx.lifecycle.LiveData<List<MessageEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessages(messages: List<MessageEntity>)
    
    @Update
    suspend fun updateMessage(message: MessageEntity)
    
    @Delete
    suspend fun deleteMessage(message: MessageEntity)
    
    @Query("DELETE FROM messages WHERE id = :messageId")
    suspend fun deleteMessageById(messageId: String)
    
    @Query("SELECT * FROM messages WHERE status = :status")
    suspend fun getMessagesByStatus(status: DeliveryStatus): List<MessageEntity>
    
    @Query("SELECT * FROM messages WHERE status IN (:statuses)")
    fun getPendingMessagesFlow(statuses: List<DeliveryStatus>): androidx.lifecycle.LiveData<List<MessageEntity>>
    
    @Query("UPDATE messages SET status = :newStatus, deliveredAt = :deliveredAt WHERE id = :messageId")
    suspend fun updateMessageStatus(messageId: String, newStatus: DeliveryStatus, deliveredAt: Long?)
    
    @Query("UPDATE messages SET status = 'READ', readAt = :readAt WHERE id = :messageId")
    suspend fun markAsRead(messageId: String, readAt: Long)
    
    @Query("UPDATE messages SET status = 'READ', readAt = :readAt WHERE chatId = :chatId AND status != 'READ'")
    suspend fun markChatAsRead(chatId: String, readAt: Long)
    
    @Query("SELECT COUNT(*) FROM messages WHERE chatId = :chatId AND status != 'READ' AND senderId != :currentUserId")
    suspend fun getUnreadCount(chatId: String, currentUserId: String): Int
    
    @Query("DELETE FROM messages WHERE chatId = :chatId")
    suspend fun deleteAllMessagesForChat(chatId: String)
}

/**
 * DAO interface for Chat operations
 */
@Dao
interface ChatDao {
    
    @Query("SELECT * FROM chats ORDER BY isPinned DESC, lastMessageTime DESC")
    fun getChatsFlow(): androidx.lifecycle.LiveData<List<ChatEntity>>
    
    @Query("SELECT * FROM chats WHERE id = :chatId")
    suspend fun getChatById(chatId: String): ChatEntity?
    
    @Query("SELECT * FROM chats WHERE id = :chatId")
    fun getChatByIdFlow(chatId: String): androidx.lifecycle.LiveData<ChatEntity?>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChat(chat: ChatEntity)
    
    @Update
    suspend fun updateChat(chat: ChatEntity)
    
    @Delete
    suspend fun deleteChat(chat: ChatEntity)
    
    @Query("DELETE FROM chats WHERE id = :chatId")
    suspend fun deleteChatById(chatId: String)
    
    @Query("UPDATE chats SET unreadCount = :count WHERE id = :chatId")
    suspend fun updateUnreadCount(chatId: String, count: Int)
    
    @Query("UPDATE chats SET isMuted = :muted WHERE id = :chatId")
    suspend fun toggleMute(chatId: String, muted: Boolean)
    
    @Query("UPDATE chats SET isPinned = :pinned WHERE id = :chatId")
    suspend fun togglePin(chatId: String, pinned: Boolean)
    
    @Query("UPDATE chats SET lastMessageId = :lastMessageId, lastMessageTime = :lastMessageTime WHERE id = :chatId")
    suspend fun updateLastMessage(chatId: String, lastMessageId: String?, lastMessageTime: Long?)
    
    @Query("SELECT * FROM chats WHERE participantsJson LIKE '%' || :userId || '%'")
    suspend fun getChatsWithParticipant(userId: String): List<ChatEntity>
}

/**
 * DAO interface for Contact operations
 */
@Dao
interface ContactDao {
    
    @Query("SELECT * FROM contacts ORDER BY displayName COLLATE NOCASE ASC")
    fun getContactsFlow(): androidx.lifecycle.LiveData<List<ContactEntity>>
    
    @Query("SELECT * FROM contacts WHERE email LIKE :query OR displayName LIKE :query")
    suspend fun searchContacts(query: String): List<ContactEntity>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContact(contact: ContactEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContacts(contacts: List<ContactEntity>)
    
    @Update
    suspend fun updateContact(contact: ContactEntity)
    
    @Delete
    suspend fun deleteContact(contact: ContactEntity)
    
    @Query("DELETE FROM contacts WHERE userId = :userId")
    suspend fun deleteContactById(userId: String)
    
    @Query("UPDATE contacts SET isBlocked = :blocked WHERE userId = :userId")
    suspend fun toggleBlock(userId: String, blocked: Boolean)
    
    @Query("UPDATE contacts SET isFavorite = :favorite WHERE userId = :userId")
    suspend fun toggleFavorite(userId: String, favorite: Boolean)
    
    @Query("SELECT * FROM contacts WHERE userId = :userId")
    suspend fun getContactById(userId: String): ContactEntity?
    
    @Query("SELECT * FROM contacts WHERE email = :email")
    suspend fun getContactByEmail(email: String): ContactEntity?
    
    @Query("SELECT * FROM contacts WHERE isBlocked = 1")
    suspend fun getBlockedContacts(): List<ContactEntity>
}

/**
 * DAO interface for File Transfer operations
 */
@Dao
interface FileTransferDao {
    
    @Query("SELECT * FROM file_transfers ORDER BY createdAt DESC")
    fun getTransfersFlow(): androidx.lifecycle.LiveData<List<FileTransferEntity>>
    
    @Query("SELECT * FROM file_transfers WHERE id = :transferId")
    suspend fun getTransferById(transferId: String): FileTransferEntity?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransfer(transfer: FileTransferEntity)
    
    @Update
    suspend fun updateTransfer(transfer: FileTransferEntity)
    
    @Delete
    suspend fun deleteTransfer(transfer: FileTransferEntity)
    
    @Query("UPDATE file_transfers SET progress = :progress WHERE id = :transferId")
    suspend fun updateProgress(transferId: String, progress: Int)
    
    @Query("UPDATE file_transfers SET status = :status, completedAt = :completedAt WHERE id = :transferId")
    suspend fun updateStatus(transferId: String, status: String, completedAt: Long?)
}

/**
 * Main database class for MeshMessenger
 * Uses SQLCipher for encryption at rest
 */
@Database(
    entities = [
        MessageEntity::class,
        ChatEntity::class,
        ContactEntity::class,
        FileTransferEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class MeshDatabase : RoomDatabase() {
    
    abstract fun messageDao(): MessageDao
    abstract fun chatDao(): ChatDao
    abstract fun contactDao(): ContactDao
    abstract fun fileTransferDao(): FileTransferDao
    
    companion object {
        const val DATABASE_NAME = "meshmessenger.db"
    }
}

/**
 * Type converters for Room
 */
class Converters {
    
    @TypeConverter
    fun fromMessageType(value: MessageType): String = value.name
    
    @TypeConverter
    fun toMessageType(value: String): MessageType = MessageType.valueOf(value)
    
    @TypeConverter
    fun fromDeliveryStatus(value: DeliveryStatus): String = value.name
    
    @TypeConverter
    fun toDeliveryStatus(value: String): DeliveryStatus = DeliveryStatus.valueOf(value)
    
    @TypeConverter
    fun fromNetworkMode(value: NetworkMode): String = value.name
    
    @TypeConverter
    fun toNetworkMode(value: String): NetworkMode = NetworkMode.valueOf(value)
    
    @TypeConverter
    fun fromInstant(instant: Instant): Long = instant.toEpochMilliseconds()
    
    @TypeConverter
    fun toInstant(value: Long): Instant = Instant.fromEpochMilliseconds(value)
}
