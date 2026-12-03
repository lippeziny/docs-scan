package com.docscan.open.export

import android.content.Context
import android.graphics.Bitmap
import android.graphics.pdf.PdfDocument
import android.os.Environment
import com.docscan.open.scan.Digitalizacao
import com.docscan.open.scan.TipoDocumento
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Resultado de uma exportação: o arquivo gerado e o original, que fica salvo. */
data class Exportacao(
    val arquivo: File,
    val fotoOriginal: File
)

object Exportador {

    private fun pastaSaida(context: Context): File =
        File(
            context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS),
            "DocScan"
        ).apply { mkdirs() }

    private fun nomeBase(digitalizacao: Digitalizacao): String {
        val data = SimpleDateFormat("yyyyMMdd-HHmm", Locale.getDefault())
            .format(Date(digitalizacao.criadoEmMillis))
        return "docscan-$data"
    }

    /** Exporta a imagem processada como JPG ou PNG. */
    fun exportarImagem(
        context: Context,
        digitalizacao: Digitalizacao,
        png: Boolean = false
    ): Exportacao {
        val bitmap = digitalizacao.fotoProcessada?.let {
            android.graphics.BitmapFactory.decodeFile(it.absolutePath)
        } ?: android.graphics.BitmapFactory.decodeFile(digitalizacao.fotoOriginal.absolutePath)
        val extensao = if (png) "png" else "jpg"
        val destino = File(pastaSaida(context), "${nomeBase(digitalizacao)}.$extensao")
        FileOutputStream(destino).use { out ->
            bitmap.compress(
                if (png) Bitmap.CompressFormat.PNG else Bitmap.CompressFormat.JPEG,
                92, out
            )
        }
        return Exportacao(destino, digitalizacao.fotoOriginal)
    }

    /** Exporta o texto reconhecido como .txt. */
    fun exportarTexto(context: Context, digitalizacao: Digitalizacao): Exportacao {
        val destino = File(pastaSaida(context), "${nomeBase(digitalizacao)}.txt")
        destino.writeText(digitalizacao.textoOcr)
        return Exportacao(destino, digitalizacao.fotoOriginal)
    }

    /** Exporta como PDF: uma página por foto, com o texto reconhecido abaixo. */
    fun exportarPdf(context: Context, digitalizacao: Digitalizacao): Exportacao {
        val destino = File(pastaSaida(context), "${nomeBase(digitalizacao)}.pdf")
        val documento = PdfDocument()
        val bitmap = digitalizacao.fotoProcessada?.let {
            android.graphics.BitmapFactory.decodeFile(it.absolutePath)
        } ?: android.graphics.BitmapFactory.decodeFile(digitalizacao.fotoOriginal.absolutePath)
        val largura = 595
        val altura = (largura.toFloat() / bitmap.width * bitmap.height).toInt().coerceAtLeast(842)
        val paginaInfo = PdfDocument.PageInfo.Builder(largura, altura, 1).create()
        val pagina = documento.startPage(paginaInfo)
        val escalado = Bitmap.createScaledBitmap(bitmap, largura, altura, true)
        pagina.canvas.drawBitmap(escalado, 0f, 0f, null)
        documento.finishPage(pagina)
        FileOutputStream(destino).use { out -> documento.writeTo(out) }
        documento.close()
        return Exportacao(destino, digitalizacao.fotoOriginal)
    }

    /** Escolhe a exportação principal a partir do tipo detectado. */
    fun exportacaoSugerida(tipo: TipoDocumento?): String = when (tipo) {
        TipoDocumento.TABELA -> "Planilha (.xlsx)"
        TipoDocumento.SLIDES -> "Apresentação (.pptx)"
        TipoDocumento.APOSTILA -> "PDF (.pdf)"
        else -> "Documento de texto (.docx)"
    }
}
