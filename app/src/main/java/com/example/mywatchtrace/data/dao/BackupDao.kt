package com.example.mywatchtrace.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.example.mywatchtrace.data.entity.AccuracyLogEntity
import com.example.mywatchtrace.data.entity.WatchEntity
import com.example.mywatchtrace.data.entity.WearLogEntity

data class DatabaseSnapshot(
    val watches: List<WatchEntity>,
    val wearLogs: List<WearLogEntity>,
    val accuracyLogs: List<AccuracyLogEntity>
)

@Dao
interface BackupDao {
    @Query("SELECT * FROM watches ORDER BY id")
    suspend fun allWatches(): List<WatchEntity>

    @Query("SELECT * FROM wear_logs ORDER BY id")
    suspend fun allWearLogs(): List<WearLogEntity>

    @Query("SELECT * FROM accuracy_logs ORDER BY id")
    suspend fun allAccuracyLogs(): List<AccuracyLogEntity>

    @Insert
    suspend fun insertWatches(items: List<WatchEntity>)

    @Insert
    suspend fun insertWearLogs(items: List<WearLogEntity>)

    @Insert
    suspend fun insertAccuracyLogs(items: List<AccuracyLogEntity>)

    @Query("DELETE FROM wear_logs")
    suspend fun clearWearLogs()

    @Query("DELETE FROM accuracy_logs")
    suspend fun clearAccuracyLogs()

    @Query("DELETE FROM watches")
    suspend fun clearWatches()

    @Transaction
    suspend fun snapshot(): DatabaseSnapshot =
        DatabaseSnapshot(allWatches(), allWearLogs(), allAccuracyLogs())

    /** Tek işlemde değiştirir: herhangi bir adım hata verirse eski kayıtlar olduğu gibi kalır. */
    @Transaction
    suspend fun replaceAll(data: DatabaseSnapshot) {
        clearWearLogs()
        clearAccuracyLogs()
        clearWatches()
        insertWatches(data.watches)
        insertWearLogs(data.wearLogs)
        insertAccuracyLogs(data.accuracyLogs)
    }
}
