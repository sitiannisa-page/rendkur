package com.runtracker.di

import android.content.Context
import androidx.room.Room
import com.runtracker.data.room.RunSessionDao
import com.runtracker.data.room.RunTrackerDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): RunTrackerDatabase {
        return Room.databaseBuilder(
            context,
            RunTrackerDatabase::class.java,
            RunTrackerDatabase.DATABASE_NAME
        ).build()
    }

    @Provides
    fun provideRunSessionDao(db: RunTrackerDatabase): RunSessionDao = db.runSessionDao()
}
