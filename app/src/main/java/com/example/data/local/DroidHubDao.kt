package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.ApkPackage
import com.example.data.model.DownloadLogEntity
import com.example.data.model.SyncSourceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DroidHubDao {

    @Query("SELECT COUNT(*) FROM apk_packages")
    fun observeTotalCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM apk_packages")
    suspend fun getTotalCountOnce(): Int

    @Query(
        """
        SELECT * FROM apk_packages
        WHERE isPopular = 1
        ORDER BY downloadsCount DESC
        LIMIT 36
        """
    )
    fun observePopularPackages(): Flow<List<ApkPackage>>

    @Query(
        """
        SELECT * FROM apk_packages
        WHERE sourceType IN ('GITHUB', 'FDROID', 'REQUESTED')
        ORDER BY updatedAtEpochMs DESC
        LIMIT 60
        """
    )
    fun observeSyncedAndRequestedPackages(): Flow<List<ApkPackage>>

    @Query(
        """
        SELECT * FROM apk_packages
        WHERE (:category = 'All' OR category = :category OR sourceType = :category)
          AND (
            :query = ''
            OR name LIKE '%' || :query || '%'
            OR packageId LIKE '%' || :query || '%'
            OR developer LIKE '%' || :query || '%'
            OR category LIKE '%' || :query || '%'
          )
        ORDER BY
          CASE WHEN sourceType = 'REQUESTED' THEN 0
               WHEN sourceType = 'GITHUB' THEN 1
               WHEN isPopular = 1 THEN 2
               ELSE 3 END ASC,
          downloadsCount DESC
        LIMIT :limit
        """
    )
    fun searchPackages(
        query: String,
        category: String,
        limit: Int
    ): Flow<List<ApkPackage>>

    @Query(
        """
        SELECT * FROM apk_packages
        WHERE mirrorUrl != ''
        ORDER BY
          CASE WHEN sourceType IN ('GITHUB', 'REQUESTED', 'FDROID') THEN 0
               WHEN isPopular = 1 THEN 1
               ELSE 2 END ASC,
          updatedAtEpochMs DESC
        LIMIT 40
        """
    )
    fun observeMirrorTrackedPackages(): Flow<List<ApkPackage>>

    @Query("SELECT * FROM apk_packages WHERE packageId = :packageId LIMIT 1")
    suspend fun getByPackageId(packageId: String): ApkPackage?

    @Query("SELECT * FROM apk_packages WHERE packageId IN (:packageIds)")
    suspend fun getByPackageIds(packageIds: List<String>): List<ApkPackage>

    @Query("SELECT packageId FROM apk_packages WHERE isPopular = 1 OR sourceType IN ('GITHUB', 'FDROID', 'REQUESTED')")
    suspend fun getTrackedPackageIds(): List<String>

    @Query("SELECT * FROM apk_packages ORDER BY downloadsCount DESC LIMIT 100")
    suspend fun getTopPackagesForSitemap(): List<ApkPackage>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPackage(pkg: ApkPackage)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPackages(packages: List<ApkPackage>)

    @Query(
        """
        UPDATE apk_packages
        SET mirrorStatus = :status,
            mirrorLatencyMs = :latencyMs,
            mirrorHttpCode = :httpCode,
            mirrorCheckedAtMs = :checkedAtMs
        WHERE packageId = :packageId
        """
    )
    suspend fun updateMirrorHealth(
        packageId: String,
        status: String,
        latencyMs: Int,
        httpCode: Int,
        checkedAtMs: Long
    )

    @Query(
        """
        UPDATE apk_packages
        SET mirrorUrl = :mirrorUrl,
            mirrorStatus = 'UNCHECKED'
        WHERE packageId = :packageId
        """
    )
    suspend fun updateMirrorUrl(packageId: String, mirrorUrl: String)

    @Query("SELECT * FROM sync_sources ORDER BY sourceKind ASC, label ASC")
    fun observeSyncSources(): Flow<List<SyncSourceEntity>>

    @Query("SELECT * FROM sync_sources")
    suspend fun getSyncSourcesOnce(): List<SyncSourceEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSyncSource(source: SyncSourceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSyncSources(sources: List<SyncSourceEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDownloadLog(log: DownloadLogEntity)

    @Query("SELECT * FROM download_logs ORDER BY downloadedAtMs DESC LIMIT 30")
    fun observeRecentDownloads(): Flow<List<DownloadLogEntity>>
}
