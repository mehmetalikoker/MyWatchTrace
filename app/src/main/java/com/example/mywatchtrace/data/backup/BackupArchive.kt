package com.example.mywatchtrace.data.backup

import com.example.mywatchtrace.data.dao.DatabaseSnapshot
import com.example.mywatchtrace.data.entity.AccuracyLogEntity
import com.example.mywatchtrace.data.entity.WatchEntity
import com.example.mywatchtrace.data.entity.WearLogEntity
import com.example.mywatchtrace.utils.ExchangeRates
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.util.zip.Deflater
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

class InvalidBackupException(message: String, cause: Throwable? = null) : IOException(message, cause)

/** Fotoğraf alanları (photoUri, splashImage) uygulamada dosya yolu, arşivde ise zip girdisi adıdır. */
data class BackupContent(
    val database: DatabaseSnapshot,
    val themeMode: String,
    val splashImage: String,
    val createdAt: String,
    val missingPhotos: Int = 0,
    /** Kur özelliğinden önce alınmış yedeklerde null. */
    val exchangeRates: ExchangeRates? = null
)

/**
 * Yedek zip dosyası: önce fotoğraflar, en sonda backup.json yazılır.
 * Böylece yarım kalmış bir dosyada backup.json bulunmaz ve geçersiz sayılır.
 */
object BackupArchive {
    private const val FORMAT_VERSION = 1
    private const val JSON_ENTRY = "backup.json"
    private const val PHOTO_PREFIX = "photos/"

    /** Yazılan içeriği döndürür. [openPhoto] fotoğraf okunamıyorsa null döndürmelidir. */
    fun write(output: OutputStream, content: BackupContent, openPhoto: (String) -> InputStream?): BackupContent {
        val entries = mutableMapOf<String, String>()
        var missing = 0
        return ZipOutputStream(output.buffered()).use { zip ->
            zip.setLevel(Deflater.BEST_SPEED)

            fun addPhoto(source: String): String {
                if (source.isBlank()) return ""
                return entries.getOrPut(source) {
                    val input = openPhoto(source)
                    if (input == null) {
                        missing++
                        ""
                    } else {
                        val name = "$PHOTO_PREFIX${entries.size}.jpg"
                        input.use {
                            zip.putNextEntry(ZipEntry(name))
                            it.copyTo(zip)
                            zip.closeEntry()
                        }
                        name
                    }
                }
            }

            val watches = content.database.watches.map { it.copy(photoUri = addPhoto(it.photoUri)) }
            val splash = addPhoto(content.splashImage)
            val archived = content.copy(
                database = content.database.copy(watches = watches),
                splashImage = splash,
                missingPhotos = missing
            )
            zip.putNextEntry(ZipEntry(JSON_ENTRY))
            zip.write(encode(archived).toString().toByteArray(Charsets.UTF_8))
            zip.closeEntry()
            archived
        }
    }

    /** Fotoğrafları çıkarmadan yedeğin içeriğini okur ve doğrular. */
    fun inspect(input: InputStream): BackupContent = read(input) { _, _ -> }

    /**
     * Fotoğrafları [newPhotoFile] ile verilen dosyalara çıkarır ve yolları bu dosyalara çevirir.
     * Hata olursa çıkardığı dosyaları siler.
     */
    fun extract(input: InputStream, newPhotoFile: (Int) -> File): BackupContent {
        val files = mutableMapOf<String, File>()
        try {
            val content = read(input) { name, stream ->
                val file = newPhotoFile(files.size)
                files[name] = file
                file.outputStream().use { stream.copyTo(it) }
            }
            fun path(name: String) = if (name.isBlank()) "" else files.getValue(name).absolutePath
            return content.copy(
                database = content.database.copy(
                    watches = content.database.watches.map { it.copy(photoUri = path(it.photoUri)) }
                ),
                splashImage = path(content.splashImage)
            )
        } catch (e: Exception) {
            files.values.forEach { it.delete() }
            throw e
        }
    }

    private fun read(input: InputStream, onPhoto: (String, InputStream) -> Unit): BackupContent {
        var json: String? = null
        val photos = mutableSetOf<String>()
        try {
            ZipInputStream(input.buffered()).use { zip ->
                while (true) {
                    val entry = zip.nextEntry ?: break
                    if (entry.name == JSON_ENTRY) {
                        json = zip.readBytes().toString(Charsets.UTF_8)
                    } else if (entry.name.startsWith(PHOTO_PREFIX) && !entry.isDirectory && photos.add(entry.name)) {
                        onPhoto(entry.name, zip)
                    }
                    zip.closeEntry()
                }
            }
        } catch (e: java.util.zip.ZipException) {
            throw InvalidBackupException("Yedek dosyası bozuk.", e)
        } catch (e: java.io.EOFException) {
            throw InvalidBackupException("Yedek dosyası eksik.", e)
        }
        val content = try {
            decode(JSONObject(json ?: throw InvalidBackupException("Bu dosya geçerli bir WatchTrace yedeği değil.")))
        } catch (e: JSONException) {
            throw InvalidBackupException("Yedek dosyası bozuk.", e)
        }
        val referenced = content.database.watches.map { it.photoUri } + content.splashImage
        if (referenced.any { it.isNotBlank() && it !in photos }) {
            throw InvalidBackupException("Yedekteki bazı fotoğraflar eksik.")
        }
        val watchIds = content.database.watches.map { it.id }.toSet()
        if (content.database.wearLogs.any { it.watchId !in watchIds }) {
            throw InvalidBackupException("Yedekteki kullanım kayıtları saatlerle eşleşmiyor.")
        }
        return content
    }

