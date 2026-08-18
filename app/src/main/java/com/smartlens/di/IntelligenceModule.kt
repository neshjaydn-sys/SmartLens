package com.smartlens.di

import com.smartlens.data.intelligence.MlKitImageExtractor
import com.smartlens.domain.intelligence.ImageExtractor
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class IntelligenceModule {

    @Binds
    @Singleton
    abstract fun bindImageExtractor(
        mlKitImageExtractor: MlKitImageExtractor
    ): ImageExtractor
}
