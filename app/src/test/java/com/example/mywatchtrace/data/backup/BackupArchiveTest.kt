package com.example.mywatchtrace.data.backup

import com.example.mywatchtrace.data.dao.DatabaseSnapshot
import com.example.mywatchtrace.data.entity.AccuracyLogEntity
import com.example.mywatchtrace.data.entity.WatchEntity
import com.example.mywatchtrace.data.entity.WearLogEntity
import com.example.mywatchtrace.utils.ExchangeRates
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class BackupArchiveTest {
    @get:Rule
    val tmp = TemporaryFolder()

    private val photo = ByteArray(50_000) { (it * 31 % 251).toByte() }

    private fun content(photoPath: String, wearWatchId: Long = 7) = BackupContent(
        database = DatabaseSnapshot(
            watches = listOf(
                WatchEntity(
                    id = 7, brand = "Oris \"Şık\"", model = "Aquis ğüışöç", colorHex = "#FF0000", category = "GMT",
                    productionYear = "2023", movementType = "Kurmalı", movementModel = "NH35", photoUri = photoPath,
                    hasBox = true, hasPapers = true, serialNumber = "S1", price = "10.5", currency = "CHF",
                    status = "Satıldı", soldPrice = "12", soldCurrency = "EUR", soldDate = "2026-11-01", soldTo = "Ali\nVeli"
                ),
                WatchEntity(id = 9, brand = "Seiko", model = "5", colorHex = "#000000")
            ),
            wearLogs = listOf(WearLogEntity(3, wearWatchId, "2026-12-01")),
            accuracyLogs = listOf(AccuracyLogEntity(4, 9, "2026-12-02", -2.3f, "Kolda"))
        ),
        themeMode = "Dark", splashImage = photoPath, createdAt = "26.12.2026 16:00",
        exchangeRates = ExchangeRates(42.85, 50.0, 53.125, "26.12.2026")
    )

    private fun archive(content: BackupContent) = ByteArrayOutputStream().also { out ->
        BackupArchive.write(out, content) { File(it).takeIf(File::exists)?.inputStream() }
    }.toByteArray()

    private fun source() = tmp.newFile().apply { writeBytes(photo) }.absolutePath

    @Test
    fun roundTripKeepsEveryFieldAndPhoto() {
        val original = content(source())
        val dir = tmp.newFolder()
        val restored = BackupArchive.extract(archive(original).inputStream()) { File(dir, "$it.jpg") }
        val path = restored.splashImage
        assertArrayEquals(photo, File(path).readBytes())
        assertEquals(1, dir.list()!!.size) // aynı fotoğraf bir kez saklanır
        assertEquals(content(path), restored)
    }

    @Test
    fun backupWithoutExchangeRatesStillOpens() {
        val old = content("").copy(exchangeRates = null)
        assertEquals(old, BackupArchive.inspect(archive(old).inputStream()))
    }

    @Test
    fun missingPhotoIsCountedAndDoesNotFailBackup() {
        val result = BackupArchive.inspect(archive(content("/yok.jpg")).inputStream())
        assertEquals("", result.database.watches[0].photoUri)
        assertEquals(1, result.missingPhotos)
    }

    @Test
    fun truncatedFileIsRejectedAndLeavesNoPhotos() {
        val bytes = archive(content(source()))
        for (size in listOf(0, 100, bytes.size / 4, bytes.size / 2)) {
            val dir = tmp.newFolder()
            assertThrows(InvalidBackupException::class.java) {
                BackupArchive.extract(bytes.copyOf(size).inputStream()) { File(dir, "$it.jpg") }
            }
            assertEquals(0, dir.list()!!.size)
        }
    }

    @Test
    fun unrelatedFilesAreRejected() {
        val zip = ByteArrayOutputStream().also { out ->
            ZipOutputStream(out).use { it.putNextEntry(ZipEntry("not.txt")); it.write(1) }
        }.toByteArray()
        for (bytes in listOf(zip, "merhaba".toByteArray())) {
            assertThrows(InvalidBackupException::class.java) { BackupArchive.inspect(bytes.inputStream()) }
        }
    }

    @Test
    fun wearLogWithoutWatchIsRejected() {
        val bytes = archive(content("", wearWatchId = 99))
        assertThrows(InvalidBackupException::class.java) { BackupArchive.inspect(bytes.inputStream()) }
    }
}
