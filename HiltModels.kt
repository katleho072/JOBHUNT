package com.example.jobhunt.hilt_models

import com.example.jobhunt.repository.FakeJobHunterRepository
import com.example.jobhunt.repository.JobHunterRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideJobHunterRepository(): JobHunterRepository {
        return FakeJobHunterRepository()
    }
}
