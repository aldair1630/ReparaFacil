package com.reparafacil.reparafacil.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "guides")
data class GuideEntity(
    @PrimaryKey val id: String,
    val title: String,
    val content: String
)
