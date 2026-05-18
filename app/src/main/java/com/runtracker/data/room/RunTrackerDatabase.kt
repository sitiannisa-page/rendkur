package com.runtracker.data.room

import androidx.room.*
import com.runtracker.data.model.RunSession
import kotlinx.coroutines.flow.Flow

// ==================== DAO ====================
@Dao
interface RunSessionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: RunSession)

    @Query("SELECT * FROM run_sessions WHERE userId = :userId ORDER BY startTime DESC")
    suspend fun getRunsByUser(userId: String): List<RunSession>

    @Query("SELECT * FROM run_sessions WHERE userId = :userId ORDER BY startTime DESC")
    fun getRunsByUserFlow(userId: String): Flow<List<RunSession>>

    @Query("DELETE FROM run_sessions WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT * FROM run_sessions WHERE isSynced = 0")
    suspend fun getUnsyncedRuns(): List<RunSession>
}

// ==================== DATABASE ====================
@Database(
    entities = [RunSession::class],
    version = 1,
    exportSchema = false
)
abstract class RunTrackerDatabase : RoomDatabase() {
    abstract fun runSessionDao(): RunSessionDao

    companion object {
        const val DATABASE_NAME = "run_tracker_db"
    }
}
