package com.bruthi.aleworld.meusgastos.feature.add.presentation.receipt

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.bruthi.aleworld.meusgastos.core.ui.R as UiR
import com.bruthi.aleworld.meusgastos.core.ui.theme.MeusGastosTheme
import com.bruthi.aleworld.meusgastos.feature.add.R
import com.bruthi.aleworld.meusgastos.feature.add.presentation.receipt.dataprovider.ReceiptScanButtonPreviewParameterProvider
import java.io.File

/**
 * Botão "Ler recibo" da barra superior de "Adicionar", já ligado à câmera e à galeria:
 * entrega a foto escolhida em [onImagePicked] (o endereço da imagem, para o leitor).
 * A câmera grava a foto num arquivo do cache do app (sempre o mesmo, trocado a cada foto).
 */
@Composable
internal fun ReceiptScanAction(
    isReading: Boolean,
    onImagePicked: (String) -> Unit,
) {
    val context = LocalContext.current
    // Guardado para sobreviver se a Activity for recriada enquanto a câmera está aberta.
    var photoUri by rememberSaveable { mutableStateOf<String?>(null) }
    val takePicture = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { saved ->
        if (saved) photoUri?.let(onImagePicked)
    }
    val pickImage = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let { onImagePicked(it.toString()) }
    }
    ReceiptScanButton(
        isReading = isReading,
        onTakePhoto = {
            val uri = newReceiptPhotoUri(context)
            photoUri = uri.toString()
            takePicture.launch(uri)
        },
        onPickFromGallery = {
            pickImage.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        },
    )
}

/**
 * Ícone de câmera que abre o menu "Tirar foto do recibo" / "Escolher da galeria"; enquanto o
 * recibo é lido ([isReading]), um indicador de progresso no lugar.
 */
@Composable
internal fun ReceiptScanButton(
    isReading: Boolean,
    onTakePhoto: () -> Unit,
    onPickFromGallery: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var menuOpen by remember { mutableStateOf(false) }
    Box(modifier) {
        if (isReading) {
            CircularProgressIndicator(
                strokeWidth = 2.dp,
                modifier = Modifier
                    .padding(12.dp)
                    .size(24.dp),
            )
        } else {
            IconButton(onClick = { menuOpen = true }) {
                Icon(painterResource(R.drawable.ic_receipt_camera), contentDescription = stringResource(UiR.string.receipt_scan))
            }
        }
        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
            DropdownMenuItem(
                text = { Text(stringResource(UiR.string.receipt_take_photo)) },
                onClick = {
                    menuOpen = false
                    onTakePhoto()
                },
            )
            DropdownMenuItem(
                text = { Text(stringResource(UiR.string.receipt_pick_from_gallery)) },
                onClick = {
                    menuOpen = false
                    onPickFromGallery()
                },
            )
        }
    }
}

/** Endereço (pelo FileProvider) do arquivo onde a câmera grava a foto do recibo. */
private fun newReceiptPhotoUri(context: Context): Uri {
    val directory = File(context.cacheDir, RECEIPTS_DIRECTORY).apply { mkdirs() }
    val file = File(directory, RECEIPT_PHOTO_FILE)
    return FileProvider.getUriForFile(context, "${context.packageName}$RECEIPTS_AUTHORITY_SUFFIX", file)
}

/** Ver o `AndroidManifest.xml` e o `res/xml/receipt_paths.xml` deste módulo. */
private const val RECEIPTS_DIRECTORY = "receipts"
private const val RECEIPT_PHOTO_FILE = "receipt.jpg"
private const val RECEIPTS_AUTHORITY_SUFFIX = ".receipts"

// region Preview

@Preview(showBackground = true)
@Composable
private fun ReceiptScanButtonPreview(
    @PreviewParameter(ReceiptScanButtonPreviewParameterProvider::class) isReading: Boolean,
) {
    MeusGastosTheme(dynamicColor = false) {
        ReceiptScanButton(isReading = isReading, onTakePhoto = {}, onPickFromGallery = {})
    }
}

// endregion
