package com.example.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

data class ImportedVaultFile(
    val originalName: String,
    val storedFileName: String,
    val mimeType: String,
    val sizeBytes: Long
)

object LocalVaultStorage {
    private const val MAX_SIZE_BYTES = 20L * 1024L * 1024L // 20 MB

    private fun userVaultDir(context: Context, userId: String): File {
        val safeUid = userId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
        val dir = File(context.filesDir, "vault/$safeUid")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    suspend fun importDocument(
        context: Context,
        userId: String,
        sourceUri: Uri
    ): Result<ImportedVaultFile> = withContext(Dispatchers.IO) {
        try {
            val resolver = context.contentResolver
            val mimeType = resolver.getType(sourceUri) ?: "application/octet-stream"
            var originalName = "document"
            var reportedSize = -1L

            resolver.query(sourceUri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                        if (nameIdx >= 0 && !cursor.isNull(nameIdx)) {
                            originalName = cursor.getString(nameIdx)
                        }
                        if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
                            reportedSize = cursor.getLong(sizeIdx)
                        }
                    }
                }

            if (reportedSize > MAX_SIZE_BYTES) {
                return@withContext Result.failure(IllegalArgumentException("File exceeds 20 MB vault limit."))
            }

            val ext = originalName.substringAfterLast('.', "")
                .replace(Regex("[^a-zA-Z0-9]"), "")
                .take(8)
                .let { if (it.isNotBlank()) ".$it" else "" }
            val storedName = "${UUID.randomUUID()}$ext"
            val targetFile = File(userVaultDir(context, userId), storedName)

            var copiedBytes = 0L
            resolver.openInputStream(sourceUri)?.use { input ->
                targetFile.outputStream().use { output ->
                    val buffer = ByteArray(8192)
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        copiedBytes += read
                        if (copiedBytes > MAX_SIZE_BYTES) {
                            output.close()
                            targetFile.delete()
                            return@withContext Result.failure(
                                IllegalArgumentException("File exceeds 20 MB vault limit.")
                            )
                        }
                        output.write(buffer, 0, read)
                    }
                }
            } ?: return@withContext Result.failure(IllegalStateException("Unable to read selected file."))

            Result.success(
                ImportedVaultFile(
                    originalName = originalName,
                    storedFileName = storedName,
                    mimeType = mimeType,
                    sizeBytes = copiedBytes
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun deleteFile(context: Context, userId: String, storedFileName: String) {
        val safeName = File(storedFileName).name
        val file = File(userVaultDir(context, userId), safeName)
        if (file.exists()) file.delete()
    }

    fun shareFile(context: Context, userId: String, record: DocumentRecord): Result<Unit> {
        return try {
            val safeName = File(record.storedFileName).name
            val file = File(userVaultDir(context, userId), safeName)
            if (!file.exists()) {
                return Result.failure(IllegalStateException("File is stored on another device or was removed."))
            }
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = record.mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, record.title)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Open or share ${record.title}"))
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
