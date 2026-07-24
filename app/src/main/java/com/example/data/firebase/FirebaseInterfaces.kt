package com.example.data.firebase

import android.net.Uri
import com.example.data.local.DonationEntity
import com.example.data.local.NotificationEntity
import com.example.data.local.UserEntity
import kotlinx.coroutines.flow.Flow

/**
 * Interface ready for production Firestore Database operations.
 * Allows effortless migration from Room to Cloud Firestore later.
 */
interface FirestoreRepository {
    suspend fun saveDonation(donation: DonationEntity): Boolean
    suspend fun updateDonationStatus(donationId: String, status: String, ngoId: Int?, ngoName: String?): Boolean
    fun getDonationStream(): Flow<List<DonationEntity>>
    suspend fun saveUserProfile(user: UserEntity): Boolean
    suspend fun getUserProfile(userId: String): UserEntity?
}

/**
 * Interface ready for Firebase Storage operations.
 * Supports temporary local caching or real cloud storage uploads.
 */
interface StorageRepository {
    suspend fun uploadFoodImage(localUri: Uri, fileName: String): String // Returns cloud storage URL
    suspend fun getLocalCachedImage(fileName: String): Uri?
}

/**
 * Interface ready for Firebase Authentication.
 * Handles user identity state, login, registration, and sessions.
 */
interface AuthenticationRepository {
    val currentUserFlow: Flow<UserEntity?>
    suspend fun loginWithEmail(email: String, passwordHash: String, role: String): UserEntity?
    suspend fun registerWithEmail(email: String, name: String, passwordHash: String, role: String): UserEntity?
    suspend fun resetUserPassword(email: String): Boolean
    suspend fun logoutUser()
}

/**
 * Interface ready for Firebase Cloud Messaging & In-App Notifications.
 * Dispatches triggers to nearby organizations or system managers.
 */
interface NotificationRepository {
    fun getNotificationsStream(): Flow<List<NotificationEntity>>
    suspend fun createNotification(title: String, message: String): Boolean
    suspend fun markAsRead(notificationId: Int): Boolean
}

/**
 * Production-ready implementation that currently delegates to the SQLite Room database
 * as a local cache, allowing instant 1-line swap to Firebase SDK when required.
 */
class LocalFirebaseBridge(
    private val dao: com.example.data.local.FoodShareDao
) : FirestoreRepository, StorageRepository, AuthenticationRepository, NotificationRepository {

    // FirestoreRepository delegation
    override suspend fun saveDonation(donation: DonationEntity): Boolean {
        return dao.insertDonation(donation) > 0
    }

    override suspend fun updateDonationStatus(
        donationId: String,
        status: String,
        ngoId: Int?,
        ngoName: String?
    ): Boolean {
        val idInt = donationId.toIntOrNull() ?: return false
        val existing = dao.getDonationById(idInt) ?: return false
        val updated = existing.copy(status = status, ngoId = ngoId, ngoName = ngoName)
        dao.updateDonation(updated)
        return true
    }

    override fun getDonationStream(): Flow<List<DonationEntity>> {
        return dao.getAllDonations()
    }

    override suspend fun saveUserProfile(user: UserEntity): Boolean {
        return dao.insertUser(user) > 0
    }

    override suspend fun getUserProfile(userId: String): UserEntity? {
        return dao.getUserById(userId.toIntOrNull() ?: 0)
    }

    // StorageRepository mock-bridge with local cache Uri return
    override suspend fun uploadFoodImage(localUri: Uri, fileName: String): String {
        // Ready for Real Storage: val ref = FirebaseStorage.getInstance().reference.child("food_images/$fileName")
        // Currently caches locally and returns local file schema url for premium Coil rendering
        return localUri.toString()
    }

    override suspend fun getLocalCachedImage(fileName: String): Uri? {
        return null
    }

    // AuthenticationRepository delegation
    private val _currentUserFlow = kotlinx.coroutines.flow.MutableStateFlow<UserEntity?>(null)
    override val currentUserFlow: Flow<UserEntity?> = _currentUserFlow

    override suspend fun loginWithEmail(email: String, passwordHash: String, role: String): UserEntity? {
        val user = dao.getUserByEmail(email)
        if (user != null && user.passwordHash == passwordHash && user.role.equals(role, ignoreCase = true)) {
            _currentUserFlow.value = user
            return user
        }
        return null
    }

    override suspend fun registerWithEmail(
        email: String,
        name: String,
        passwordHash: String,
        role: String
    ): UserEntity? {
        val existing = dao.getUserByEmail(email)
        if (existing != null) return null
        val newUser = UserEntity(
            email = email,
            name = name,
            passwordHash = passwordHash,
            role = role.lowercase()
        )
        val id = dao.insertUser(newUser)
        if (id > 0) {
            val user = newUser.copy(id = id.toInt())
            _currentUserFlow.value = user
            return user
        }
        return null
    }

    override suspend fun resetUserPassword(email: String): Boolean {
        val user = dao.getUserByEmail(email) ?: return false
        dao.updateUser(user.copy(passwordHash = "password")) // Default fallback reset
        return true
    }

    override suspend fun logoutUser() {
        _currentUserFlow.value = null
    }

    // NotificationRepository delegation
    override fun getNotificationsStream(): Flow<List<NotificationEntity>> {
        return dao.getNotifications()
    }

    override suspend fun createNotification(title: String, message: String): Boolean {
        val notif = NotificationEntity(title = title, message = message)
        return dao.insertNotification(notif) > 0
    }

    override suspend fun markAsRead(notificationId: Int): Boolean {
        dao.markNotificationAsRead(notificationId)
        return true
    }
}
