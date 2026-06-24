package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class AutoAdzViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val repository = AutoAdzRepository(database)

    // Current app state & user role
    private val _currentRole = MutableStateFlow("Selection") // "Selection", "Advertiser", "Driver", "Admin"
    val currentRole: StateFlow<String> = _currentRole.asStateFlow()

    // Current Logged in Driver state
    private val _loggedDriver = MutableStateFlow<Driver?>(null)
    val loggedDriver: StateFlow<Driver?> = _loggedDriver.asStateFlow()

    // Screen states & routing (simulated via local flow, since we use simple single-view structure with a side menu or beautiful role-selector to fulfill the layout rules)
    private val _currentScreen = MutableStateFlow("Dashboard") // "Dashboard", "CreateCampaign", "Tracking", "Proof", "Wallet", "AI", "KYC", "AdminPanel"
    val currentScreen: StateFlow<String> = _currentScreen.asStateFlow()

    // Database Flows
    val campaigns: StateFlow<List<Campaign>> = repository.campaigns
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val drivers: StateFlow<List<Driver>> = repository.drivers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active campaign for driver
    private val _activeDriverCampaign = MutableStateFlow<Campaign?>(null)
    val activeDriverCampaign: StateFlow<Campaign?> = _activeDriverCampaign.asStateFlow()

    // GPS Simulation state
    private val _isDriving = MutableStateFlow(false)
    val isDriving: StateFlow<Boolean> = _isDriving.asStateFlow()

    private val _gpsRoute = MutableStateFlow<List<GPSLog>>(emptyList())
    val gpsRoute: StateFlow<List<GPSLog>> = _gpsRoute.asStateFlow()

    private val _simulatedKm = MutableStateFlow(0.0)
    val simulatedKm: StateFlow<Double> = _simulatedKm.asStateFlow()

    private val _simulatedEarnings = MutableStateFlow(0.0)
    val simulatedEarnings: StateFlow<Double> = _simulatedEarnings.asStateFlow()

    private var drivingJob: Job? = null

    // Wallet transaction lists
    val walletTransactions: StateFlow<List<WalletTransaction>> = _loggedDriver
        .flatMapLatest { driver ->
            if (driver != null) {
                repository.getWalletTransactions("Driver", driver.id)
            } else {
                repository.getWalletTransactions("Advertiser", 1) // default advertiser
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active AI history
    val chatHistory: StateFlow<List<ChatHistory>> = _currentRole
        .flatMapLatest { role ->
            repository.getChatHistory(role)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _aiLoading = MutableStateFlow(false)
    val aiLoading: StateFlow<Boolean> = _aiLoading.asStateFlow()

    private val _isChatOpen = MutableStateFlow(false)
    val isChatOpen: StateFlow<Boolean> = _isChatOpen.asStateFlow()

    fun setChatOpen(open: Boolean) {
        _isChatOpen.value = open
    }

    // Notification updates
    private val _notifications = MutableStateFlow<List<String>>(
        listOf(
            "Welcome to AutoAdz! Start your hyper-local ad journey.",
            "Campaign 'Coca Cola Summer' is now active in Kolkata!",
            "Earn up to ₹18,000 per month by keeping GPS tracking active during shifts."
        )
    )
    val notifications: StateFlow<List<String>> = _notifications.asStateFlow()

    init {
        viewModelScope.launch {
            repository.seedDatabaseIfEmpty()
            // Log in first driver by default for easy demo
            val allDrivers = repository.drivers.first()
            if (allDrivers.isNotEmpty()) {
                _loggedDriver.value = allDrivers.first()
            }
            // Fetch first active campaign for driver
            val allCampaigns = repository.campaigns.first()
            _activeDriverCampaign.value = allCampaigns.firstOrNull { it.status == "Active" }
        }
    }

    fun setRole(role: String) {
        _currentRole.value = role
        _currentScreen.value = "Dashboard"
        // Stop driving if changing role
        if (role != "Driver" && _isDriving.value) {
            stopDriving()
        }
    }

    fun navigateTo(screen: String) {
        _currentScreen.value = screen
    }

    // --- ADVERTISER ACTIONS ---
    fun createCampaign(title: String, city: String, area: String, budget: Double, autosCount: Int) {
        viewModelScope.launch {
            val newCampaign = Campaign(
                title = title,
                city = city,
                area = area,
                budget = budget,
                autosCount = autosCount,
                status = "Pending"
            )
            repository.createCampaign(newCampaign)
            
            // Add a wallet debit simulation
            repository.addTransaction(
                WalletTransaction(
                    userRole = "Advertiser",
                    userId = 1,
                    amount = budget,
                    type = "Campaign Cost"
                )
            )

            addNotification("New campaign '$title' submitted successfully and is awaiting Admin approval.")
            _currentScreen.value = "Dashboard"
        }
    }

    // --- DRIVER ACTIONS ---
    fun registerDriver(name: String, phone: String, vehicleNo: String, docUrl: String) {
        viewModelScope.launch {
            val newDriver = Driver(
                name = name,
                phone = phone,
                vehicleNumber = vehicleNo,
                kycStatus = "Pending",
                kycDocs = docUrl,
                vehiclePhoto = docUrl,
                isApproved = false,
                isActive = false
            )
            val id = repository.registerDriver(newDriver)
            _loggedDriver.value = newDriver.copy(id = id)
            addNotification("Driver registration submitted! KYC review is pending.")
            _currentScreen.value = "Dashboard"
        }
    }

    fun loginDriver(phone: String) {
        viewModelScope.launch {
            val driver = repository.getDriverByPhone(phone)
            if (driver != null) {
                _loggedDriver.value = driver
                _currentScreen.value = "Dashboard"
                addNotification("Logged in successfully as ${driver.name}!")
            } else {
                // Auto register for convenient testing
                registerDriver("Driver ${System.currentTimeMillis() % 1000}", phone, "WB-02-AD-${(1000..9999).random()}", "https://images.unsplash.com/photo-1549488344-1f9b8d2bd1f3")
            }
        }
    }

    // Simulate real-time ride tracking and location generation
    fun startDriving() {
        if (_isDriving.value) return
        _isDriving.value = true
        _simulatedKm.value = 0.0
        _simulatedEarnings.value = 0.0
        _gpsRoute.value = emptyList()

        drivingJob = viewModelScope.launch {
            val driver = _loggedDriver.value ?: return@launch
            val campaign = _activeDriverCampaign.value ?: return@launch

            // Base coordinate (North Kolkata area)
            var lat = 22.5726
            var lng = 88.3639

            while (_isDriving.value) {
                delay(4000) // update every 4 seconds
                val deltaLat = kotlin.random.Random.nextDouble(-0.002, 0.002)
                val deltaLng = kotlin.random.Random.nextDouble(-0.002, 0.002)
                lat += deltaLat
                lng += deltaLng

                val log = GPSLog(
                    driverId = driver.id,
                    campaignId = campaign.id,
                    latitude = lat,
                    longitude = lng
                )
                repository.addGPSLog(log)
                _gpsRoute.value = _gpsRoute.value + log

                // stats increment
                _simulatedKm.value += 0.35
                _simulatedEarnings.value += 1.25 // standard rate per km
            }
        }
    }

    fun stopDriving() {
        _isDriving.value = false
        drivingJob?.cancel()
        drivingJob = null

        viewModelScope.launch {
            val driver = _loggedDriver.value ?: return@launch
            val km = _simulatedKm.value
            val earnings = _simulatedEarnings.value
            if (km > 0) {
                // Record check-in
                val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                val checkIn = DailyCheckIn(
                    driverId = driver.id,
                    date = date,
                    startKm = 10000.0,
                    endKm = 10000.0 + km,
                    todayEarnings = earnings,
                    isApproved = true,
                    morningProofUri = "morning_img_captured",
                    eveningProofUri = "evening_img_captured"
                )
                repository.addCheckIn(checkIn)

                // Update driver totals
                val updatedDriver = driver.copy(
                    totalEarnings = driver.totalEarnings + earnings,
                    walletBalance = driver.walletBalance + earnings
                )
                repository.updateDriver(updatedDriver)
                _loggedDriver.value = updatedDriver

                // Log a wallet transaction
                repository.addTransaction(
                    WalletTransaction(
                        userRole = "Driver",
                        userId = driver.id,
                        amount = earnings,
                        type = "Earnings"
                    )
                )

                // Update active campaign totals too
                _activeDriverCampaign.value?.let { activeCamp ->
                    val updatedCamp = activeCamp.copy(
                        kmsCovered = activeCamp.kmsCovered + km,
                        qrScansCount = activeCamp.qrScansCount + (1..3).random()
                    )
                    repository.updateCampaign(updatedCamp)
                }

                addNotification("Ride stopped. You covered ${String.format("%.2f", km)} km and earned ₹${String.format("%.2f", earnings)}!")
            }
        }
    }

    // --- IMAGE PROOFS AND CAMERA SIMULATION ---
    fun uploadInstallationPhoto(proofType: String) {
        viewModelScope.launch {
            val driver = _loggedDriver.value ?: return@launch
            val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            val existing = repository.getCheckInForToday(driver.id, date)
            if (existing != null) {
                val updated = if (proofType == "Morning") {
                    existing.copy(morningProofUri = "uploaded_morning_proof_${System.currentTimeMillis()}")
                } else {
                    existing.copy(eveningProofUri = "uploaded_evening_proof_${System.currentTimeMillis()}")
                }
                repository.addCheckIn(updated)
            } else {
                val newCheckIn = if (proofType == "Morning") {
                    DailyCheckIn(driverId = driver.id, date = date, morningProofUri = "uploaded_morning_proof_${System.currentTimeMillis()}")
                } else {
                    DailyCheckIn(driverId = driver.id, date = date, eveningProofUri = "uploaded_evening_proof_${System.currentTimeMillis()}")
                }
                repository.addCheckIn(newCheckIn)
            }
            addNotification("$proofType advertising proof uploaded successfully!")
        }
    }

    // --- ADMIN PANEL ACTIONS ---
    fun approveDriver(driver: Driver) {
        viewModelScope.launch {
            val updated = driver.copy(kycStatus = "Approved", isApproved = true, isActive = true)
            repository.updateDriver(updated)
            addNotification("Driver '${driver.name}' KYC and vehicle approved!")
        }
    }

    fun approveCampaign(campaign: Campaign) {
        viewModelScope.launch {
            val updated = campaign.copy(status = "Approved")
            repository.updateCampaign(updated)
            addNotification("Campaign '${campaign.title}' approved successfully!")
        }
    }

    fun activateCampaign(campaign: Campaign) {
        viewModelScope.launch {
            val updated = campaign.copy(status = "Active")
            repository.updateCampaign(updated)
            addNotification("Campaign '${campaign.title}' is now live and tracking!")
        }
    }

    // --- AI CHATBOT FUNCTIONALITY ---
    fun askAiAssistant(message: String) {
        if (message.isBlank()) return
        val currentRoleVal = _currentRole.value
        _isChatOpen.value = true

        viewModelScope.launch {
            // Save user message
            repository.addChatMessage(
                ChatHistory(role = "user", userType = currentRoleVal, message = message)
            )

            _aiLoading.value = true
            val campaignList = repository.campaigns.first()
            val aiResponse = GeminiService.generateAiResponse(message, currentRoleVal, campaignList)
            _aiLoading.value = false

            // Save model message
            repository.addChatMessage(
                ChatHistory(role = "model", userType = currentRoleVal, message = aiResponse)
            )
        }
    }

    fun clearChat() {
        viewModelScope.launch {
            repository.clearChatHistory(_currentRole.value)
        }
    }

    // --- DEPOSITS & WALLET PAYMENTS ---
    fun addWalletDeposit(amount: Double) {
        viewModelScope.launch {
            repository.addTransaction(
                WalletTransaction(
                    userRole = "Advertiser",
                    userId = 1,
                    amount = amount,
                    type = "Deposit"
                )
            )
            addNotification("Deposit of ₹$amount via Razorpay successful!")
        }
    }

    fun withdrawDriverEarnings(amount: Double) {
        viewModelScope.launch {
            val driver = _loggedDriver.value ?: return@launch
            if (driver.walletBalance >= amount) {
                val updated = driver.copy(walletBalance = driver.walletBalance - amount)
                repository.updateDriver(updated)
                _loggedDriver.value = updated

                repository.addTransaction(
                    WalletTransaction(
                        userRole = "Driver",
                        userId = driver.id,
                        amount = amount,
                        type = "Withdrawal"
                    )
                )
                addNotification("Withdrawal of ₹$amount requested successfully!")
            } else {
                addNotification("Insufficient wallet balance for withdrawal.")
            }
        }
    }

    private fun addNotification(msg: String) {
        _notifications.value = listOf(msg) + _notifications.value
    }
}
