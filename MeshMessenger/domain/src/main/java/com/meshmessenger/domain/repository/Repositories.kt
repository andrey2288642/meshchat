package com.meshmessenger.domain.repository

import com.meshmessenger.domain.model.*
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for authentication operations
 */
interface AuthRepository {
    
    /**
     * Current user flow
     */
    val currentUser: Flow<User?>
    
    /**
     * Check if user is authenticated
     */
    fun isAuthenticated(): Boolean
    
    /**
     * Register new user with email and password
     */
    suspend fun register(email: String, password: String, displayName: String?): Result<User>
    
    /**
     * Login with email and password
     */
    suspend fun login(email: String, password: String): Result<User>
    
    /**
     * Logout current user
     */
    suspend fun logout(): Result<Unit>
    
    /**
     * Send password reset email
     */
    suspend fun sendPasswordResetEmail(email: String): Result<Unit>
    
    /**
     * Update user profile
     */
    suspend fun updateProfile(displayName: String?, avatarUrl: String?): Result<User>
    
    /**
     * Delete account permanently
     */
    suspend fun deleteAccount(): Result<Unit>
    
    /**
     * Refresh current user data
     */
    suspend fun refreshUser(): Result<User>
}

/**
 * Repository interface for contacts management
 */
interface ContactRepository {
    
    /**
     * Get all contacts as Flow
     */
    fun getContacts(): Flow<List<Contact>>
    
    /**
     * Search contacts by email or display name
     */
    suspend fun searchContacts(query: String): List<Contact>
    
    /**
     * Add contact by email
     */
    suspend fun addContactByEmail(email: String): Result<Contact>
    
    /**
     * Remove contact
     */
    suspend fun removeContact(userId: String): Result<Unit>
    
    /**
     * Block contact
     */
    suspend fun blockContact(userId: String): Result<Unit>
    
    /**
     * Unblock contact
     */
    suspend fun unblockContact(userId: String): Result<Unit>
    
    /**
     * Search users on server by email
     */
    suspend fun searchUsersByEmail(email: String): List<User>
    
    /**
     * Import contacts from phone address book
     */
    suspend fun importPhoneContacts(): Result<List<Contact>>
}

/**
 * Repository interface for chat operations
 */
interface ChatRepository {
    
    /**
     * Get all chats as Flow
     */
    fun getChats(): Flow<List<Chat>>
    
    /**
     * Get single chat by ID
     */
    fun getChat(chatId: String): Flow<Chat?>
    
    /**
     * Get messages for a chat as Flow
     */
    fun getMessages(chatId: String, limit: Int = 50): Flow<List<Message>>
    
    /**
     * Send text message
     */
    suspend fun sendMessage(
        chatId: String,
        content: String,
        type: MessageType = MessageType.TEXT
    ): Result<Message>
    
    /**
     * Send file message (image, video, etc.)
     */
    suspend fun sendFileMessage(
        chatId: String,
        filePath: String,
        mimeType: String,
        fileName: String
    ): Result<Message>
    
    /**
     * Delete message
     */
    suspend fun deleteMessage(messageId: String): Result<Unit>
    
    /**
     * Mark message as read
     */
    suspend fun markAsRead(messageId: String): Result<Unit>
    
    /**
     * Mark all messages in chat as read
     */
    suspend fun markChatAsRead(chatId: String): Result<Unit>
    
    /**
     * Create direct chat with user
     */
    suspend fun createDirectChat(userId: String): Result<Chat>
    
    /**
     * Create group chat
     */
    suspend fun createGroupChat(
        name: String,
        participantIds: List<String>,
        description: String? = null
    ): Result<Chat>
    
    /**
     * Update chat info
     */
    suspend fun updateChat(chatId: String, name: String?, avatarUrl: String?): Result<Chat>
    
    /**
     * Delete chat
     */
    suspend fun deleteChat(chatId: String): Result<Unit>
    
    /**
     * Mute/unmute chat
     */
    suspend fun toggleMute(chatId: String, muted: Boolean): Result<Unit>
    
    /**
     * Pin/unpin chat
     */
    suspend fun togglePin(chatId: String, pinned: Boolean): Result<Unit>
    
    /**
     * Get pending messages waiting for sync
     */
    fun getPendingMessages(): Flow<List<Message>>
    
