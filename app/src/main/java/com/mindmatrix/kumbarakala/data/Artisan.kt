package com.mindmatrix.kumbarakala.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "artisan")
data class Artisan(
    @PrimaryKey val id: Int = 1,
    val fullName: String,
    val village: String,
    val district: String,
    val generation: String,
    val contact: String,
    val bio: String,
    val photoPath: String
)
