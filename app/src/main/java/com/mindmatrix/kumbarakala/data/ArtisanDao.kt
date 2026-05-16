package com.mindmatrix.kumbarakala.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ArtisanDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertArtisan(artisan: Artisan)

    @Query("SELECT * FROM artisan WHERE id = 1")
    fun getArtisan(): Flow<Artisan?>
}
