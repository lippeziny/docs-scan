package com.docscan.open

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.docscan.open.scan.RepositorioDigitalizacoes
import com.docscan.open.ui.ScanViewModel
import com.docscan.open.ui.TelaCamera
import com.docscan.open.ui.TelaPrincipal

class MainActivity : ComponentActivity() {

    private lateinit var viewModel: ScanViewModel

    private val pedirCamera = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedida ->
        // Se a câmera não for concedida, a tela inicial continua
        // funcionando com as digitalizações já salvas.
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel = ScanViewModel(RepositorioDigitalizacoes(this))
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            != PackageManager.PERMISSION_GRANTED
        ) {
            pedirCamera.launch(Manifest.permission.CAMERA)
        }
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    App(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun App(viewModel: ScanViewModel) {
    var naCamera by remember { mutableStateOf(false) }
    if (naCamera) {
        TelaCamera(
            aoFotografar = { bitmap ->
                viewModel.adicionarFoto(bitmap, "Documento ${System.currentTimeMillis()}")
                naCamera = false
            }
        )
    } else {
        TelaPrincipal(viewModel = viewModel, irParaCamera = { naCamera = true })
    }
}
