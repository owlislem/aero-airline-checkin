package com.example.aero.boardingpass.di

import com.example.aero.boardingpass.retrofit.BoardingPassApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import retrofit2.Retrofit

@Module
@InstallIn(SingletonComponent::class)
object BoardingPassNetworkModule {
    @Provides
    @Singleton
    fun provideBoardingPassApi(retrofit: Retrofit): BoardingPassApi =
        retrofit.create(BoardingPassApi::class.java)
}
