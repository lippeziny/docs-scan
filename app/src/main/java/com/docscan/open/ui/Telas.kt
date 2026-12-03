package com.docscan.open.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.docscan.open.export.Exportador
import com.docscan.open.export.ExportadorOffice
import com.docscan.open.scan.Digitalizacao
import com.docscan.open.scan.FiltroDocumento
import com.docscan.open.scan.TipoDocumento
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun TelaPrincipal(viewModel: ScanViewModel, irParaCamera: () -> Unit) {
    val estado by viewModel.estado.collectAsState()
    val selecionada = estado.selecionada
    if (selecionada != null) {
        TelaDetalhe(viewModel = viewModel, digitalizacao = selecionada)
        return
    }
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("DocScan Open")
        Text("Fotografe um documento e recrie-o em arquivo digital. Tudo fica só no aparelho.")
        Spacer(Modifier.height(16.dp))
        Button(onClick = irParaCamera, modifier = Modifier.fillMaxWidth()) {
            Text("Fotografar documento")
        }
        Spacer(Modifier.height(16.dp))
        Text("Minhas digitalizações")
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(estado.digitalizacoes) { item ->
                Card(modifier = Modifier.fillMaxWidth().clickable { viewModel.selecionar(item) }) {
                    Column(Modifier.padding(12.dp)) {
                        Text(item.titulo)
                        Text("Foto original sempre salva", modifier = Modifier.padding(top = 4.dp))
                    }
                }
            }
        }
        estado.mensagem?.let { Text(it, modifier = Modifier.padding(top = 12.dp)) }
    }
}

@Composable
fun TelaDetalhe(viewModel: ScanViewModel, digitalizacao: Digitalizacao) {
    val estado by viewModel.estado.collectAsState()
    val contexto = LocalContext.current
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        val foto = digitalizacao.fotoProcessada ?: digitalizacao.fotoOriginal
        AsyncImage(
            model = foto,
            contentDescription = "Documento digitalizado",
            modifier = Modifier.fillMaxWidth().height(320.dp)
        )
        Spacer(Modifier.height(12.dp))
        Text("Filtro")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FiltroDocumento.values().forEach { filtro ->
                OutlinedButton(onClick = {
                    viewModel.escolherFiltro(filtro)
                    viewModel.processarFoto()
                }) { Text(filtro.rotulo) }
            }
        }
        Spacer(Modifier.height(12.dp))
        Text("Tipo detectado: ${nomeTipo(digitalizacao.tipo)}")
        Text("Exportação sugerida: ${Exportador.exportacaoSugerida(digitalizacao.tipo)}")
        Spacer(Modifier.height(12.dp))
        Text("Exportar")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { exportar(contexto, viewModel, digitalizacao, "xlsx") }) { Text("Excel") }
            Button(onClick = { exportar(contexto, viewModel, digitalizacao, "docx") }) { Text("Word") }
            Button(onClick = { exportar(contexto, viewModel, digitalizacao, "pptx") }) { Text("Slides") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
            Button(onClick = { exportar(contexto, viewModel, digitalizacao, "pdf") }) { Text("PDF") }
            Button(onClick = { exportar(contexto, viewModel, digitalizacao, "jpg") }) { Text("JPG") }
            Button(onClick = { exportar(contexto, viewModel, digitalizacao, "txt") }) { Text("TXT") }
        }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = { viewModel.selecionar(null) }) { Text("Voltar") }
        estado.mensagem?.let { Text(it, modifier = Modifier.padding(top = 12.dp)) }
    }
}

private fun nomeTipo(tipo: TipoDocumento?): String = when (tipo) {
    TipoDocumento.TABELA -> "tabela"
    TipoDocumento.SLIDES -> "slides"
    TipoDocumento.APOSTILA -> "apostila"
    else -> "texto"
}

private fun exportar(
    contexto: android.content.Context,
    viewModel: ScanViewModel,
    digitalizacao: Digitalizacao,
    formato: String
) {
    CoroutineScope(Dispatchers.IO).launch {
        val resultado = when (formato) {
            "xlsx" -> ExportadorOffice.exportarExcel(contexto, digitalizacao)
            "docx" -> ExportadorOffice.exportarDocx(contexto, digitalizacao)
            "pptx" -> ExportadorOffice.exportarPptx(contexto, digitalizacao)
            "pdf" -> Exportador.exportarPdf(contexto, digitalizacao)
            "txt" -> Exportador.exportarTexto(contexto, digitalizacao)
            else -> Exportador.exportarImagem(contexto, digitalizacao)
        }
        withContext(Dispatchers.Main) {
            val uri: Uri = FileProvider.getUriForFile(
                contexto, "com.docscan.open.fileprovider", resultado.arquivo
            )
            val intencao = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "*/*")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            contexto.startActivity(Intent.createChooser(intencao, "Abrir arquivo"))
        }
    }
}
