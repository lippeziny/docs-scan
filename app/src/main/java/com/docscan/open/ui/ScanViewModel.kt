package com.docscan.open.ui

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.docscan.open.ocr.ReconhecedorTexto
import com.docscan.open.scan.CantosDocumento
import com.docscan.open.scan.Digitalizacao
import com.docscan.open.scan.FiltroDocumento
import com.docscan.open.scan.ProcessadorImagem
import com.docscan.open.scan.RepositorioDigitalizacoes
import com.docscan.open.scan.TipoDocumento
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class EstadoApp(
    val digitalizacoes: List<Digitalizacao> = emptyList(),
    val selecionada: Digitalizacao? = null,
    val filtro: FiltroDocumento = FiltroDocumento.ORIGINAL,
    val processando: Boolean = false,
    val mensagem: String? = null
)

class ScanViewModel(private val repositorio: RepositorioDigitalizacoes) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoApp())
    val estado: StateFlow<EstadoApp> = _estado.asStateFlow()

    init {
        recarregar()
    }

    fun recarregar() {
        _estado.value = _estado.value.copy(digitalizacoes = repositorio.listar())
    }

    fun selecionar(digitalizacao: Digitalizacao?) {
        _estado.value = _estado.value.copy(selecionada = digitalizacao)
    }

    fun escolherFiltro(filtro: FiltroDocumento) {
        _estado.value = _estado.value.copy(filtro = filtro)
    }

    /** Salva a foto tirada e roda o OCR em segundo plano. */
    fun adicionarFoto(bitmap: Bitmap, titulo: String) {
        viewModelScope.launch {
            _estado.value = _estado.value.copy(processando = true)
            val nova = withContext(Dispatchers.IO) {
                repositorio.novaDigitalizacao(bitmap, titulo)
            }
            val texto = withContext(Dispatchers.Default) {
                ReconhecedorTexto.reconhecer(bitmap)
            }
            val tipo = ReconhecedorTexto.classificar(texto)
            val comTexto = withContext(Dispatchers.IO) {
                repositorio.salvarTexto(nova, texto)
            }
            _estado.value = _estado.value.copy(
                digitalizacoes = repositorio.listar(),
                selecionada = comTexto.copy(tipo = tipo),
                processando = false,
                mensagem = "Texto reconhecido. Tipo detectado: ${nomeTipo(tipo)}."
            )
        }
    }

    /** Aplica recorte + filtro e guarda a versão processada. */
    fun processarFoto(cantos: CantosDocumento = CantosDocumento.padrao()) {
        val atual = _estado.value.selecionada ?: return
        viewModelScope.launch {
            _estado.value = _estado.value.copy(processando = true)
            val processada = withContext(Dispatchers.Default) {
                val original = ProcessadorImagem.carregar(atual.fotoOriginal) ?: return@withContext null
                val corrigida = ProcessadorImagem.corrigirPerspectiva(original, cantos)
                ProcessadorImagem.aplicarFiltro(corrigida, _estado.value.filtro)
            }
            if (processada != null) {
                val atualizada = withContext(Dispatchers.IO) {
                    repositorio.salvarProcessada(atual, processada)
                }
                _estado.value = _estado.value.copy(
                    selecionada = atualizada,
                    digitalizacoes = repositorio.listar(),
                    processando = false,
                    mensagem = "Foto processada. A foto original continua salva."
                )
            } else {
                _estado.value = _estado.value.copy(processando = false, mensagem = "Não consegui ler a foto.")
            }
        }
    }

    fun limparMensagem() {
        _estado.value = _estado.value.copy(mensagem = null)
    }

    private fun nomeTipo(tipo: TipoDocumento): String = when (tipo) {
        TipoDocumento.TABELA -> "tabela"
        TipoDocumento.SLIDES -> "slides"
        TipoDocumento.APOSTILA -> "apostila"
        TipoDocumento.TEXTO -> "texto"
    }
}
