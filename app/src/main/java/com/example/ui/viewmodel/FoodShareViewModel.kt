package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.data.local.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class FoodShareViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = FoodShareRepository(database.foodShareDao())
    private val geminiService = GeminiService()

    // Current logged in user
    val currentUser: StateFlow<UserEntity?> = repository.currentUser

    // List of all donations (filtered or entire depending on role)
    val allDonations: StateFlow<List<DonationEntity>> = repository.getAllDonations()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Donations specifically available (status = Created) for NGOs to accept
    val availableDonations: StateFlow<List<DonationEntity>> = repository.getAvailableDonations()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Food Analysis entries
    val foodAnalyses: StateFlow<List<FoodAnalysisEntity>> = repository.getAllFoodAnalyses()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // AI Predictions
    val predictions: StateFlow<List<PredictionEntity>> = repository.getAllPredictions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Notifications list
    val notifications: StateFlow<List<NotificationEntity>> = repository.getNotifications()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Admin Users monitor
    val usersList: StateFlow<List<UserEntity>> = repository.getAllUsers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI Operation States
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage

    // Prediction state
    private val _predictionResult = MutableStateFlow<PredictionResult?>(null)
    val predictionResult: StateFlow<PredictionResult?> = _predictionResult

    // Freshness state
    private val _freshnessResult = MutableStateFlow<FreshnessResult?>(null)
    val freshnessResult: StateFlow<FreshnessResult?> = _freshnessResult

    // AI Summary state
    private val _donationSummary = MutableStateFlow<String?>(null)
    val donationSummary: StateFlow<String?> = _donationSummary

    // AI Recommendations state
    private val _aiRecommendations = MutableStateFlow<String?>(null)
    val aiRecommendations: StateFlow<String?> = _aiRecommendations

    // AI Chat Messages state (Message, IsUser)
    private val _chatMessages = MutableStateFlow<List<Pair<String, Boolean>>>(
        listOf("Hello! I am your FoodShare AI. How can I help you reduce food waste today?" to false)
    )
    val chatMessages: StateFlow<List<Pair<String, Boolean>>> = _chatMessages

    init {
        viewModelScope.launch {
            repository.createDefaultAdminIfMissing()
        }
    }

    fun isGeminiApiAvailable(): Boolean = geminiService.isKeyValid()

    fun clearMessages() {
        _errorMessage.value = null
        _successMessage.value = null
    }

    fun setErrorMessage(message: String?) {
        _errorMessage.value = message
    }

    // --- Auth Actions ---
    fun login(email: String, passwordHash: String, role: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val cleanEmail = email.trim().lowercase()
                val success = repository.login(cleanEmail, passwordHash, role)
                if (success) {
                    _successMessage.value = "Welcome back, ${repository.currentUser.value?.name}!"
                    onSuccess()
                } else {
                    _errorMessage.value = "Invalid login credentials for role ${role.uppercase()}."
                }
            } catch (e: Exception) {
                _errorMessage.value = "Backend not connected. Please connect your backend or enable Demo Mode."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun register(email: String, name: String, passwordHash: String, role: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val cleanEmail = email.trim().lowercase()
                val success = repository.register(cleanEmail, name, passwordHash, role)
                if (success) {
                    _successMessage.value = "Account created successfully!"
                    onSuccess()
                } else {
                    _errorMessage.value = "Registration failed. Email may already be registered."
                }
            } catch (e: Exception) {
                _errorMessage.value = "Backend not connected. Please connect your backend or enable Demo Mode."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun resetPassword(email: String, newPasswordHash: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val cleanEmail = email.trim().lowercase()
                val success = repository.resetPassword(cleanEmail, newPasswordHash)
                if (success) {
                    _successMessage.value = "Password reset successfully! Please log in with your new password."
                    onSuccess()
                } else {
                    _errorMessage.value = "Reset failed. Registered email not found."
                }
            } catch (e: Exception) {
                _errorMessage.value = "Backend not connected. Please connect your backend or enable Demo Mode."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateProfile(name: String, email: String, passwordHash: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val success = repository.updateProfile(name, email, passwordHash)
            _isLoading.value = false
            if (success) {
                _successMessage.value = "Profile updated successfully!"
            } else {
                _errorMessage.value = "Failed to update profile."
            }
        }
    }

    fun logout(onSuccess: () -> Unit) {
        repository.logout()
        _chatMessages.value = listOf("Hello! I am your FoodShare AI. How can I help you reduce food waste today?" to false)
        onSuccess()
    }

    // --- Donation Actions ---
    fun createDonation(
        title: String,
        foodType: String,
        eventType: String,
        quantity: Int,
        expectedGuests: Int,
        pickupTime: String,
        expiryTime: String,
        location: String,
        description: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val success = repository.createDonation(
                title, foodType, eventType, quantity, expectedGuests, pickupTime, expiryTime, location, description
            )
            _isLoading.value = false
            if (success) {
                _successMessage.value = "Donation listed successfully. Near NGOs have been notified!"
                onSuccess()
            } else {
                _errorMessage.value = "Failed to create donation. Please check your network."
            }
        }
    }

    fun acceptDonation(donationId: Int) {
        viewModelScope.launch {
            val user = currentUser.value ?: return@launch
            repository.updateDonationStatus(donationId, "Accepted", ngoId = user.id, ngoName = user.name)
            _successMessage.value = "Donation accepted! Pickup route is locked."
        }
    }

    fun updateDonationWorkflow(donationId: Int, newStatus: String) {
        viewModelScope.launch {
            val user = currentUser.value ?: return@launch
            repository.updateDonationStatus(donationId, newStatus, ngoId = user.id, ngoName = user.name)
            _successMessage.value = "Workflow status marked as: $newStatus"
        }
    }

    // --- AI Prediction & Detection Action ---
    fun predictSurplus(eventType: String, expectedGuests: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val result = geminiService.getSurplusPrediction(eventType, expectedGuests)
                _predictionResult.value = result
                repository.addPrediction(
                    eventType = eventType,
                    expectedGuests = expectedGuests,
                    predictedMeals = result.predictedSurplusMeals,
                    surplusPercentage = result.surplusPercentage,
                    recommendation = result.recommendation
                )
            } catch (e: Exception) {
                _errorMessage.value = e.localizedMessage ?: "Prediction processing failed."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun analyzeFoodFreshness(foodType: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val result = geminiService.getFreshnessAnalysis(foodType)
                _freshnessResult.value = result
                repository.addFoodAnalysis(
                    title = foodType,
                    status = result.status,
                    confidence = result.confidence,
                    freshnessPercentage = result.freshnessPercentage
                )
            } catch (e: Exception) {
                _errorMessage.value = e.localizedMessage ?: "Freshness analysis timed out."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun generateDonationSummary(
        eventName: String,
        foodCategory: String,
        surplusMeals: Int,
        freshness: String,
        location: String
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val summary = geminiService.getDonationSummary(eventName, foodCategory, surplusMeals, freshness, location)
                _donationSummary.value = summary
            } catch (e: Exception) {
                _donationSummary.value = "Unable to generate summary: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun generateAiRecommendations(
        eventType: String,
        foodCategory: String,
        expectedGuests: Int
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val recommendations = geminiService.getAiRecommendations(eventType, foodCategory, expectedGuests)
                _aiRecommendations.value = recommendations
            } catch (e: Exception) {
                _aiRecommendations.value = "Unable to generate recommendations: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    // --- AI Chatbot ---
    fun sendChatMessage(text: String) {
        if (text.isBlank()) return
        val currentHistory = _chatMessages.value
        _chatMessages.value = currentHistory + (text to true)

        viewModelScope.launch {
            _isLoading.value = true
            try {
                val reply = geminiService.getChatbotResponse(currentHistory, text)
                _chatMessages.value = _chatMessages.value + (reply to false)
            } catch (e: Exception) {
                _chatMessages.value = _chatMessages.value + ("Failed to connect to the smart assistant. Please retry again." to false)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun markNotificationAsRead(id: Int) {
        viewModelScope.launch {
            repository.markNotificationAsRead(id)
        }
    }

    fun deleteUser(user: UserEntity) {
        viewModelScope.launch {
            repository.deleteUser(user)
        }
    }
}
