package com.bruthi.aleworld.meusgastos.feature.add.domain.repository

/** Lê o texto da foto de um recibo, no próprio celular. */
interface ReceiptTextReader {

    /**
     * Linhas de texto da imagem em [imageUri], de cima para baixo (cada linha da esquerda
     * para a direita, juntando as colunas que estão na mesma altura). Null se não der para
     * abrir a imagem ou ler o texto.
     */
    suspend fun readRows(imageUri: String): List<String>?
}
