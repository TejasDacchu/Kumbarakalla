package com.mindmatrix.kumbarakala.data

import kotlinx.coroutines.flow.Flow

class ArtisanRepository(private val artisanDao: ArtisanDao) {
    val artisan: Flow<Artisan?> = artisanDao.getArtisan()

    suspend fun insert(artisan: Artisan) {
        artisanDao.insertArtisan(artisan)
    }
}
