package com.pyt.app.di

import com.pyt.app.data.repository.KatalogLokalRepository
import com.pyt.app.data.repository.LevelRepositoryImpl
import com.pyt.app.data.repository.ProgresMemoriRepository
import com.pyt.app.data.repository.SesiMemoriRepository
import com.pyt.app.domain.repository.KatalogRepository
import com.pyt.app.domain.repository.LevelRepository
import com.pyt.app.domain.repository.ProgresRepository
import com.pyt.app.domain.repository.SesiRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    abstract fun levelRepository(impl: LevelRepositoryImpl): LevelRepository

    @Binds
    abstract fun katalogRepository(impl: KatalogLokalRepository): KatalogRepository

    @Binds
    abstract fun progresRepository(impl: ProgresMemoriRepository): ProgresRepository

    @Binds
    abstract fun sesiRepository(impl: SesiMemoriRepository): SesiRepository
}
