package com.bruthi.aleworld.meusgastos.core.network.di

import com.bruthi.aleworld.meusgastos.core.network.AppsScriptApiService
import com.bruthi.aleworld.meusgastos.core.network.AppsScriptConfig
import com.bruthi.aleworld.meusgastos.core.network.AppsScriptHtmlResponseException
import com.bruthi.aleworld.meusgastos.core.network.BuildConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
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
    fun provideOkHttpClient(appsScriptConfig: AppsScriptConfig): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BASIC
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
        return OkHttpClient.Builder()
            .followRedirects(true)
            .addInterceptor(execUrlInterceptor(appsScriptConfig))
            .addInterceptor(htmlResponseInterceptor())
            .addInterceptor(logging)
            .build()
    }

    /**
     * Troca o endereço de cada requisição pela URL em uso agora ([AppsScriptConfig.execUrl]),
     * mantendo os parâmetros (ex.: `?token=...&month=...`). Assim, mudar a URL nas
     * Configurações vale na hora, sem recriar o Retrofit (cuja base URL é fixa).
     */
    private fun execUrlInterceptor(appsScriptConfig: AppsScriptConfig) = Interceptor { chain ->
        val original = chain.request()
        val target = appsScriptConfig.execUrl.toHttpUrlOrNull()
            ?: return@Interceptor chain.proceed(original)
        val url = target.newBuilder().apply {
            original.url.queryParameterNames.forEach { name ->
                original.url.queryParameterValues(name).forEach { value ->
                    addQueryParameter(name, value)
                }
            }
        }.build()
        chain.proceed(original.newBuilder().url(url).build())
    }

    /**
     * Recusa respostas em HTML (tela de login do Google, página de erro, implantação
     * inexistente) com [AppsScriptHtmlResponseException], para o app mostrar uma mensagem
     * que explique o problema em vez de um erro de leitura de JSON. Olha o Content-Type e,
     * por garantia, o começo do corpo ("<"). Como é um interceptor de aplicação, vê a
     * resposta final, depois dos redirecionamentos do Apps Script.
     */
    private fun htmlResponseInterceptor() = Interceptor { chain ->
        val response = chain.proceed(chain.request())
        val isHtmlType = response.body?.contentType()?.subtype.equals("html", ignoreCase = true)
        val startsLikeHtml = response.peekBody(HTML_SNIFF_BYTES).string()
            .trimStart()
            .startsWith("<")
        if (isHtmlType || startsLikeHtml) {
            val code = response.code
            response.close()
            throw AppsScriptHtmlResponseException(httpCode = code)
        }
        response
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
     * Base do Retrofit: só precisa ser uma URL válida terminada em "/", com o path
     * relativo ("exec") declarado no [AppsScriptApiService]. O endereço real de cada
     * requisição é definido pelo interceptor (ver [execUrlInterceptor]).
     *
     * Sem URL no `local.properties`, cai num placeholder sintaticamente válido; quem chama
     * a API verifica [AppsScriptConfig.isConfigured] antes.
     */
    private fun appsScriptBaseUrl(): String {
        val execUrl = BuildConfig.APPS_SCRIPT_EXEC_URL
        if (execUrl.isBlank()) return PLACEHOLDER_BASE_URL
        return if (execUrl.endsWith("exec")) execUrl.removeSuffix("exec") else execUrl
    }

    /** Bytes lidos do começo da resposta para reconhecer HTML. */
    private const val HTML_SNIFF_BYTES = 64L

    private const val PLACEHOLDER_BASE_URL = "https://script.google.com/macros/s/not-configured/"
}
