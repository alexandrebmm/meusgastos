package com.bruthi.aleworld.meusgastos.feature.add.data.receipt

import android.content.Context
import android.net.Uri
import android.util.Log
import com.bruthi.aleworld.meusgastos.core.data.di.IoDispatcher
import com.bruthi.aleworld.meusgastos.feature.add.domain.repository.ReceiptTextReader
import com.google.android.gms.tasks.Task
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext

/**
 * Lê o texto da foto com o reconhecimento de texto do ML Kit (modelo embutido no app:
 * funciona sem internet). A rotação da foto (EXIF) é respeitada.
 */
@Singleton
class MlKitReceiptTextReader @Inject constructor(
    @ApplicationContext private val context: Context,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : ReceiptTextReader {

    override suspend fun readRows(imageUri: String): List<String>? = withContext(ioDispatcher) {
        val image = try {
            InputImage.fromFilePath(context, Uri.parse(imageUri))
        } catch (e: IOException) {
            Log.e(TAG, "Não foi possível abrir a foto do recibo", e)
            return@withContext null
        }
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        try {
            val text = recognizer.process(image).await()
            val lines = text.textBlocks.flatMap { it.lines }.mapNotNull { line ->
                val box = line.boundingBox ?: return@mapNotNull null
                RecognizedLine(line.text, box.left, box.top, box.right, box.bottom)
            }
            groupIntoRows(lines)
        } catch (e: Exception) {
            Log.e(TAG, "Falha ao ler o texto do recibo", e)
            null
        } finally {
            recognizer.close()
        }
    }

    private suspend fun <T> Task<T>.await(): T = suspendCancellableCoroutine { continuation ->
        addOnSuccessListener { continuation.resume(it) }
        addOnFailureListener { continuation.resumeWithException(it) }
        addOnCanceledListener { continuation.cancel() }
    }

    private companion object {
        const val TAG = "MlKitReceiptTextReader"
    }
}
