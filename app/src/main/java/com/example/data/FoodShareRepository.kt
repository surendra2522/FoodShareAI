package com.example.data

import com.example.data.local.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.firstOrNull

class FoodShareRepository(private val dao: FoodShareDao) {

    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser

    // Helper to auto-create and populate the default admin account
    suspend fun createDefaultAdminIfMissing() {
        val adminEmail = "admin@foodshare.com"
        val existingAdmin = dao.getUserByEmail(adminEmail)
        if (existingAdmin == null) {
            val adminUser = UserEntity(
                email = adminEmail,
                passwordHash = "password", // Clear text verification for the prototype
                name = "FoodShare Administrator",
                role = "admin",
                impactScore = 150,
                mealsSaved = 1200,
                co2OffsetKg = 3000.0,
                totalDonations = 85
            )
            dao.insertUser(adminUser)
            
            // Insert initial notifications
            dao.insertNotification(
                NotificationEntity(
                    title = "System Online",
                    message = "Admin control panel initialized. Local database activated."
                )
            )
        }

        val ngoUser = dao.getUserByEmail("contact@hopehouse.org")
        if (ngoUser == null) {
            val ngo = UserEntity(
                email = "contact@hopehouse.org",
                passwordHash = "password",
                name = "Hope House Refuge",
                role = "ngo",
                impactScore = 80,
                mealsSaved = 450,
                co2OffsetKg = 1125.0,
                totalDonations = 24
            )
            dao.insertUser(ngo)
        }

        val donorUser = dao.getUserByEmail("shangrila@hotel.com")
        if (donorUser == null) {
            val donor = UserEntity(
                email = "shangrila@hotel.com",
                passwordHash = "password",
                name = "Shangri-La Hotel",
                role = "donor",
                impactScore = 95,
                mealsSaved = 580,
                co2OffsetKg = 1450.0,
                totalDonations = 32
            )
            dao.insertUser(donor)

            // Insert mock active donations
            val donation1 = DonationEntity(
                title = "Biryani & Curry Pack",
                foodType = "Cooked Meals",
                eventType = "Wedding",
                quantity = 150,
                expectedGuests = 400,
                pickupTime = "Today, 10 PM",
                expiryTime = "Tomorrow, 8 AM",
                location = "Shangri-La Grand Ballroom",
                description = "High quality vegetarian and chicken biryani with gravy.",
                status = "Created",
                donorId = 3,
                donorName = "Shangri-La Hotel"
            )
            val donation2 = DonationEntity(
                title = "Gourmet Sandwiches & Wraps",
                foodType = "Bakery",
                eventType = "Corporate Event",
                quantity = 40,
                expectedGuests = 120,
                pickupTime = "Today, 4 PM",
                expiryTime = "Today, 11 PM",
                location = "Tech Park Block C",
                description = "Assorted vegetable, egg, and cheese sandwiches.",
                status = "Completed",
                donorId = 3,
                donorName = "Shangri-La Hotel",
                ngoId = 2,
                ngoName = "Hope House Refuge"
            )
            dao.insertDonation(donation1)
            dao.insertDonation(donation2)
        }
    }

    // --- Authentication ---
    suspend fun login(email: String, passwordHash: String, selectedRole: String): Boolean {
        createDefaultAdminIfMissing()

        val cleanEmail = email.trim().lowercase()
        var user = dao.getUserByEmail(cleanEmail)

        if (user == null) {
            val allUsers = dao.getAllUsers().firstOrNull() ?: emptyList()
            user = allUsers.find { it.email.equals(cleanEmail, ignoreCase = true) }
        }

        // Demo login support
        if (user == null && (cleanEmail == "demo@foodshare.com" || cleanEmail == "demo")) {
            val demoUser = UserEntity(
                email = "demo@foodshare.com",
                passwordHash = passwordHash,
                name = "Demo ${selectedRole.replaceFirstChar { it.uppercase() }}",
                role = selectedRole.lowercase(),
                impactScore = 50,
                mealsSaved = 100,
                co2OffsetKg = 250.0,
                totalDonations = 10
            )
            val id = dao.insertUser(demoUser)
            user = demoUser.copy(id = id.toInt())
        }

        return if (user != null && user.passwordHash == passwordHash && user.role.equals(selectedRole, ignoreCase = true)) {
            _currentUser.value = user
            true
        } else {
            false
        }
    }

    suspend fun register(email: String, name: String, passwordHash: String, role: String): Boolean {
        if (role.lowercase() == "admin") {
            return false
        }
        val existing = dao.getUserByEmail(email)
        if (existing != null) return false

        val newUser = UserEntity(
            email = email,
            name = name,
            passwordHash = passwordHash,
            role = role.lowercase()
        )
        val insertedId = dao.insertUser(newUser)
        if (insertedId > 0) {
            val registeredUser = dao.getUserById(insertedId.toInt())
            _currentUser.value = registeredUser
            return true
        }
        return false
    }

    suspend fun resetPassword(email: String, newPasswordHash: String): Boolean {
        val user = dao.getUserByEmail(email) ?: return false
        val updated = user.copy(passwordHash = newPasswordHash)
        dao.updateUser(updated)
        return true
    }

    suspend fun updateProfile(name: String, email: String, passwordHash: String): Boolean {
        val cur = _currentUser.value ?: return false
        val updated = cur.copy(name = name, email = email, passwordHash = if (passwordHash.isNotEmpty()) passwordHash else cur.passwordHash)
        dao.updateUser(updated)
        _currentUser.value = updated
        return true
    }

    fun logout() {
        _currentUser.value = null
    }

    // --- Donations ---
    fun getAllDonations(): Flow<List<DonationEntity>> = dao.getAllDonations()

