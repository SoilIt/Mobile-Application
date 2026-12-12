package com.github.user.soilitouraplication.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.github.user.soilitouraplication.data.model.ScanRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface ScanRecordDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(record: ScanRecord)

    @Query("SELECT * FROM scan_records ORDER BY createdAtMillis DESC")
    fun observeAll(): Flow<List<ScanRecord>>

    @Query("SELECT * FROM scan_records ORDER BY createdAtMillis DESC LIMIT 1")
    fun observeLatest(): Flow<ScanRecord?>

    @Query("SELECT * FROM scan_records WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): ScanRecord?

    @Query("DELETE FROM scan_records WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("UPDATE scan_records SET syncedToCloud = 1 WHERE id = :id")
    suspend fun markSynced(id: String)

    @Query("DELETE FROM scan_records")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM scan_records")
    suspend fun count(): Int
}
