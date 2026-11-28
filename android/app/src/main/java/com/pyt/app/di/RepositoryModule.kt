package com.pyt.app.di

import com.pyt.app.data.repository.LevelRepositoryImpl
import com.pyt.app.domain.repository.LevelRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    abstract fun levelRepository(impl: LevelRepositoryImpl): LevelRepository
}
