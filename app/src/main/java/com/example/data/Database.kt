package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Dao
interface CampaignDao {
    @Query("SELECT * FROM campaigns ORDER BY timestamp DESC")
    fun getAllCampaigns(): Flow<List<Campaign>>

    @Query("SELECT * FROM campaigns WHERE id = :id")
    suspend fun getCampaignById(id: Int): Campaign?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCampaign(campaign: Campaign): Long

    @Update
    suspend fun updateCampaign(campaign: Campaign)

    @Query("DELETE FROM campaigns WHERE id = :id")
    suspend fun deleteCampaignById(id: Int)
}

@Dao
interface DriverDao {
    @Query("SELECT * FROM drivers ORDER BY timestamp DESC")
    fun getAllDrivers(): Flow<List<Driver>>

    @Query("SELECT * FROM drivers WHERE id = :id")
    suspend fun getDriverById(id: Int): Driver?

    @Query("SELECT * FROM drivers WHERE phone = :phone LIMIT 1")
    suspend fun getDriverByPhone(phone: String): Driver?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDriver(driver: Driver): Long

    @Update
    suspend fun updateDriver(driver: Driver)
}

@Dao
interface DailyCheckInDao {
    @Query("SELECT * FROM daily_check_ins WHERE driverId = :driverId ORDER BY date DESC")
    fun getCheckInsByDriver(driverId: Int): Flow<List<DailyCheckIn>>

    @Query("SELECT * FROM daily_check_ins WHERE driverId = :driverId AND date = :date LIMIT 1")
    suspend fun getCheckInByDriverAndDate(driverId: Int, date: String): DailyCheckIn?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCheckIn(checkIn: DailyCheckIn): Long

    @Update
    suspend fun updateCheckIn(checkIn: DailyCheckIn)
}

@Dao
interface GPSLogDao {
    @Query("SELECT * FROM gps_logs WHERE driverId = :driverId AND campaignId = :campaignId ORDER BY timestamp ASC")
    fun getLogsForDriverCampaign(driverId: Int, campaignId: Int): Flow<List<GPSLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: GPSLog)
}

@Dao
interface WalletTransactionDao {
    @Query("SELECT * FROM wallet_transactions WHERE userRole = :role AND userId = :userId ORDER BY timestamp DESC")
    fun getTransactions(role: String, userId: Int): Flow<List<WalletTransaction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: WalletTransaction)
}

@Dao
interface ChatHistoryDao {
    @Query("SELECT * FROM chat_history WHERE userType = :userType ORDER BY timestamp ASC")
    fun getChatHistory(userType: String): Flow<List<ChatHistory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChat(chat: ChatHistory)

    @Query("DELETE FROM chat_history WHERE userType = :userType")
    suspend fun clearChatHistory(userType: String)
}

