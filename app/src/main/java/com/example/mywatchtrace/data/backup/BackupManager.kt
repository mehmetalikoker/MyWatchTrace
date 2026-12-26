package com.example.mywatchtrace.data.backup

import android.content.Context
import android.net.Uri
import com.example.mywatchtrace.data.dao.BackupDao
import com.example.mywatchtrace.utils.ExchangeRates
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class BackupManager(private val context: Context, private val dao: BackupDao) {

    /** Yedeği önce geçici dosyada hazırlar, hedefe kopyalar ve hedefi yeniden okuyarak doğrular. */
    suspend fun export(target: Uri, themeMode: String, splashImage: String, exchangeRates: ExchangeRates): BackupContent =
        withContext(Dispatchers.IO) {
            val temp = File.createTempFile("backup", ".zip", context.cacheDir)
            try {
                val content = BackupContent(
                    database = dao.snapshot(),
                    themeMode = themeMode,
                    splashImage = splashImage,
                    exchangeRates = exchangeRates,
                    createdAt = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"))
                )
                val written = BackupArchive.write(temp.outputStream(), content, ::openPhoto)
                val output = context.contentResolver.openOutputStream(target, "wt")
                    ?: throw IOException("Hedef dosya açılamadı.")
                output.use { out -> temp.inputStream().use { it.copyTo(out) } }
                if (inspect(target) != written) throw IOException("Yazılan yedek doğrulanamadı.")
                written
            } finally {
                temp.delete()
            }
        }

    suspend fun inspect(source: Uri): BackupContent = withContext(Dispatchers.IO) {
        BackupArchive.inspect(open(source))
    }

    /** Eski fotoğraf dosyaları bilerek silinmez. */
    suspend fun restore(source: Uri): BackupContent = withContext(Dispatchers.IO) {
        val stamp = System.currentTimeMillis()
        val extracted = mutableListOf<File>()
        val content = BackupArchive.extract(open(source)) { index ->
            File(context.filesDir, "watch_img_${stamp}_$index.jpg").also { extracted += it }
        }
        try {
            dao.replaceAll(content.database)
        } catch (e: Exception) {
            extracted.forEach { it.delete() }
            throw e
        }
        content
    }

    private fun open(uri: Uri): InputStream =
        context.contentResolver.openInputStream(uri) ?: throw IOException("Dosya açılamadı.")

    private fun openPhoto(path: String): InputStream? = try {
        if (path.startsWith("/")) File(path).inputStream()
        else context.contentResolver.openInputStream(Uri.parse(path))
    } catch (_: IOException) {
        null
    } catch (_: SecurityException) {
        null
    }
}
