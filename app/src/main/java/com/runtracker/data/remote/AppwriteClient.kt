package com.runtracker.data.remote

import android.content.Context
import com.runtracker.BuildConfig
import io.appwrite.Client
import io.appwrite.services.Account
import io.appwrite.services.Databases
import io.appwrite.services.Storage

/**
 * Singleton konfigurasi Appwrite SDK
 * Endpoint dan ID diambil dari BuildConfig (build.gradle.kts)
 */
object AppwriteClient {
    lateinit var client: Client
        private set

    fun initialize(context: Context) {
        client = Client(context)
            .setEndpoint(BuildConfig.APPWRITE_ENDPOINT)
            .setProject(BuildConfig.APPWRITE_PROJECT_ID)
            .setSelfSigned(false) // Ubah ke true jika pakai self-hosted dengan SSL custom
    }

    // Services yang tersedia
    fun account(): Account = Account(client)
    fun databases(): Databases = Databases(client)
    fun storage(): Storage = Storage(client)

    // Konstanta ID collection & bucket
    const val DATABASE_ID = BuildConfig.APPWRITE_DATABASE_ID
    const val RUN_COLLECTION_ID = BuildConfig.APPWRITE_RUN_COLLECTION_ID
    const val PROFILE_BUCKET_ID = BuildConfig.APPWRITE_PROFILE_BUCKET_ID
}
