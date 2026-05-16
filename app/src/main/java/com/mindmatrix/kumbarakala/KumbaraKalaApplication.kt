package com.mindmatrix.kumbarakala

import android.app.Application
import com.mindmatrix.kumbarakala.data.AppDatabase
import com.mindmatrix.kumbarakala.data.ProductRepository
import com.mindmatrix.kumbarakala.data.ArtisanRepository

class KumbaraKalaApplication : Application() {
    val database by lazy { AppDatabase.getDatabase(this) }
    val productRepository by lazy { ProductRepository(database.productDao()) }
    val artisanRepository by lazy { ArtisanRepository(database.artisanDao()) }
}
