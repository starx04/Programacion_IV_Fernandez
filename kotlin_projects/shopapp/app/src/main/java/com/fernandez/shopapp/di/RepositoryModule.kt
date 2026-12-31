package com.fernandez.shopapp.di

import com.fernandez.shopapp.data.repository.AuthRepositoryImpl
import com.fernandez.shopapp.data.repository.CategoryRepositoryImpl
import com.fernandez.shopapp.data.repository.OrderRepositoryImpl
import com.fernandez.shopapp.data.repository.ProductRepositoryImpl
import com.fernandez.shopapp.data.repository.UserRepositoryImpl
import com.fernandez.shopapp.domain.repository.AuthRepository
import com.fernandez.shopapp.domain.repository.CategoryRepository
import com.fernandez.shopapp.domain.repository.OrderRepository
import com.fernandez.shopapp.domain.repository.ProductRepository
import com.fernandez.shopapp.domain.repository.UserRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** Une cada interfaz del dominio con su implementación de la capa data. */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds @Singleton
    abstract fun bindCategoryRepository(impl: CategoryRepositoryImpl): CategoryRepository

    @Binds @Singleton
    abstract fun bindProductRepository(impl: ProductRepositoryImpl): ProductRepository

    @Binds @Singleton
    abstract fun bindOrderRepository(impl: OrderRepositoryImpl): OrderRepository

    @Binds @Singleton
    abstract fun bindUserRepository(impl: UserRepositoryImpl): UserRepository
}
