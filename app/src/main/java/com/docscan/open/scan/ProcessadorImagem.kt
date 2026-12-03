package com.docscan.open.scan

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.PointF
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

/**
 * Correção de perspectiva e filtros, só com o que o Android já oferece.
 *
 * A correção usa Matrix.setPolyToPoly: os 4 cantos do documento na foto
 * são mapeados para um retângulo. É a mesma ideia da correção de
 * perspectiva dos scanners, sem depender de uma biblioteca nativa pesada.
 * O usuário pode arrastar os cantos na tela antes de confirmar.
 */
object ProcessadorImagem {

    /** Aplica a correção de perspectiva para os cantos dados. */
    fun corrigirPerspectiva(origem: Bitmap, cantos: CantosDocumento): Bitmap {
        val src = floatArrayOf(
            cantos.superiorEsquerdo.x * origem.width,
            cantos.superiorEsquerdo.y * origem.height,
            cantos.superiorDireito.x * origem.width,
            cantos.superiorDireito.y * origem.height,
            cantos.inferiorDireito.x * origem.width,
            cantos.inferiorDireito.y * origem.height,
            cantos.inferiorEsquerdo.x * origem.width,
            cantos.inferiorEsquerdo.y * origem.height
        )
        // Largura e altura do retângulo de destino, a partir dos cantos.
        val largura = distancia(
            cantos.superiorEsquerdo, cantos.superiorDireito
        ).coerceAtLeast(distancia(cantos.inferiorEsquerdo, cantos.inferiorDireito))
        val altura = distancia(
            cantos.superiorEsquerdo, cantos.inferiorEsquerdo
        ).coerceAtLeast(distancia(cantos.superiorDireito, cantos.inferiorDireito))
        val w = (largura * origem.width).toInt().coerceAtLeast(100)
        val h = (altura * origem.height).toInt().coerceAtLeast(100)
        val dst = floatArrayOf(0f, 0f, w.toFloat(), 0f, w.toFloat(), h.toFloat(), 0f, h.toFloat())
        val matrix = Matrix()
        matrix.setPolyToPoly(src, 0, dst, 0, 4)
        val saida = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(saida)
        canvas.drawBitmap(origem, matrix, Paint(Paint.FILTER_BITMAP_FLAG))
        return saida
    }

    private fun distancia(a: PointF, b: PointF): Float {
        val dx = a.x - b.x
        val dy = a.y - b.y
        return kotlin.math.sqrt(dx * dx + dy * dy)
    }

    /** Aplica um dos filtros de documento. */
    fun aplicarFiltro(origem: Bitmap, filtro: FiltroDocumento): Bitmap {
        if (filtro == FiltroDocumento.ORIGINAL) return origem
        val saida = Bitmap.createBitmap(origem.width, origem.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(saida)
        val paint = Paint()
        val matriz = when (filtro) {
            FiltroDocumento.CINZA -> ColorMatrix().apply { setSaturation(0f) }
            FiltroDocumento.PRETO_E_BRANCO -> ColorMatrix(
                floatArrayOf(
                    0.7f, 0.7f, 0.7f, 0f, -100f,
                    0.7f, 0.7f, 0.7f, 0f, -100f,
                    0.7f, 0.7f, 0.7f, 0f, -100f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            FiltroDocumento.COR_REALCADA -> ColorMatrix().apply {
                setSaturation(1.4f)
                // Um pouco mais de contraste: multiplica e desloca.
                val contraste = ColorMatrix(
                    floatArrayOf(
                        1.15f, 0f, 0f, 0f, -18f,
                        0f, 1.15f, 0f, 0f, -18f,
                        0f, 0f, 1.15f, 0f, -18f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
                postConcat(contraste)
            }
            FiltroDocumento.ORIGINAL -> ColorMatrix()
        }
        paint.colorFilter = ColorMatrixColorFilter(matriz)
        canvas.drawBitmap(origem, 0f, 0f, paint)
        return saida
    }

    fun carregar(caminho: File): Bitmap? =
        BitmapFactory.decodeFile(caminho.absolutePath)

    fun salvar(bitmap: Bitmap, destino: File, qualidade: Int = 92) {
        FileOutputStream(destino).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, qualidade, out)
        }
    }

    fun novoId(): String = UUID.randomUUID().toString()
}
