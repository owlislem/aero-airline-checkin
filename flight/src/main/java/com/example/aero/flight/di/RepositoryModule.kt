package com.example.aero.flight.di

import com.example.aero.core.repository.FlightProvider
import com.example.aero.flight.repository.FlightRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    abstract fun bindFlightProvider(impl: FlightRepository): FlightProvider
}