@Database(
    entities = [
        Campaign::class,
        Driver::class,
        DailyCheckIn::class,
        GPSLog::class,
        WalletTransaction::class,
        ChatHistory::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun campaignDao(): CampaignDao
    abstract fun driverDao(): DriverDao
    abstract fun dailyCheckInDao(): DailyCheckInDao
    abstract fun gpsLogDao(): GPSLogDao
    abstract fun walletTransactionDao(): WalletTransactionDao
    abstract fun chatHistoryDao(): ChatHistoryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "autoadz_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

class AutoAdzRepository(private val db: AppDatabase) {
    val campaigns: Flow<List<Campaign>> = db.campaignDao().getAllCampaigns()
    val drivers: Flow<List<Driver>> = db.driverDao().getAllDrivers()

    fun getDriverCheckIns(driverId: Int): Flow<List<DailyCheckIn>> = db.dailyCheckInDao().getCheckInsByDriver(driverId)
    fun getWalletTransactions(role: String, userId: Int): Flow<List<WalletTransaction>> = db.walletTransactionDao().getTransactions(role, userId)
    fun getChatHistory(userType: String): Flow<List<ChatHistory>> = db.chatHistoryDao().getChatHistory(userType)
    fun getGPSLogs(driverId: Int, campaignId: Int): Flow<List<GPSLog>> = db.gpsLogDao().getLogsForDriverCampaign(driverId, campaignId)

    suspend fun getDriverByPhone(phone: String): Driver? = withContext(Dispatchers.IO) {
        db.driverDao().getDriverByPhone(phone)
    }

    suspend fun getDriverById(id: Int): Driver? = withContext(Dispatchers.IO) {
        db.driverDao().getDriverById(id)
    }

    suspend fun registerDriver(driver: Driver): Int = withContext(Dispatchers.IO) {
        db.driverDao().insertDriver(driver).toInt()
    }

    suspend fun updateDriver(driver: Driver) = withContext(Dispatchers.IO) {
        db.driverDao().updateDriver(driver)
    }

    suspend fun createCampaign(campaign: Campaign): Int = withContext(Dispatchers.IO) {
        db.campaignDao().insertCampaign(campaign).toInt()
    }

    suspend fun updateCampaign(campaign: Campaign) = withContext(Dispatchers.IO) {
        db.campaignDao().updateCampaign(campaign)
    }

    suspend fun addCheckIn(checkIn: DailyCheckIn) = withContext(Dispatchers.IO) {
        db.dailyCheckInDao().insertCheckIn(checkIn)
    }

    suspend fun getCheckInForToday(driverId: Int, date: String): DailyCheckIn? = withContext(Dispatchers.IO) {
        db.dailyCheckInDao().getCheckInByDriverAndDate(driverId, date)
    }

    suspend fun addGPSLog(log: GPSLog) = withContext(Dispatchers.IO) {
        db.gpsLogDao().insertLog(log)
    }

    suspend fun addTransaction(transaction: WalletTransaction) = withContext(Dispatchers.IO) {
        db.walletTransactionDao().insertTransaction(transaction)
    }

    suspend fun addChatMessage(chat: ChatHistory) = withContext(Dispatchers.IO) {
        db.chatHistoryDao().insertChat(chat)
    }

    suspend fun clearChatHistory(userType: String) = withContext(Dispatchers.IO) {
        db.chatHistoryDao().clearChatHistory(userType)
    }

    // Seed initial data if database is empty
    suspend fun seedDatabaseIfEmpty() = withContext(Dispatchers.IO) {
        val existingCampaigns = db.campaignDao().getAllCampaigns().first()
        if (existingCampaigns.isEmpty()) {
            // Seed Campaign 1 (Active)
            db.campaignDao().insertCampaign(
                Campaign(
                    title = "Coca Cola Summer Coolers",
                    city = "Kolkata",
                    area = "North Kolkata",
                    budget = 120000.0,
                    autosCount = 15,
                    status = "Active",
                    creativeUri = "https://images.unsplash.com/photo-1622483767028-3f66f32aef97",
                    qrScansCount = 428,
                    kmsCovered = 2345.8,
                    areasReached = "North Kolkata, Salt Lake, Lake Town"
                )
            )

            // Seed Campaign 2 (Approved, yet to start)
            db.campaignDao().insertCampaign(
                Campaign(
                    title = "Zomato Pro Delivery Launch",
                    city = "Mumbai",
                    area = "Bandra West",
                    budget = 85000.0,
                    autosCount = 10,
                    status = "Approved",
                    creativeUri = "https://images.unsplash.com/photo-1565299624946-b28f40a0ae38",
                    qrScansCount = 0,
                    kmsCovered = 0.0,
                    areasReached = ""
                )
            )

            // Seed Campaign 3 (Pending)
            db.campaignDao().insertCampaign(
                Campaign(
                    title = "Airtel 5G Plus Hyperlocal",
                    city = "Bengaluru",
                    area = "Indiranagar",
                    budget = 200000.0,
                    autosCount = 25,
                    status = "Pending",
                    creativeUri = "",
                    qrScansCount = 0,
                    kmsCovered = 0.0,
                    areasReached = ""
                )
            )

            // Seed Drivers
            val rajeshId = db.driverDao().insertDriver(
                Driver(
                    name = "Rajesh Kumar",
                    phone = "+919876543210",
                    vehicleNumber = "WB 04 F 5678",
                    kycStatus = "Approved",
                    totalEarnings = 14500.0,
                    walletBalance = 3200.0,
                    isApproved = true,
                    isActive = true
                )
            ).toInt()

            db.driverDao().insertDriver(
                Driver(
                    name = "Amit Patel",
                    phone = "+919876543211",
                    vehicleNumber = "MH 02 BG 4321",
                    kycStatus = "Pending",
                    totalEarnings = 0.0,
                    walletBalance = 0.0,
                    isApproved = false,
                    isActive = false
                )
            )

            // Seed some checkins for Rajesh
            db.dailyCheckInDao().insertCheckIn(
                DailyCheckIn(
                    driverId = rajeshId,
                    date = "2026-06-22",
                    checkInTime = System.currentTimeMillis() - 86400000,
                    checkOutTime = System.currentTimeMillis() - 86400000 + 28800000,
                    morningProofUri = "morning_img",
                    eveningProofUri = "evening_img",
                    startKm = 10240.0,
                    endKm = 10325.5,
                    todayEarnings = 450.0,
                    isApproved = true
                )
            )

            // Seed wallet transactions for Rajesh
            db.walletTransactionDao().insertTransaction(
                WalletTransaction(
                    userRole = "Driver",
                    userId = rajeshId,
                    amount = 450.0,
                    type = "Earnings",
                    status = "Success"
                )
            )
            db.walletTransactionDao().insertTransaction(
                WalletTransaction(
                    userRole = "Driver",
                    userId = rajeshId,
                    amount = 1000.0,
                    type = "Withdrawal",
                    status = "Success"
                )
            )
            
            // Seed wallet transactions for Advertisers
            db.walletTransactionDao().insertTransaction(
                WalletTransaction(
                    userRole = "Advertiser",
                    userId = 1,
                    amount = 50000.0,
                    type = "Deposit",
                    status = "Success"
                )
            )
            db.walletTransactionDao().insertTransaction(
                WalletTransaction(
                    userRole = "Advertiser",
                    userId = 1,
                    amount = 120000.0,
                    type = "Campaign Cost",
                    status = "Success"
                )
            )
        }
    }
}
