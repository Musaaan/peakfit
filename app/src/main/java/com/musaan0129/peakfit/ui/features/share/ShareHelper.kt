package com.musaan0129.peakfit.ui.features.share

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.widget.Toast
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

object ShareHelper {
    fun shareToWhatsApp(context: Context, bitmap: Bitmap, mountainName: String, distanceMeters: Double) {
        try {
            // 1. Simpan gambar ke folder cache sementara
            val cachePath = File(context.cacheDir, "images")
            cachePath.mkdirs()
            val imageFile = File(cachePath, "share_peakfit.png")
            val stream = FileOutputStream(imageFile)
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            stream.close()

            // 2. Dapatkan URI menggunakan FileProvider
            val contentUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                imageFile
            )

            // 3. Setup Intent Berbagi
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, contentUri)
                putExtra(Intent.EXTRA_TEXT, "Saya baru saja mendaki $mountainName sejauh ${distanceMeters.toInt()} meter, aplikasi PeakFit! 🏔️🔥")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)

                // BARIS INI akan memaksa membuka WhatsApp.
                // Jika WhatsApp tidak terinstal, sistem akan memunculkan menu share biasa.
                setPackage("com.whatsapp")
            }

            // Jalankan Intent
            context.startActivity(Intent.createChooser(shareIntent, "Bagikan ke WhatsApp"))

        } catch (e: Exception) {
            e.printStackTrace()
            // Tampilkan error di layar jika proses gagal, agar kita tahu penyebabnya
            Toast.makeText(context, "Gagal membagikan: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}