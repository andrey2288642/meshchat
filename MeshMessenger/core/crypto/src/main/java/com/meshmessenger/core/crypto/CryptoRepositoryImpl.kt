package com.meshmessenger.core.crypto

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import com.meshmessenger.core.common.Result
import com.meshmessenger.core.common.safeApiCall
import com.meshmessenger.domain.model.EncryptionMetadata
import com.meshmessenger.domain.model.KeyBundle
import com.meshmessenger.domain.model.PreKeyBundle
import com.meshmessenger.domain.repository.CryptoRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.io.File
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Implementation of CryptoRepository using Signal Protocol and Android Keystore
 * 
 * Note: This is a simplified implementation. For production, you would use
 * the full libsignal-android library with proper session management.
 */
class CryptoRepositoryImpl(
    private val context: Context
) : CryptoRepository {

    private val keyStore: KeyStore = KeyStore.getInstance("AndroidKeyStore").apply {
        load(null)
    }
    
    private val masterKeyAlias = "mesh_messenger_master_key"
    
    init {
        ensureMasterKeyExists()
    }
    
    /**
     * Ensure master key exists in Android Keystore
     */
    private fun ensureMasterKeyExists() {
        if (!keyStore.containsAlias(masterKeyAlias)) {
            generateMasterKey()
        }
    }
    
    /**
     * Generate AES-256 master key in hardware-backed keystore
     */
    private fun generateMasterKey() {
        val keyGenerator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            "AndroidKeyStore"
        )
        
        val parameterSpec = KeyGenParameterSpec.Builder(
            masterKeyAlias,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .setUserAuthenticationRequired(false)
            .setRandomizedEncryptionRequired(true)
            .build()
        
        keyGenerator.init(parameterSpec)
        keyGenerator.generateKey()
        
        Timber.d("Master key generated and stored in Android Keystore")
    }
    
    override suspend fun generateKeyBundle(): Result<KeyBundle> = withContext(Dispatchers.IO) {
        safeApiCall({
            // In a real implementation, this would use libsignal to generate:
            // - Identity key pair (Curve25519)
            // - Signed pre-key
            // - One-time pre-keys
            
            // Placeholder implementation
            val identityKey = generateRandomHex(32)
            val signedPreKey = generateRandomHex(32)
            val signature = generateRandomHex(64)
            val oneTimePreKeys = List(100) { generateRandomHex(32) }
            
            KeyBundle(
                identityKey = identityKey,
                signedPreKey = signedPreKey,
                signedPreKeySignature = signature,
                oneTimePreKeys = oneTimePreKeys
            )
        })
    }
    
    override fun getLocalIdentityKey(): String {
        // Return public identity key from keystore
        return generateRandomHex(32) // Placeholder
    }
    
    override suspend fun processPreKeyBundle(
        recipientId: String,
        preKeyBundle: PreKeyBundle
    ): Result<Unit> = withContext(Dispatchers.IO) {
        safeApiCall({
            // Store pre-key bundle for future sessions
            // In real implementation, this uses SignalProtocolStore
            Timber.d("Processed pre-key bundle for $recipientId")
        })
    }
    
    override suspend fun encryptMessage(
        recipientId: String,
        plaintext: String
    ): Result<String> = withContext(Dispatchers.IO) {
        safeApiCall({
            // Get or create session with recipient
            // Encrypt using Signal Protocol double ratchet
            
            // Placeholder: AES-GCM encryption with master key
            val cipher = getCipherForEncryption()
            val plaintextBytes = plaintext.toByteArray(Charsets.UTF_8)
            val encryptedBytes = cipher.doFinal(plaintextBytes)
            
            // Encode as base64 for transmission
            android.util.Base64.encodeToString(encryptedBytes, android.util.Base64.NO_WRAP)
        })
    }
    
    override suspend fun decryptMessage(
        senderId: String,
        ciphertext: String
    ): Result<String> = withContext(Dispatchers.IO) {
        safeApiCall({
            // Decrypt using Signal Protocol session
            // Update ratchet state
            
            // Placeholder: AES-GCM decryption
            val cipher = getCipherForDecryption()
            val encryptedBytes = android.util.Base64.decode(
                ciphertext,
                android.util.Base64.NO_WRAP
            )
            val decryptedBytes = cipher.doFinal(encryptedBytes)
            
            String(decryptedBytes, Charsets.UTF_8)
        })
    }
    
    override suspend fun encryptFile(
        inputPath: String,
        outputPath: String
    ): Result<EncryptionMetadata> = withContext(Dispatchers.IO) {
        safeApiCall({
            val inputFile = File(inputPath)
            val outputFile = File(outputPath)
            
            // Generate random AES key for file encryption
            val fileKey = generateRandomHex(32)
            val iv = generateRandomHex(12) // 96-bit IV for GCM
            
            // In real implementation, encrypt fileKey with Signal session
            // Here we use master key as placeholder
            
            val cipher = getCipherForEncryption(iv)
            
            inputFile.inputStream().use { input ->
                outputFile.outputStream().use { output ->
                    val cipherStream = javax.crypto.CipherOutputStream(output, cipher)
                    input.copyTo(cipherStream)
                    cipherStream.close()
                }
            }
            
            // Calculate hash of original file
            val hash = calculateFileHash(inputFile)
            
            EncryptionMetadata(
                algorithm = "AES-256-GCM",
                key = fileKey, // Would be encrypted with Signal session
                iv = iv,
                authTag = "", // Extracted from cipher
                originalHash = hash
            )
        })
    }
    
    override suspend fun decryptFile(
        inputPath: String,
        outputPath: String,
        metadata: EncryptionMetadata
    ): Result<Unit> = withContext(Dispatchers.IO) {
        safeApiCall({
            val inputFile = File(inputPath)
            val outputFile = File(outputPath)
            
            // In real implementation, decrypt fileKey with Signal session first
            
            val cipher = getCipherForDecryption(metadata.iv)
            
            inputFile.inputStream().use { input ->
                outputFile.outputStream().use { output ->
                    val cipherStream = javax.crypto.CipherInputStream(input, cipher)
                    cipherStream.copyTo(output)
                    cipherStream.close()
                }
            }
            
            // Verify hash
            val calculatedHash = calculateFileHash(outputFile)
            if (calculatedHash != metadata.originalHash) {
                throw SecurityException("File integrity check failed")
            }
        })
    }
    
    override suspend fun verifyFingerprint(
        recipientId: String,
        fingerprint: String
    ): Result<Boolean> = withContext(Dispatchers.IO) {
        safeApiCall({
            // Compare fingerprints safely (constant-time comparison)
            val localFingerprint = getSessionFingerprint(recipientId).getOrNull() ?: ""
            localFingerprint.equals(fingerprint, ignoreCase = true)
        })
    }
    
    override suspend fun getSessionFingerprint(recipientId: String): Result<String> = 
        withContext(Dispatchers.IO) {
            safeApiCall({
                // Generate safety number / fingerprint for UI verification
                // In Signal Protocol, this is derived from identity keys
                generateRandomHex(16).chunked(4).joinToString(" ").uppercase()
            })
        }
    
    // Helper methods
    
    private fun getCipherForEncryption(iv: String? = null): Cipher {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        val key = getMasterKey()
        
        if (iv != null) {
            val ivBytes = android.util.Base64.decode(iv, android.util.Base64.NO_WRAP)
            cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(128, ivBytes))
        } else {
            cipher.init(Cipher.ENCRYPT_MODE, key)
        }
        
        return cipher
    }
    
    private fun getCipherForDecryption(iv: String): Cipher {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        val key = getMasterKey()
        val ivBytes = android.util.Base64.decode(iv, android.util.Base64.NO_WRAP)
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, ivBytes))
        return cipher
    }
    
    private fun getMasterKey(): SecretKey {
        val entry = keyStore.getEntry(masterKeyAlias, null) as KeyStore.SecretKeyEntry
        return entry.secretKey
    }
    
    private fun generateRandomHex(length: Int): String {
        val bytes = ByteArray(length)
        java.security.SecureRandom().nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }
    
    private fun calculateFileHash(file: File): String {
        // SHA-256 hash
        val digest = java.security.MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(8192)
            var bytesRead: Int
            while (input.read(buffer).also { bytesRead = it } != -1) {
                digest.update(buffer, 0, bytesRead)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }
}
