package com.riezki.attendanceapp.core.di

import android.app.Application
import android.content.Context
import com.google.android.gms.location.LocationServices
import com.riezki.attendanceapp.core.data.LocationService
import com.riezki.attendanceapp.core.data.LocationServiceImpl
import com.riezki.attendanceapp.domain.GetCurrentLocationUseCase
import com.riezki.attendanceapp.domain.GetLastLocationUseCase
import com.riezki.attendanceapp.domain.GetLocationsUpdateUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Singleton
    @Provides
    fun provideLocationService(
        @ApplicationContext context: Context,
    ): LocationService {
        return LocationServiceImpl(
            context,
            LocationServices.getFusedLocationProviderClient(context)
        )
    }

    @Singleton
    @Provides
    fun provideCurrentLocUseCase(locationService: LocationService) : GetCurrentLocationUseCase {
        return GetCurrentLocationUseCase(locationService)
    }

    @Singleton
    @Provides
    fun provideLocationsUpdateUseCase(locationService: LocationService) : GetLocationsUpdateUseCase {
        return GetLocationsUpdateUseCase(locationService)
    }

    @Singleton
    @Provides
    fun provideGetLastLocationUseCase(locationService: LocationService) : GetLastLocationUseCase {
        return GetLastLocationUseCase(locationService)
    }
}