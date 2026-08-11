package com.musaan0129.peakfit.data.source.local

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayInputStream
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream

suspend fun prepareMapFile(context: Context, assetName: String): String? = withContext(
    Dispatchers.IO) {

    // 1. CEK STRING KOSONG TERLEBIH DAHULU!
    // Ini mencegah Robolectric memanggil AssetManager jika input awal sudah invalid.
    if (assetName.isEmpty()) {
        Log.e("MBTiles", "ERROR FATAL: Nama file kosong! Cek data Firestore.")
        return@withContext null
    }

    Log.d("MBTiles", "Mencoba mencari file dengan nama: '$assetName'")

    // 2. GANTI "" MENJADI "."
    // Robolectric crash jika membaca String kosong "" pada CppAssetManager.
    val assets = context.assets.list(".")
    Log.d("MBTiles", "Daftar file di Assets: ${assets?.joinToString()}")

    val destFile = File(context.filesDir, assetName)

    try {
        val assetFd = context.assets.openFd(assetName)
        val sourceSize = assetFd.length
        assetFd.close()

        if (destFile.exists() && destFile.length() == sourceSize) {
            Log.d("MBTiles", "File $assetName sudah siap. Menggunakan cache.")
            return@withContext destFile.absolutePath
        }

        if (destFile.exists()) destFile.delete()

        Log.d("MBTiles", "Menyalin $assetName dari assets...")
        context.assets.open(assetName).use { input ->
            FileOutputStream(destFile).use { output ->
                input.copyTo(output)
            }
        }
        Log.d("MBTiles", "Selesai menyalin ke: ${destFile.absolutePath}")
        return@withContext destFile.absolutePath

    } catch (e: Exception) {
        Log.e("MBTiles", "Gagal menyalin map: ${e.toString()}")
        e.printStackTrace()
        return@withContext null
    }
}

class MBTilesSource(mbtilesPath: String) {
    private val db: SQLiteDatabase? = try {
        SQLiteDatabase.openDatabase(mbtilesPath, null, SQLiteDatabase.OPEN_READONLY)
    } catch (e: Exception) {
        null
    }

    fun getTileStream(row: Int, col: Int, zoomLvl: Int): InputStream? {
        if (db == null || !db.isOpen) return null

        val maxTileRow = (1 shl zoomLvl) - 1
        val tmsRow = maxTileRow - row

        val query = "SELECT tile_data FROM tiles WHERE zoom_level = ? AND tile_column = ? AND tile_row = ?"
        val args = arrayOf(zoomLvl.toString(), col.toString(), tmsRow.toString())

        val cursor = db.rawQuery(query, args)
        return try {
            if (cursor.moveToFirst()) {
                val bytes = cursor.getBlob(0)
                ByteArrayInputStream(bytes)
            } else {
                null
            }
        } catch (e: Exception) {
            null
        } finally {
            cursor.close()
        }
    }

    fun close() {
        db?.close()
    }
}