    private fun encode(c: BackupContent) = JSONObject()
        .put("formatVersion", FORMAT_VERSION)
        .put("createdAt", c.createdAt)
        .put("themeMode", c.themeMode)
        .put("splashImage", c.splashImage)
        .put("missingPhotos", c.missingPhotos)
        .put("exchangeRates", c.exchangeRates?.let {
            JSONObject().put("usd", it.usd).put("eur", it.eur).put("chf", it.chf).put("updatedOn", it.updatedOn)
        })
        .put("watches", JSONArray(c.database.watches.map { w ->
            JSONObject()
                .put("id", w.id)
                .put("brand", w.brand)
                .put("model", w.model)
                .put("colorHex", w.colorHex)
                .put("category", w.category)
                .put("productionYear", w.productionYear)
                .put("movementType", w.movementType)
                .put("movementModel", w.movementModel)
                .put("photo", w.photoUri)
                .put("hasBox", w.hasBox)
                .put("hasPapers", w.hasPapers)
                .put("serialNumber", w.serialNumber)
                .put("price", w.price)
                .put("currency", w.currency)
                .put("status", w.status)
                .put("soldPrice", w.soldPrice)
                .put("soldCurrency", w.soldCurrency)
                .put("soldDate", w.soldDate)
                .put("soldTo", w.soldTo)
        }))
        .put("wearLogs", JSONArray(c.database.wearLogs.map { l ->
            JSONObject().put("id", l.id).put("watchId", l.watchId).put("date", l.date)
        }))
        .put("accuracyLogs", JSONArray(c.database.accuracyLogs.map { l ->
            JSONObject()
                .put("id", l.id)
                .put("watchId", l.watchId)
                .put("date", l.date)
                .put("deviationSeconds", l.deviationSeconds.toDouble())
                .put("notes", l.notes)
        }))

    private fun decode(o: JSONObject): BackupContent {
        if (o.getInt("formatVersion") > FORMAT_VERSION) {
            throw InvalidBackupException("Bu yedek daha yeni bir sürümle alınmış. Önce uygulamayı güncelleyin.")
        }
        return BackupContent(
            database = DatabaseSnapshot(
                watches = o.getJSONArray("watches").objects().map { w ->
                    WatchEntity(
                        id = w.getLong("id"),
                        brand = w.getString("brand"),
                        model = w.getString("model"),
                        colorHex = w.getString("colorHex"),
                        category = w.getString("category"),
                        productionYear = w.getString("productionYear"),
                        movementType = w.getString("movementType"),
                        movementModel = w.getString("movementModel"),
                        photoUri = w.getString("photo"),
                        hasBox = w.getBoolean("hasBox"),
                        hasPapers = w.getBoolean("hasPapers"),
                        serialNumber = w.getString("serialNumber"),
                        price = w.getString("price"),
                        currency = w.getString("currency"),
                        status = w.getString("status"),
                        soldPrice = w.getString("soldPrice"),
                        soldCurrency = w.getString("soldCurrency"),
                        soldDate = w.getString("soldDate"),
                        soldTo = w.getString("soldTo")
                    )
                },
                wearLogs = o.getJSONArray("wearLogs").objects().map {
                    WearLogEntity(it.getLong("id"), it.getLong("watchId"), it.getString("date"))
                },
                accuracyLogs = o.getJSONArray("accuracyLogs").objects().map {
                    AccuracyLogEntity(
                        id = it.getLong("id"),
                        watchId = it.getLong("watchId"),
                        date = it.getString("date"),
                        deviationSeconds = it.getDouble("deviationSeconds").toFloat(),
                        notes = it.getString("notes")
                    )
                }
            ),
            themeMode = o.getString("themeMode"),
            splashImage = o.getString("splashImage"),
            createdAt = o.getString("createdAt"),
            missingPhotos = o.getInt("missingPhotos"),
            exchangeRates = o.optJSONObject("exchangeRates")?.let {
                ExchangeRates(it.getDouble("usd"), it.getDouble("eur"), it.getDouble("chf"), it.getString("updatedOn"))
                    .takeIf { r -> r.usd > 0 && r.eur > 0 && r.chf > 0 }
            }
        )
    }

    private fun JSONArray.objects(): List<JSONObject> = List(length()) { getJSONObject(it) }
}
