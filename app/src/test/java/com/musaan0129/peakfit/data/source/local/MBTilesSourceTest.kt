package com.musaan0129.peakfit.data.source.local

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.util.Log
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File
import java.io.FileOutputStream

@RunWith(RobolectricTestRunner::class)
class MBTilesTest {

    private lateinit var context: Context
    private lateinit var tempDbFile: File
    private val sampleData = "fake_tile_data".toByteArray()

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()

        // SQLite MBTiles dummy untuk testing MBTilesSource
        tempDbFile = File(context.cacheDir, "test_map.mbtiles")
        val db = SQLiteDatabase.openOrCreateDatabase(tempDbFile, null)
        db.execSQL("CREATE TABLE tiles (zoom_level INTEGER, tile_column INTEGER, tile_row INTEGER, tile_data BLOB)")

        // Insert dummy tile (Zoom: 2, Col: 1, TMS Row: 2)
        val stmt = db.compileStatement("INSERT INTO tiles VALUES (?, ?, ?, ?)")
        stmt.bindLong(1, 2)
        stmt.bindLong(2, 1)
        stmt.bindLong(3, 2)
        stmt.bindBlob(4, sampleData)
        stmt.executeInsert()
        db.close()
    }

    @After
    fun tearDown() {
        if (tempDbFile.exists()) {
            tempDbFile.delete()
        }
    }

    @Test
    fun prepareMapFile_returnsNull_whenAssetNameIsEmpty() = runTest {
        val result = prepareMapFile(context, "")
        assertNull(result)
    }

    @Test
    fun mbtilesSource_returnsCorrectData_whenTileExists() {
        val source = MBTilesSource(tempDbFile.absolutePath)

        val inputStream = source.getTileStream(row = 1, col = 1, zoomLvl = 2)

        assertNotNull(inputStream)
        assertArrayEquals(sampleData, inputStream?.readBytes())
        source.close()
    }
}