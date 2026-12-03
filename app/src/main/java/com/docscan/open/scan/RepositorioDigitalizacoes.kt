package com.docscan.open.scan

import android.content.Context
import android.graphics.Bitmap
import java.io.File

/**
 * Guarda as digitalizações só no aparelho, em arquivos comuns.
 *
 * Estrutura por digitalização:
 *   scans/<id>/original.jpg     — a foto como foi tirada, nunca apagada
 *   scans/<id>/processada.jpg   — recorte com filtro, pode ser refeito
 *   scans/<id>/texto.txt        — texto reconhecido pelo OCR
 */
class RepositorioDigitalizacoes(context: Context) {

    private val pastaBase = File(context.filesDir, "scans").apply { mkdirs() }

    fun novaDigitalizacao(origem: Bitmap, titulo: String): Digitalizacao {
        val id = ProcessadorImagem.novoId()
        val pasta = File(pastaBase, id).apply { mkdirs() }
        val original = File(pasta, "original.jpg")
        ProcessadorImagem.salvar(origem, original)
        return Digitalizacao(
            id = id,
            titulo = titulo.ifBlank { "Documento" },
            fotoOriginal = original,
            fotoProcessada = null,
            tipo = null,
            textoOcr = "",
            criadoEmMillis = System.currentTimeMillis()
        )
    }

    fun salvarProcessada(digitalizacao: Digitalizacao, processada: Bitmap): Digitalizacao {
        val destino = File(digitalizacao.fotoOriginal.parentFile, "processada.jpg")
        ProcessadorImagem.salvar(processada, destino)
        return digitalizacao.copy(fotoProcessada = destino)
    }

    fun salvarTexto(digitalizacao: Digitalizacao, texto: String): Digitalizacao {
        File(digitalizacao.fotoOriginal.parentFile, "texto.txt").writeText(texto)
        return digitalizacao.copy(textoOcr = texto)
    }

    fun listar(): List<Digitalizacao> {
        return pastaBase.listFiles()
            ?.sortedByDescending { it.lastModified() }
            ?.mapNotNull { pasta ->
                val original = File(pasta, "original.jpg")
                if (!original.exists()) return@mapNotNull null
                val processada = File(pasta, "processada.jpg").takeIf { it.exists() }
                val texto = File(pasta, "texto.txt").takeIf { it.exists() }?.readText().orEmpty()
                Digitalizacao(
                    id = pasta.name,
                    titulo = pasta.name,
                    fotoOriginal = original,
                    fotoProcessada = processada,
                    tipo = null,
                    textoOcr = texto,
                    criadoEmMillis = pasta.lastModified()
                )
            }.orEmpty()
    }
}
