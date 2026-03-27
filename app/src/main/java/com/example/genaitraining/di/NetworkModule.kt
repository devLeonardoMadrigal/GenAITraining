package com.example.genaitraining.di

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.network.okHttpClient
import com.example.genaitraining.data.repository.SnowtoothRepositoryImpl
import com.example.genaitraining.domain.repository.SnowtoothRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideApolloClient(): ApolloClient {
        return ApolloClient.Builder()
            .serverUrl("https://snowtooth.moonhighway.com/")
            .build()
    }

    @Provides
    @Singleton
    fun provideSnowtoothRepository(repository: SnowtoothRepositoryImpl): SnowtoothRepository {
        return repository
    }
}
