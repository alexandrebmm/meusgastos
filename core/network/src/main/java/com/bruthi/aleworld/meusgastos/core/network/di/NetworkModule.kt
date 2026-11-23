package com.bruthi.aleworld.meusgastos.core.network.di

import com.bruthi.aleworld.meusgastos.core.network.AppsScriptApiService
import com.bruthi.aleworld.meusgastos.core.network.AppsScriptConfig
import com.bruthi.aleworld.meusgastos.core.network.BuildConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideAppsScriptConfig(): AppsScriptConfig = AppsScriptConfig(
        execUrl = BuildConfig.APPS_SCRIPT_EXEC_URL,
        sharedSecret = BuildConfig.APPS_SCRIPT_SHARED_SECRET,
    )

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BASIC
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
        return OkHttpClient.Builder()
            .followRedirects(true)
            .addInterceptor(logging)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl(appsScriptBaseUrl())
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    @Provides
    @Singleton
    fun provideAppsScriptApiService(retrofit: Retrofit): AppsScriptApiService =
        retrofit.create(AppsScriptApiService::class.java)

    /**
     * [BuildConfig.APPS_SCRIPT_EXEC_URL] é a URL de implantação completa, terminada em
     * "exec" (formato exibido pelo próprio Apps Script). O Retrofit exige uma base
     * terminada em "/" com o path relativo ("exec") declarado no [AppsScriptApiService].
     *
     * Se ainda não configurada, cai num placeholder sintaticamente válido: o Retrofit
     * exige uma base URL válida para ser construído, mas o [AppsScriptApiService] nunca
     * chega a ser chamado nesse caso - o SheetsSyncWorker (em `:core:data`)
     * verifica [BuildConfig.APPS_SCRIPT_EXEC_URL] em branco antes de sincronizar.
     */
    private fun appsScriptBaseUrl(): String {
        val execUrl = BuildConfig.APPS_SCRIPT_EXEC_URL
        if (execUrl.isBlank()) return PLACEHOLDER_BASE_URL
        return if (execUrl.endsWith("exec")) execUrl.removeSuffix("exec") else execUrl
    }

    private const val PLACEHOLDER_BASE_URL = "https://script.google.com/macros/s/not-configured/"
}
