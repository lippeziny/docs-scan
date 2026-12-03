package com.docscan.open.ocr

import android.graphics.Bitmap
import com.docscan.open.scan.TipoDocumento
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/**
 * OCR no aparelho com o ML Kit. Nada é enviado para nenhum servidor.
 *
 * O classificador é uma heurística simples e explicada no README:
 * - Muitas linhas curtas e alinhadas em colunas -> TABELA
 * - Poucas linhas, frases curtas, como título + tópicos -> SLIDES
 * - Texto longo, com muitos parágrafos -> APOSTILA
 * - O resto -> TEXTO
 */
object ReconhecedorTexto {

    private val reconhecedor = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    suspend fun reconhecer(bitmap: Bitmap): String =
        suspendCancellableCoroutine { cont ->
            val imagem = InputImage.fromBitmap(bitmap, 0)
            reconhecedor.process(imagem)
                .addOnSuccessListener { resultado -> cont.resume(resultado.text) }
                .addOnFailureListener { erro -> cont.resume("") }
        }

    fun classificar(texto: String): TipoDocumento {
        val linhas = texto.lines().map { it.trim() }.filter { it.isNotEmpty() }
        if (linhas.isEmpty()) return TipoDocumento.TEXTO
        val linhasComColunas = linhas.count { linha ->
            // Colunas separadas por vários espaços, tabulação ou |
            // (só contar palavras não basta: uma frase comum também tem 4+ palavras)
            linha.contains("|") || linha.contains("\t") ||
                Regex("\\s{3,}").containsMatchIn(linha)
        }
        val mediaCaracteres = linhas.map { it.length }.average()
        return when {
            linhas.size >= 4 && linhasComColunas.toDouble() / linhas.size >= 0.5 ->
                TipoDocumento.TABELA
            // Slides têm pelo menos título + 2 tópicos, com linhas curtas.
            // Com menos de 3 linhas, é texto comum, não slide.
            linhas.size in 3..12 && mediaCaracteres < 60 ->
                TipoDocumento.SLIDES
            linhas.size >= 25 || texto.length > 2000 ->
                TipoDocumento.APOSTILA
            else -> TipoDocumento.TEXTO
        }
    }
}
