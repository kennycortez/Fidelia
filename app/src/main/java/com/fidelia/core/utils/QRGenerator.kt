package com.fidelia.core.utils

import android.graphics.Bitmap
import android.graphics.Color
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.WriterException
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel

object QRGenerator {

    /**
     * Genera un Bitmap con el código QR del contenido dado.
     * @param content Cadena JSON con el payload del token
     * @param size    Tamaño en píxeles (ancho y alto)
     * @param fgColor Color de los módulos oscuros (default negro)
     * @param bgColor Color de fondo (default blanco)
     */
    fun generate(
        content: String,
        size: Int = 512,
        fgColor: Int = Color.BLACK,
        bgColor: Int = Color.WHITE
    ): Bitmap? {
        return try {
            val hints = mapOf(
                EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.H,
                EncodeHintType.MARGIN          to 2,
                EncodeHintType.CHARACTER_SET   to "UTF-8"
            )
            val writer  = QRCodeWriter()
            val matrix  = writer.encode(content, BarcodeFormat.QR_CODE, size, size, hints)
            val bitmap  = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)

            for (x in 0 until size) {
                for (y in 0 until size) {
                    bitmap.setPixel(x, y, if (matrix[x, y]) fgColor else bgColor)
                }
            }
            bitmap
        } catch (e: WriterException) {
            e.printStackTrace()
            null
        }
    }
}

