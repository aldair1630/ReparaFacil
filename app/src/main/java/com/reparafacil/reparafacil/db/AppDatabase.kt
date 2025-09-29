package com.reparafacil.reparafacil.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [GuideEntity::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun guideDao(): GuideDao
}
