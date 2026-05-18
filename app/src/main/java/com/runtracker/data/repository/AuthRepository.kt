package com.runtracker.data.repository

import android.net.Uri
import com.runtracker.data.model.User
import com.runtracker.data.remote.AppwriteClient
import io.appwrite.ID
import io.appwrite.exceptions.AppwriteException
import io.appwrite.models.InputFile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor() {

    private val account = AppwriteClient.account()
    private val storage = AppwriteClient.storage()

    // ==================== LOGIN ====================
    suspend fun login(email: String, password: String): Result<User> {
        return try {
            account.createEmailPasswordSession(email, password)
            val appwriteUser = account.get()
            Result.success(appwriteUser.toUser())
        } catch (e: AppwriteException) {
            Result.failure(Exception(parseAppwriteError(e)))
        }
    }

    // ==================== REGISTER ====================
    suspend fun register(name: String, email: String, password: String): Result<User> {
        return try {
            account.create(
                userId = ID.unique(),
                email = email,
                password = password,
                name = name
            )
            // Langsung login setelah register
            account.createEmailPasswordSession(email, password)
            val appwriteUser = account.get()
            Result.success(appwriteUser.toUser())
        } catch (e: AppwriteException) {
            Result.failure(Exception(parseAppwriteError(e)))
        }
    }

    // ==================== LOGOUT ====================
    suspend fun logout(): Result<Unit> {
        return try {
            account.deleteSession("current")
            Result.success(Unit)
        } catch (e: AppwriteException) {
            Result.failure(Exception(parseAppwriteError(e)))
        }
    }

    // ==================== CEK SESSION AKTIF ====================
    suspend fun getCurrentUser(): Result<User> {
        return try {
            val appwriteUser = account.get()
            Result.success(appwriteUser.toUser())
        } catch (e: AppwriteException) {
            Result.failure(Exception("Sesi tidak aktif"))
        }
    }

    // ==================== UPDATE NAMA ====================
    suspend fun updateName(name: String): Result<User> {
        return try {
            val updated = account.updateName(name)
            Result.success(updated.toUser())
        } catch (e: AppwriteException) {
            Result.failure(Exception(parseAppwriteError(e)))
        }
    }

    // ==================== UPLOAD FOTO PROFIL ====================
    suspend fun uploadProfilePhoto(uri: Uri, context: android.content.Context): Result<String> {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri)
                ?: return Result.failure(Exception("Gagal membaca file"))

            val bytes = inputStream.readBytes()
            inputStream.close()

            val file = storage.createFile(
                bucketId = AppwriteClient.PROFILE_BUCKET_ID,
                fileId = ID.unique(),
                file = InputFile.fromBytes(
                    bytes = bytes,
                    filename = "profile_${System.currentTimeMillis()}.jpg",
                    mimeType = "image/jpeg"
                )
            )

            // URL preview foto
            val photoUrl = "${AppwriteClient.client.endpoint}/storage/buckets/" +
                    "${AppwriteClient.PROFILE_BUCKET_ID}/files/${file.id}/view" +
                    "?project=${AppwriteClient.client.config["project"]}"

            // Simpan URL ke preferences user (via account prefs)
            account.updatePrefs(prefs = mapOf("profilePhotoUrl" to photoUrl))

            Result.success(photoUrl)
        } catch (e: AppwriteException) {
            Result.failure(Exception(parseAppwriteError(e)))
        }
    }

    // ==================== HELPER ====================
    private fun io.appwrite.models.User<Map<String, Any>>.toUser(): User {
        val prefs = prefs.data
        return User(
            id = id,
            name = name,
            email = email,
            profilePhotoUrl = prefs["profilePhotoUrl"] as? String
        )
    }

    private fun parseAppwriteError(e: AppwriteException): String {
        return when (e.code) {
            401 -> "Email atau password salah"
            409 -> "Email sudah terdaftar"
            429 -> "Terlalu banyak percobaan, coba lagi nanti"
            else -> e.message ?: "Terjadi kesalahan"
        }
    }
}
