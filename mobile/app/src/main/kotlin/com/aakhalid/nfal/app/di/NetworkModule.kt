package com.aakhalid.nfal.app.di

import com.aakhalid.nfal.app.BuildConfig
import com.aakhalid.nfal.app.data.preferences.AppPreferences
import com.aakhalid.nfal.app.data.remote.NfalApiService
import com.aakhalid.nfal.app.data.remote.buildOkHttpClient
import com.aakhalid.nfal.app.data.remote.buildRetrofit
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideOkHttpClient(prefs: AppPreferences): OkHttpClient =
        buildOkHttpClient(prefs, debug = BuildConfig.DEBUG)

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit =
        buildRetrofit(okHttpClient)

    @Provides
    @Singleton
    fun provideApiService(retrofit: Retrofit): NfalApiService =
        retrofit.create(NfalApiService::class.java)
}