    /**
     * Sync pending messages to server when online
     */
    suspend fun syncPendingMessages(): Result<Int>
}

/**
 * Repository interface for mesh network operations
 */
interface MeshRepository {
    
    /**
     * Current mesh state flow
     */
    val meshState: Flow<MeshState>
    
    /**
     * Discovered devices flow
     */
    val discoveredDevices: Flow<List<MeshDevice>>
    
    /**
     * Start mesh network (advertising)
     */
    suspend fun startMesh(): Result<Unit>
    
    /**
     * Stop mesh network
     */
    suspend fun stopMesh(): Result<Unit>
    
    /**
     * Start scanning for devices
     */
    suspend fun startScanning(): Result<Unit>
    
    /**
     * Stop scanning
     */
    suspend fun stopScanning(): Result<Unit>
    
    /**
     * Connect to device
     */
    suspend fun connectToDevice(deviceId: String): Result<Unit>
    
    /**
     * Disconnect from device
     */
    suspend fun disconnectFromDevice(deviceId: String): Result<Unit>
    
    /**
     * Send message via mesh
     */
    suspend fun sendMessageViaMesh(
        deviceId: String,
        message: Message
    ): Result<Unit>
    
    /**
     * Send file via mesh
     */
    suspend fun sendFileViaMesh(
        deviceId: String,
        filePath: String,
        fileName: String,
        mimeType: String
    ): Result<String> // Returns transfer ID
    
    /**
     * Get transfer progress
     */
    fun getTransferProgress(transferId: String): Flow<FileTransfer>
    
    /**
     * Cancel transfer
     */
    suspend fun cancelTransfer(transferId: String): Result<Unit>
    
    /**
     * Check if internet is available
     */
    fun isInternetAvailable(): Boolean
    
    /**
     * Get current network mode
     */
    fun getCurrentNetworkMode(): NetworkMode
}

/**
 * Mesh network state
 */
sealed class MeshState {
    object Idle : MeshState()
    object Starting : MeshState()
    object Active : MeshState()
    object Scanning : MeshState()
    object Stopping : MeshState()
    data class Error(val message: String) : MeshState()
}

/**
 * Repository interface for cryptography operations
 */
interface CryptoRepository {
    
    /**
     * Generate Signal Protocol key bundle
     */
    suspend fun generateKeyBundle(): Result<KeyBundle>
    
    /**
     * Get local public identity key
     */
    fun getLocalIdentityKey(): String
    
    /**
     * Process pre-key bundle from another user
     */
    suspend fun processPreKeyBundle(
        recipientId: String,
        preKeyBundle: PreKeyBundle
    ): Result<Unit>
    
    /**
     * Encrypt message for recipient
     */
    suspend fun encryptMessage(
        recipientId: String,
        plaintext: String
    ): Result<String>
    
    /**
     * Decrypt message from sender
     */
    suspend fun decryptMessage(
        senderId: String,
        ciphertext: String
    ): Result<String>
    
    /**
     * Encrypt file
     */
    suspend fun encryptFile(
        inputPath: String,
        outputPath: String
    ): Result<EncryptionMetadata>
    
    /**
     * Decrypt file
     */
    suspend fun decryptFile(
        inputPath: String,
        outputPath: String,
        metadata: EncryptionMetadata
    ): Result<Unit>
    
    /**
     * Verify session fingerprint
     */
    suspend fun verifyFingerprint(
        recipientId: String,
        fingerprint: String
    ): Result<Boolean>
    
    /**
     * Get session fingerprint for UI verification
     */
    suspend fun getSessionFingerprint(recipientId: String): Result<String>
}

/**
 * Signal Protocol key bundle
 */
data class KeyBundle(
    val identityKey: String,
    val signedPreKey: String,
    val signedPreKeySignature: String,
    val oneTimePreKeys: List<String>
)

/**
 * Pre-key bundle received from server
 */
data class PreKeyBundle(
    val registrationId: Int,
    val deviceId: Int,
    val signedPreKeyId: Int,
    val signedPreKey: String,
    val signedPreKeySignature: String,
    val preKeyId: Int?,
    val preKey: String?
)

/**
 * Encryption metadata for files
 */
data class EncryptionMetadata(
    val algorithm: String,
    val key: String, // Encrypted with Signal session
    val iv: String,
    val authTag: String,
    val originalHash: String
)
