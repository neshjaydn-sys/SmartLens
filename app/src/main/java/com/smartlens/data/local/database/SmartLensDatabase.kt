package com.smartlens.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.smartlens.data.local.dao.CallDao
import com.smartlens.data.local.dao.ScanDao
import com.smartlens.data.local.entities.CallEntity
import com.smartlens.data.local.entities.ScanEntity

@Database(entities = [ScanEntity::class, CallEntity::class], version = 2, exportSchema = false)
@TypeConverters(Converters::class)
abstract class SmartLensDatabase : RoomDatabase() {
    abstract fun scanDao(): ScanDao
    abstract fun callDao(): CallDao
}
