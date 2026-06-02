package com.example.aero.flight.di

import android.content.Context
import androidx.room.Room
import com.example.aero.flight.room.AppDatabase
import com.example.aero.flight.room.AppDatabase.Companion.MIGRATION_1_2
import com.example.aero.flight.room.TripDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "aero_check_in.db")
            .addMigrations(MIGRATION_1_2)
            .build()

    @Provides
    fun provideTripDao(db: AppDatabase): TripDao = db.tripDao()
}
