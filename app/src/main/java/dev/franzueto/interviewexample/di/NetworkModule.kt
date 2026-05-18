package dev.franzueto.interviewexample.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.franzueto.interviewexample.data.network.ConnectivityNetworkMonitor
import dev.franzueto.interviewexample.data.network.NetworkMonitor
import dev.franzueto.interviewexample.data.remote.FakeTodoApiService
import dev.franzueto.interviewexample.data.remote.TodoApiService
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class NetworkModule {

    @Binds
    @Singleton
    abstract fun bindTodoApiService(impl: FakeTodoApiService): TodoApiService

    @Binds
    @Singleton
    abstract fun bindNetworkMonitor(impl: ConnectivityNetworkMonitor): NetworkMonitor
}
