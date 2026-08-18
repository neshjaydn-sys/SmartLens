package com.smartlens.di

import android.content.Context
import com.smartlens.core.constants.Constants
import androidx.room.Room
import com.smartlens.data.local.dao.CallDao
import com.smartlens.data.local.dao.ScanDao
import com.smartlens.data.local.database.SmartLensDatabase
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
    fun provideDatabase(@ApplicationContext context: Context): SmartLensDatabase {
        return Room.databaseBuilder(
            context,
            SmartLensDatabase::class.java,
            Constants.DATABASE_NAME
        ).fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun provideScanDao(database: SmartLensDatabase): ScanDao {
        return database.scanDao()
    }

    @Provides
    fun provideCallDao(database: SmartLensDatabase): CallDao {
        return database.callDao()
    }
}
