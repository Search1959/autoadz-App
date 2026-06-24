package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "campaigns")
data class Campaign(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val city: String,
    val area: String,
    val budget: Double,
    val autosCount: Int,
    val status: String, // "Pending", "Approved", "Active", "Completed"
    val creativeUri: String = "",
    val qrScansCount: Int = 0,
    val kmsCovered: Double = 0.0,
    val areasReached: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "drivers")
data class Driver(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val phone: String,
    val vehicleNumber: String,
    val kycStatus: String = "Pending", // "Pending", "Approved", "Rejected"
    val kycDocs: String = "",
    val vehiclePhoto: String = "",
    val totalEarnings: Double = 0.0,
    val walletBalance: Double = 0.0,
    val isApproved: Boolean = false,
    val isActive: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "daily_check_ins")
data class DailyCheckIn(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val driverId: Int,
    val date: String, // "YYYY-MM-DD"
    val checkInTime: Long = System.currentTimeMillis(),
    val checkOutTime: Long? = null,
    val morningProofUri: String? = null,
    val eveningProofUri: String? = null,
    val startKm: Double = 0.0,
    val endKm: Double = 0.0,
    val todayEarnings: Double = 0.0,
    val isApproved: Boolean = false
)

@Entity(tableName = "gps_logs")
data class GPSLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val driverId: Int,
    val campaignId: Int,
    val latitude: Double,
    val longitude: Double,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "wallet_transactions")
data class WalletTransaction(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userRole: String, // "Advertiser", "Driver"
    val userId: Int,
    val amount: Double,
    val type: String, // "Deposit", "Withdrawal", "Campaign Cost", "Earnings"
    val status: String = "Success", // "Success", "Pending"
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "chat_history")
data class ChatHistory(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val role: String, // "user", "model"
    val userType: String, // "Advertiser", "Driver"
    val message: String,
    val timestamp: Long = System.currentTimeMillis()
)
