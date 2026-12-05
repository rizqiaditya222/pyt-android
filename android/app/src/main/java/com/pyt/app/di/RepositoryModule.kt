package com.pyt.app.di

import com.pyt.app.data.kirim.PenjadwalKirim
import com.pyt.app.data.kirim.PenjadwalKirimWorkManager
import com.pyt.app.data.pengingat.PenjadwalPengingatWorkManager
import com.pyt.app.data.repository.AuthRepositoryImpl
import com.pyt.app.data.repository.GamifikasiRepositoryImpl
import com.pyt.app.data.repository.LatihanRepositoryImpl
import com.pyt.app.data.repository.KatalogRepositoryImpl
import com.pyt.app.data.repository.LevelRepositoryImpl
import com.pyt.app.data.repository.ProgresRepositoryImpl
import com.pyt.app.data.repository.SesiRepositoryImpl
import com.pyt.app.domain.repository.AuthRepository
import com.pyt.app.domain.repository.GamifikasiRepository
import com.pyt.app.domain.repository.LatihanRepository
import com.pyt.app.domain.repository.KatalogRepository
import com.pyt.app.domain.repository.LevelRepository
import com.pyt.app.domain.repository.PenjadwalPengingat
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
    abstract fun katalogRepository(impl: KatalogRepositoryImpl): KatalogRepository

    @Binds
    abstract fun progresRepository(impl: ProgresRepositoryImpl): ProgresRepository

    @Binds
    abstract fun sesiRepository(impl: SesiRepositoryImpl): SesiRepository

    @Binds
    abstract fun authRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    abstract fun gamifikasiRepository(impl: GamifikasiRepositoryImpl): GamifikasiRepository

    @Binds
    abstract fun latihanRepository(impl: LatihanRepositoryImpl): LatihanRepository

    @Binds
    abstract fun penjadwalPengingat(impl: PenjadwalPengingatWorkManager): PenjadwalPengingat

    @Binds
    abstract fun penjadwalKirim(impl: PenjadwalKirimWorkManager): PenjadwalKirim
}
