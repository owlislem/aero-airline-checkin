package com.example.aero.checkin.di

import com.example.aero.checkin.retrofit.CheckInApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import retrofit2.Retrofit

@Module
@InstallIn(SingletonComponent::class)
object CheckInNetworkModule {
    @Provides
    @Singleton
    fun provideCheckInApi(retrofit: Retrofit): CheckInApi = retrofit.create(CheckInApi::class.java)
}

