package com.docscan.open.export

import android.content.Context
import com.docscan.open.scan.Digitalizacao
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import org.apache.poi.xwpf.usermodel.XWPFDocument
import org.apache.poi.xslf.usermodel.XMLSlideShow
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Exportações com Apache POI (biblioteca de código aberto):
 * - tabela -> .xlsx
 * - texto -> .docx
 * - slides -> .pptx
 *
 * O POI roda no aparelho; nada é enviado. As funções são chamadas
 * fora da thread principal, porque podem demorar em arquivos grandes.
 */
object ExportadorOffice {

    private fun pastaSaida(context: Context): File =
        File(
            context.getExternalFilesDir(android.os.Environment.DIRECTORY_DOCUMENTS),
            "DocScan"
        ).apply { mkdirs() }

    private fun nomeBase(digitalizacao: Digitalizacao): String {
        val data = SimpleDateFormat("yyyyMMdd-HHmm", Locale.getDefault())
            .format(Date(digitalizacao.criadoEmMillis))
        return "docscan-$data"
    }

    /** Quebra cada linha do OCR em colunas e grava uma planilha. */
    fun exportarExcel(context: Context, digitalizacao: Digitalizacao): Exportacao {
        val destino = File(pastaSaida(context), "${nomeBase(digitalizacao)}.xlsx")
        val livro = XSSFWorkbook()
        val planilha = livro.createSheet("Documento")
        digitalizacao.textoOcr.lines().filter { it.isNotBlank() }.forEachIndexed { indice, linha ->
            val celulas = linha.split(Regex("[|\\t]|\\s{3,}"))
                .map { it.trim() }.filter { it.isNotEmpty() }
            val linhaPlanilha = planilha.createRow(indice)
            celulas.forEachIndexed { coluna, valor ->
                linhaPlanilha.createCell(coluna).setCellValue(valor)
            }
        }
        FileOutputStream(destino).use { out -> livro.write(out) }
        livro.close()
        return Exportacao(destino, digitalizacao.fotoOriginal)
    }

    /** Grava o texto reconhecido como documento do Word. */
    fun exportarDocx(context: Context, digitalizacao: Digitalizacao): Exportacao {
        val destino = File(pastaSaida(context), "${nomeBase(digitalizacao)}.docx")
        val documento = XWPFDocument()
        digitalizacao.textoOcr.lines().forEach { linha ->
            if (linha.isBlank()) return@forEach
            documento.createParagraph().createRun().setText(linha)
        }
        FileOutputStream(destino).use { out -> documento.write(out) }
        documento.close()
        return Exportacao(destino, digitalizacao.fotoOriginal)
    }

    /** Um slide por bloco de texto: título na primeira linha, resto no corpo. */
    fun exportarPptx(context: Context, digitalizacao: Digitalizacao): Exportacao {
        val destino = File(pastaSaida(context), "${nomeBase(digitalizacao)}.pptx")
        val apresentacao = XMLSlideShow()
        val blocos = digitalizacao.textoOcr.split(Regex("\n\\s*\n"))
            .map { it.trim() }.filter { it.isNotEmpty() }
            .ifEmpty { listOf(digitalizacao.textoOcr) }
        blocos.forEach { bloco ->
            val slide = apresentacao.createSlide()
            val linhas = bloco.lines().filter { it.isNotBlank() }
            val titulo = slide.createTextBox()
            titulo.setText(linhas.firstOrNull().orEmpty())
            val corpo = slide.createTextBox()
            corpo.setText(linhas.drop(1).joinToString("\n"))
        }
        FileOutputStream(destino).use { out -> apresentacao.write(out) }
        apresentacao.close()
        return Exportacao(destino, digitalizacao.fotoOriginal)
    }
}
