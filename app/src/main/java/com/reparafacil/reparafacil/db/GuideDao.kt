package com.reparafacil.reparafacil.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface GuideDao {
    @Query("SELECT * FROM guides")
    fun getAllGuides(): List<GuideEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertGuides(guides: List<GuideEntity>)
}
