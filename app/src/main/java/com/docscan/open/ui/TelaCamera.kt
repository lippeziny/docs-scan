package com.docscan.open.ui

import android.graphics.Bitmap
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import java.io.File

/**
 * Tela da câmera (CameraX). O botão fotografa e devolve o Bitmap,
 * sem enviar nada para nenhum servidor.
 */
@Composable
fun TelaCamera(aoFotografar: (Bitmap) -> Unit, modifier: Modifier = Modifier) {
    val contexto = LocalContext.current
    val cicloVida = LocalLifecycleOwner.current
    val captura = remember { ImageCapture.Builder().build() }
    val visualizacao = remember { PreviewView(contexto) }

    Box(modifier = modifier.fillMaxSize()) {
        AndroidView(
            factory = { visualizacao },
            modifier = Modifier.fillMaxSize()
        ) {
            val provedorFuturo = ProcessCameraProvider.getInstance(contexto)
            provedorFuturo.addListener({
                val provedor = provedorFuturo.get()
                val previa = Preview.Builder().build().also {
                    it.setSurfaceProvider(visualizacao.surfaceProvider)
                }
                try {
                    provedor.unbindAll()
                    provedor.bindToLifecycle(
                        cicloVida, CameraSelector.DEFAULT_BACK_CAMERA, previa, captura
                    )
                } catch (_: Exception) {
                    // Sem câmera disponível: a tela fica vazia e o usuário
                    // pode importar uma foto da galeria na tela inicial.
                }
            }, ContextCompat.getMainExecutor(contexto))
        }

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
        Button(
            onClick = {
                val arquivo = File.createTempFile("foto-", ".jpg", contexto.cacheDir)
                val opcoes = ImageCapture.OutputFileOptions.Builder(arquivo).build()
                captura.takePicture(
                    opcoes,
                    ContextCompat.getMainExecutor(contexto),
                    object : ImageCapture.OnImageSavedCallback {
                        override fun onImageSaved(resultados: ImageCapture.OutputFileResults) {
                            val bitmap = android.graphics.BitmapFactory.decodeFile(arquivo.absolutePath)
                            if (bitmap != null) aoFotografar(bitmap)
                        }
                        override fun onError(excecao: ImageCaptureException) {
                            // Erro de captura: nada a fazer aqui, o usuário pode tentar de novo.
                        }
                    }
                )
            },
            modifier = Modifier.padding(bottom = 32.dp)
        ) {
            Text("Fotografar documento")
        }
        }
    }
}
