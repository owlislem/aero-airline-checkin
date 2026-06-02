package com.example.aero.flight.di

import com.example.aero.flight.retrofit.FlightApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import retrofit2.Retrofit

@Module
@InstallIn(SingletonComponent::class)
object FlightNetworkModule {
    @Provides
    @Singleton
    fun provideFlightApi(retrofit: Retrofit): FlightApi = retrofit.create(FlightApi::class.java)
}

