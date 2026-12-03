package com.docscan.open.ocr

import com.docscan.open.scan.TipoDocumento
import org.junit.Assert.assertEquals
import org.junit.Test

class ReconhecedorTextoTest {

    @Test
    fun tabelaComMuitasColunas() {
        val texto = (1..6).joinToString("\n") { "Item $it   10   20   30" }
        assertEquals(TipoDocumento.TABELA, ReconhecedorTexto.classificar(texto))
    }

    @Test
    fun slidesComPoucasLinhasCurtas() {
        val texto = "Título do slide\nPrimeiro tópico\nSegundo tópico"
        assertEquals(TipoDocumento.SLIDES, ReconhecedorTexto.classificar(texto))
    }

    @Test
    fun apostilaComTextoLongo() {
        val texto = (1..30).joinToString("\n") { "Parágrafo $it com uma frase longa sobre o assunto da apostila." }
        assertEquals(TipoDocumento.APOSTILA, ReconhecedorTexto.classificar(texto))
    }

    @Test
    fun textoComum() {
        val texto = "Este é um documento simples.\nEle tem duas frases e nada mais."
        assertEquals(TipoDocumento.TEXTO, ReconhecedorTexto.classificar(texto))
    }
}
