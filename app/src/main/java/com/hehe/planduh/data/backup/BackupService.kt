package com.hehe.planduh.data.backup

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.net.Uri
import com.hehe.planduh.data.local.PlanduhDatabase
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Exports the Room database to a file the user picks, and restores it from one.
 *
 * Restoring replaces the database file, so the caller must restart the app afterwards
 * (the open Room instance is closed here and must not be used again).
 */
class BackupService(
    private val context: Context,
    private val database: PlanduhDatabase,
) {
    suspend fun export(target: Uri): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            // Fold the write-ahead log into the main file so the copy holds everything.
            database.openHelper.writableDatabase.query("PRAGMA wal_checkpoint(FULL)")
                .use { it.moveToFirst() }
            val source = context.getDatabasePath(PlanduhDatabase.NAME)
            val output = checkNotNull(context.contentResolver.openOutputStream(target, "w")) {
                "File tujuan tidak bisa dibuka"
            }
            output.use { stream -> source.inputStream().use { it.copyTo(stream) } }
            Unit
        }
    }

    suspend fun restore(source: Uri): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val expectedVersion = database.openHelper.readableDatabase.version
            val temp = File(context.cacheDir, TEMP_FILE_NAME)
            try {
                val input = checkNotNull(context.contentResolver.openInputStream(source)) {
                    "File backup tidak bisa dibuka"
                }
                input.use { stream -> temp.outputStream().use { stream.copyTo(it) } }
                validate(temp, expectedVersion)

                database.close()
                val target = context.getDatabasePath(PlanduhDatabase.NAME)
                temp.copyTo(target, overwrite = true)
                // Stale journal files of the old database would corrupt the restored one.
                File(target.path + "-wal").delete()
                File(target.path + "-shm").delete()
                Unit
            } finally {
                temp.delete()
            }
        }
    }

    /** Rejects anything that is not a Planduh database of the same schema version as the running app. */
    private fun validate(file: File, expectedVersion: Int) {
        val header = ByteArray(SQLITE_HEADER.length)
        val read = file.inputStream().use { it.read(header) }
        require(read == header.size && String(header, Charsets.US_ASCII) == SQLITE_HEADER) {
            "Ini bukan file backup Planduh"
        }
        SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READONLY).use { db ->
            require(db.version == expectedVersion) {
                "Versi backup (${db.version}) berbeda dengan versi aplikasi ($expectedVersion)"
            }
            val hasPeriods = db.rawQuery(
                "SELECT name FROM sqlite_master WHERE type = 'table' AND name = 'periods'",
                null,
            ).use { it.count == 1 }
            require(hasPeriods) { "Ini bukan file backup Planduh" }
        }
    }

    private companion object {
        const val TEMP_FILE_NAME = "restore.db"
        const val SQLITE_HEADER = "SQLite format 3\u0000"
    }
}