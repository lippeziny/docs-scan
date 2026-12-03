package com.docscan.open.scan

import android.graphics.Bitmap
import android.graphics.PointF
import java.io.File

/** Tipo de documento detectado a partir do OCR. */
enum class TipoDocumento {
    TEXTO,
    TABELA,
    APOSTILA,
    SLIDES
}

/** Filtros de imagem, como nos scanners de documento. */
enum class FiltroDocumento(val rotulo: String) {
    ORIGINAL("Original"),
    CINZA("Cinza"),
    PRETO_E_BRANCO("Preto e branco"),
    COR_REALCADA("Cor realçada")
}

/**
 * Uma digitalização: a foto original é sempre guardada, e a versão
 * processada (recortada, com filtro) fica ao lado, sem apagar a original.
 */
data class Digitalizacao(
    val id: String,
    val titulo: String,
    val fotoOriginal: File,
    val fotoProcessada: File?,
    val tipo: TipoDocumento?,
    val textoOcr: String,
    val criadoEmMillis: Long
)

/** Cantos do documento na foto, em coordenadas de 0..1. */
data class CantosDocumento(
    val superiorEsquerdo: PointF,
    val superiorDireito: PointF,
    val inferiorDireito: PointF,
    val inferiorEsquerdo: PointF
) {
    companion object {
        fun padrao() = CantosDocumento(
            PointF(0.08f, 0.08f),
            PointF(0.92f, 0.08f),
            PointF(0.92f, 0.92f),
            PointF(0.08f, 0.92f)
        )
    }
}
