package com.dachamate.app.data

import android.graphics.Bitmap
import android.graphics.Color
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AssetBarcodeScannerInstrumentationTest {
    @Test
    fun decodesQrCodeOfflineFromBitmap() {
        val expected = "DACHA-ASSET-2026-001"
        val bitmap = barcodeBitmap(expected, BarcodeFormat.QR_CODE, 480, 480)
        try {
            assertEquals(expected, AssetBarcodeScanner.decode(bitmap))
        } finally {
            bitmap.recycle()
        }
    }

    @Test
    fun decodesCode128OfflineFromBitmap() {
        val expected = "123456789012"
        val bitmap = barcodeBitmap(expected, BarcodeFormat.CODE_128, 720, 240)
        try {
            assertEquals(expected, AssetBarcodeScanner.decode(bitmap))
        } finally {
            bitmap.recycle()
        }
    }

    @Test
    fun invalidImageDoesNotProduceAnInventedBarcode() {
        val bitmap = Bitmap.createBitmap(128, 128, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.WHITE)
        }
        try {
            assertNull(AssetBarcodeScanner.decode(bitmap))
        } finally {
            bitmap.recycle()
        }
    }

    private fun barcodeBitmap(
        value: String,
        format: BarcodeFormat,
        width: Int,
        height: Int,
    ): Bitmap {
        val matrix = MultiFormatWriter().encode(value, format, width, height)
        val pixels = IntArray(width * height) { index ->
            val x = index % width
            val y = index / width
            if (matrix[x, y]) Color.BLACK else Color.WHITE
        }
        return Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
            setPixels(pixels, 0, width, 0, 0, width, height)
        }
    }
}
