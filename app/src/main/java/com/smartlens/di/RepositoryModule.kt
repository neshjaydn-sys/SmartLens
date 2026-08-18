package com.smartlens.di

import com.smartlens.data.repository.AuthRepositoryImpl
import com.smartlens.data.repository.CallRepositoryImpl
import com.smartlens.data.repository.OnboardingRepositoryImpl
import com.smartlens.data.repository.ScanRepositoryImpl
import com.smartlens.domain.repository.AuthRepository
import com.smartlens.domain.repository.CallRepository
import com.smartlens.domain.repository.OnboardingRepository
import com.smartlens.domain.repository.ScanRepository
import com.smartlens.data.repository.ShieldRepositoryImpl
import com.smartlens.domain.repository.ShieldRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindScanRepository(
        scanRepositoryImpl: ScanRepositoryImpl
    ): ScanRepository

    @Binds
    @Singleton
    abstract fun bindCallRepository(
        callRepositoryImpl: CallRepositoryImpl
    ): CallRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        authRepositoryImpl: AuthRepositoryImpl
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindOnboardingRepository(
        onboardingRepositoryImpl: OnboardingRepositoryImpl
    ): OnboardingRepository

    @Binds
    @Singleton
    abstract fun bindShieldRepository(
        shieldRepositoryImpl: ShieldRepositoryImpl
    ): ShieldRepository
}
