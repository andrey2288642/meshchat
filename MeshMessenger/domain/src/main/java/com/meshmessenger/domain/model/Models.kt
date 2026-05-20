package com.meshmessenger.domain.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.datetime.Instant

/**
 * User model representing a registered user in the system
 */
@Parcelize
data class User(
    val id: String,
    val email: String,
    val displayName: String?,
    val avatarUrl: String?,
    val publicKey: String, // Signal protocol public key
    val createdAt: Instant,
    val lastSeen: Instant?,
    val isOnline: Boolean = false
) : Parcelable

/**
 * Contact model for user's contact list
 */
@Parcelize
data class Contact(
    val userId: String,
    val email: String,
    val displayName: String?,
    val avatarUrl: String?,
    val publicKey: String,
    val addedAt: Instant,
    val isBlocked: Boolean = false,
    val isFavorite: Boolean = false
) : Parcelable

/**
 * Message types
 */
enum class MessageType {
    TEXT,
    IMAGE,
    VIDEO,
    AUDIO,
    FILE,
    SYSTEM
}

/**
 * Message delivery status
 */
enum class DeliveryStatus {
    PENDING,      // Waiting to be sent
    SENDING,      // Currently sending
    SENT,         // Sent to server/mesh
    DELIVERED,    // Delivered to recipient
    READ,         // Read by recipient
    FAILED        // Failed to send
}

/**
 * Network mode for message routing
 */
enum class NetworkMode {
    SERVER,       // Using Firebase/Internet
    MESH,         // Using Nearby Connections
    OFFLINE       // No connection
}

/**
 * Message model - core entity for chat
 */
@Parcelize
data class Message(
    val id: String,
    val chatId: String,
    val senderId: String,
    val content: String, // Encrypted content
    val type: MessageType,
    val status: DeliveryStatus,
    val networkMode: NetworkMode,
    val timestamp: Instant,
    val deliveredAt: Instant?,
    val readAt: Instant?,
    val metadata: MessageMetadata? = null,
    val isEncrypted: Boolean = true,
    val vectorClock: Map<String, Long> = emptyMap() // For CRDT conflict resolution
) : Parcelable

/**
 * Metadata for non-text messages
 */
@Parcelize
data class MessageMetadata(
    val fileName: String?,
    val fileSize: Long?,
    val mimeType: String?,
    val width: Int?,      // For images/videos
    val height: Int?,     // For images/videos
    val duration: Long?,  // For audio/video (ms)
    val thumbnailPath: String?,
    val downloadUrl: String?, // Server URL if uploaded
    val localPath: String?,   // Local file path
    val transferProgress: Int = 0 // 0-100 for mesh transfers
) : Parcelable

/**
 * Chat/Conversation model
 */
@Parcelize
data class Chat(
    val id: String,
    val type: ChatType,
    val name: String?,
    val avatarUrl: String?,
    val participants: List<String>, // User IDs
    val lastMessage: Message?,
    val lastMessageTime: Instant?,
    val unreadCount: Int = 0,
    val isMuted: Boolean = false,
    val isPinned: Boolean = false,
    val encryptionSessionId: String? // Signal session ID
) : Parcelable

/**
 * Chat type
 */
enum class ChatType {
    DIRECT,     // One-to-one
    GROUP,      // Multiple participants
    BROADCAST   // One-to-many (future)
}

/**
 * Group chat details
 */
@Parcelize
data class GroupChat(
    val id: String,
    val name: String,
    val description: String?,
    val avatarUrl: String?,
    val adminId: String,
    val participants: List<GroupParticipant>,
    val createdAt: Instant,
    val createdBy: String
) : Parcelable

/**
 * Group participant with role
 */
@Parcelize
data class GroupParticipant(
    val userId: String,
    val role: GroupRole,
    val joinedAt: Instant
) : Parcelable

/**
 * Group roles
 */
enum class GroupRole {
    ADMIN,
    MEMBER,
    GUEST
}

/**
 * Device in mesh network
 */
@Parcelize
data class MeshDevice(
    val deviceId: String,
    val deviceName: String,
    val userId: String?, // If authenticated
    val publicKey: String?,
    val signalStrength: Int, // RSSI
    val isConnected: Boolean,
    val lastDiscovery: Instant,
    val capabilities: Set<MeshCapability> = emptySet()
) : Parcelable

/**
 * Mesh network capabilities
 */
enum class MeshCapability {
    TEXT_MESSAGE,
    FILE_TRANSFER,
    VOICE_CALL,
    VIDEO_CALL,
    ROUTING // Can relay messages
}

/**
 * File transfer state
 */
@Parcelize
data class FileTransfer(
    val id: String,
    val messageId: String,
    val fromUserId: String,
    val toUserId: String,
    val fileName: String,
    val fileSize: Long,
    val mimeType: String,
    val progress: Int, // 0-100
    val status: TransferStatus,
    val localPath: String?,
    val remoteDeviceId: String?,
    val createdAt: Instant,
    val completedAt: Instant?
) : Parcelable

/**
 * Transfer status
 */
enum class TransferStatus {
    PENDING,
    TRANSFERRING,
    PAUSED,
    COMPLETED,
    FAILED,
    CANCELLED
}

/**
 * Sync state for offline messages
 */
@Parcelize
data class SyncState(
    val lastSyncTime: Instant?,
    val pendingMessages: Int,
    val isSyncing: Boolean,
    val syncError: String?
) : Parcelable
