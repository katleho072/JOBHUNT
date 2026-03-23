package com.example.jobhunt.viewmodel.viewModelFactory
// ViewModelFactory.kt
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.jobhunt.data.ApiService
import com.example.jobhunt.data.api.ApiClient
import com.example.jobhunt.data_models.AuthManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Suppress("UNCHECKED_CAST")
object ViewModelFactory {
    inline fun <reified T : ViewModel> create(
        crossinline factory: () -> T
    ): ViewModelProvider.Factory {
        return object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return factory() as T
            }
        }
    }
}