    fun getDonationsByDonor(donorId: Int): Flow<List<DonationEntity>> = dao.getDonationsByDonor(donorId)

    fun getDonationsForNgo(ngoId: Int): Flow<List<DonationEntity>> = dao.getDonationsForNgo(ngoId)

    fun getAvailableDonations(): Flow<List<DonationEntity>> = dao.getAvailableDonations()

    suspend fun getDonationById(id: Int): DonationEntity? = dao.getDonationById(id)

    suspend fun createDonation(
        title: String,
        foodType: String,
        eventType: String,
        quantity: Int,
        expectedGuests: Int,
        pickupTime: String,
        expiryTime: String,
        location: String,
        description: String,
        imageUrl: String = ""
    ): Boolean {
        val donor = _currentUser.value ?: return false
        val donation = DonationEntity(
            title = title,
            foodType = foodType,
            eventType = eventType,
            quantity = quantity,
            expectedGuests = expectedGuests,
            pickupTime = pickupTime,
            expiryTime = expiryTime,
            location = location,
            description = description,
            imageUrl = imageUrl,
            status = "Created",
            donorId = donor.id,
            donorName = donor.name
        )

        val id = dao.insertDonation(donation)
        if (id > 0) {
            // Log Notification
            dao.insertNotification(
                NotificationEntity(
                    title = "New Donation Created!",
                    message = "A new donation of $quantity meals ('$title') was listed by ${donor.name}."
                )
            )
            // Update active users stats
            val updatedUser = donor.copy(
                totalDonations = donor.totalDonations + 1,
                mealsSaved = donor.mealsSaved + quantity,
                co2OffsetKg = donor.co2OffsetKg + (quantity * 2.5),
                impactScore = donor.impactScore + 15
            )
            dao.updateUser(updatedUser)
            _currentUser.value = updatedUser
            return true
        }
        return false
    }

    suspend fun updateDonationStatus(donationId: Int, newStatus: String, ngoId: Int? = null, ngoName: String? = null): Boolean {
        val donation = dao.getDonationById(donationId) ?: return false
        
        var updated = donation.copy(status = newStatus)
        if (ngoId != null && ngoName != null) {
            updated = updated.copy(ngoId = ngoId, ngoName = ngoName)
        }

        dao.updateDonation(updated)

        // Generate dynamic notifications based on workflow status Change
        // Workflow: Created → Accepted → Picked Up → In Transit → Delivered → Completed
        val notificationTitle = when (newStatus) {
            "Accepted" -> "Donation Accepted"
            "Picked Up" -> "Pickup Started"
            "In Transit" -> "In Transit Hub"
            "Delivered" -> "Delivered Successfully"
            "Completed" -> "Distribution Accomplished"
            else -> "Donation State Updated"
        }

        val notificationMsg = when (newStatus) {
            "Accepted" -> "Hope NGO accepts '${donation.title}' by ${donation.donorName}. Pickup route has set!"
            "Picked Up" -> "The NGO driver has picked up '${donation.title}' and verified freshness requirements."
            "In Transit" -> "The food batch is securely packaged and on its way to the collection center."
            "Delivered" -> "Successfully distributed ${donation.quantity} meals from '${donation.title}'."
            "Completed" -> "The redistribution workflow for '${donation.title}' is archived. Thank you for making an impact!"
            else -> "'${donation.title}' moved to status: $newStatus"
        }

        dao.insertNotification(
            NotificationEntity(
                title = notificationTitle,
                message = notificationMsg
            )
        )

        // If Completed, also update NGO stats inside DB
        if (newStatus == "Completed" && ngoId != null) {
            val ngoUser = dao.getUserById(ngoId)
            if (ngoUser != null) {
                val updatedNgo = ngoUser.copy(
                    mealsSaved = ngoUser.mealsSaved + donation.quantity,
                    co2OffsetKg = ngoUser.co2OffsetKg + (donation.quantity * 2.5),
                    totalDonations = ngoUser.totalDonations + 1,
                    impactScore = ngoUser.impactScore + 25
                )
                dao.updateUser(updatedNgo)
                if (_currentUser.value?.id == ngoId) {
                    _currentUser.value = updatedNgo
                }
            }
        }

        return true
    }

    // --- Food Analysis & Predictions ---
    fun getAllFoodAnalyses(): Flow<List<FoodAnalysisEntity>> = dao.getAllFoodAnalyses()

    suspend fun addFoodAnalysis(title: String, status: String, confidence: Double, freshnessPercentage: Int, imageUrl: String = "") {
        val analysis = FoodAnalysisEntity(
            title = title,
            status = status,
            confidence = confidence,
            freshnessPercentage = freshnessPercentage,
            imageUrl = imageUrl
        )
        dao.insertFoodAnalysis(analysis)
    }

    fun getAllPredictions(): Flow<List<PredictionEntity>> = dao.getAllPredictions()

    suspend fun addPrediction(eventType: String, expectedGuests: Int, predictedMeals: Int, surplusPercentage: Int, recommendation: String) {
        val prediction = PredictionEntity(
            eventType = eventType,
            expectedGuests = expectedGuests,
            predictedSurplusMeals = predictedMeals,
            surplusPercentage = surplusPercentage,
            recommendation = recommendation
        )
        dao.insertPrediction(prediction)
    }

    // --- Notifications ---
    fun getNotifications(): Flow<List<NotificationEntity>> = dao.getNotifications()

    suspend fun markNotificationAsRead(id: Int) = dao.markNotificationAsRead(id)

    // --- Admin Operations ---
    fun getAllUsers(): Flow<List<UserEntity>> = dao.getAllUsers()

    suspend fun deleteUser(user: UserEntity) = dao.deleteUser(user)
}
