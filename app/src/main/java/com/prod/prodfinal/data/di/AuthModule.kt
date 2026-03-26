package com.prod.prodfinal.data.di

import com.prod.prodfinal.data.repository.RemoteAuthRepositoryImpl
import com.prod.prodfinal.domain.repository.AuthRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AuthModule {
    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: RemoteAuthRepositoryImpl): AuthRepository
}
