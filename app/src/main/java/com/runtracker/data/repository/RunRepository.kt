package com.runtracker.data.repository

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.runtracker.data.model.LocationPoint
import com.runtracker.data.model.RunSession
import com.runtracker.data.model.RunStats
import com.runtracker.data.remote.AppwriteClient
import com.runtracker.data.room.RunSessionDao
import io.appwrite.ID
import io.appwrite.Query
import io.appwrite.exceptions.AppwriteException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RunRepository @Inject constructor(
    private val runSessionDao: RunSessionDao
) {
    private val databases = AppwriteClient.databases()
    private val gson = Gson()

    // ==================== SIMPAN HASIL LARI ====================
    suspend fun saveRun(session: RunSession): Result<RunSession> {
        return try {
            // 1. Simpan ke Room (cache lokal dulu supaya offline tetap ada)
            runSessionDao.insert(session)

            // 2. Sync ke Appwrite Databases
            databases.createDocument(
                databaseId = AppwriteClient.DATABASE_ID,
                collectionId = AppwriteClient.RUN_COLLECTION_ID,
                documentId = session.id,
                data = session.toAppwriteMap()
            )

            // 3. Tandai sudah disync
            runSessionDao.insert(session.copy(isSynced = true))
            Result.success(session.copy(isSynced = true))

        } catch (e: AppwriteException) {
            // Kalau gagal sync, data tetap ada di lokal Room
            Result.success(session) // tidak gagal total
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ==================== AMBIL HISTORY LARI USER ====================
    fun getRunHistory(userId: String): Flow<List<RunSession>> = flow {
        // Emit dari Room dulu (cepat, offline-first)
        val localData = runSessionDao.getRunsByUser(userId)
        emit(localData)

        // Sync dari Appwrite
        try {
            val docs = databases.listDocuments(
                databaseId = AppwriteClient.DATABASE_ID,
                collectionId = AppwriteClient.RUN_COLLECTION_ID,
                queries = listOf(
                    Query.equal("userId", userId),
                    Query.orderDesc("\$createdAt"),
                    Query.limit(50)
                )
            )

            val remoteSessions = docs.documents.map { it.toRunSession() }

            // Upsert ke Room
            remoteSessions.forEach { runSessionDao.insert(it.copy(isSynced = true)) }
            emit(remoteSessions)

        } catch (e: AppwriteException) {
            // Tetap pakai data lokal kalau offline
        }
    }

    // ==================== HAPUS SESI LARI ====================
    suspend fun deleteRun(sessionId: String): Result<Unit> {
        return try {
            runSessionDao.deleteById(sessionId)
            databases.deleteDocument(
                databaseId = AppwriteClient.DATABASE_ID,
                collectionId = AppwriteClient.RUN_COLLECTION_ID,
                documentId = sessionId
            )
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ==================== HITUNG STATISTIK ====================
    suspend fun getRunStats(userId: String): RunStats {
        val runs = runSessionDao.getRunsByUser(userId)
        if (runs.isEmpty()) return RunStats()

        val totalDistanceM = runs.sumOf { it.distanceMeters }
        val totalDuration = runs.sumOf { it.durationSeconds }
        val avgPace = if (totalDistanceM > 0)
            (totalDuration / 60.0) / (totalDistanceM / 1000.0) else 0.0

        // Lari minggu ini
        val weekStart = System.currentTimeMillis() - (7 * 24 * 60 * 60 * 1000L)
        val thisWeekRuns = runs.filter { it.startTime >= weekStart }

        return RunStats(
            totalRuns = runs.size,
            totalDistanceKm = totalDistanceM / 1000.0,
            totalDurationMinutes = totalDuration / 60,
            avgPaceMinPerKm = avgPace,
            longestRunKm = runs.maxOf { it.distanceMeters } / 1000.0,
            thisWeekDistanceKm = thisWeekRuns.sumOf { it.distanceMeters } / 1000.0
        )
    }

    // ==================== HELPER KONVERSI ====================
    private fun RunSession.toAppwriteMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "title" to title,
        "startTime" to startTime,
        "endTime" to (endTime ?: 0L),
        "durationSeconds" to durationSeconds,
        "distanceMeters" to distanceMeters,
        "avgPaceMinPerKm" to avgPaceMinPerKm,
        "avgSpeedKmh" to avgSpeedKmh,
        "calories" to calories,
        "routePoints" to routePoints
    )

    private fun io.appwrite.models.Document<Map<String, Any>>.toRunSession(): RunSession =
        RunSession(
            id = id,
            userId = data["userId"] as String,
            title = data["title"] as? String ?: "Lari",
            startTime = (data["startTime"] as Number).toLong(),
            endTime = (data["endTime"] as? Number)?.toLong(),
            durationSeconds = (data["durationSeconds"] as Number).toLong(),
            distanceMeters = (data["distanceMeters"] as Number).toDouble(),
            avgPaceMinPerKm = (data["avgPaceMinPerKm"] as Number).toDouble(),
            avgSpeedKmh = (data["avgSpeedKmh"] as Number).toDouble(),
            calories = (data["calories"] as Number).toInt(),
            routePoints = data["routePoints"] as? String ?: "",
            isSynced = true
        )
}
