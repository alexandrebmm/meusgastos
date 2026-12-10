package com.bruthi.aleworld.meusgastos.core.data.di

import com.bruthi.aleworld.meusgastos.core.data.security.AesGcmPasswordCipher
import com.bruthi.aleworld.meusgastos.core.data.security.AndroidKeystoreKeyProvider
import com.bruthi.aleworld.meusgastos.core.data.security.PasswordCipher
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SecurityModule {

    /** A senha da planilha é cifrada com uma chave do Android Keystore. */
    @Provides
    @Singleton
    fun providePasswordCipher(): PasswordCipher {
        val keyProvider = AndroidKeystoreKeyProvider()
        return AesGcmPasswordCipher(keyProvider::getOrCreateKey)
    }
}
