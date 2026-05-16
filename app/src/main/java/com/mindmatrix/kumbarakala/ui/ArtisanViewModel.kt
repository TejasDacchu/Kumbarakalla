package com.mindmatrix.kumbarakala.ui

import androidx.lifecycle.*
import com.mindmatrix.kumbarakala.data.Artisan
import com.mindmatrix.kumbarakala.data.ArtisanRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class ArtisanViewModel(private val repository: ArtisanRepository) : ViewModel() {

    val artisan: Flow<Artisan?> = repository.artisan

    fun insert(artisan: Artisan) = viewModelScope.launch(Dispatchers.IO) {
        repository.insert(artisan)
    }
}

class ArtisanViewModelFactory(private val repository: ArtisanRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ArtisanViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ArtisanViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
