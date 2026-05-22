package com.darkk.edge.backend

import android.content.Context
import android.os.Environment
import androidx.compose.runtime.mutableStateListOf
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

object DownloadHistory {
    val items = mutableStateListOf<DownloadResult>()

    fun add(item: DownloadResult) {
        items.removeAll { it.id == item.id || (it.filePath.isNotEmpty() && it.filePath == item.filePath) }
        items.add(0, item)
    }

    fun save(context: Context) {
        try {
            val array = JSONArray()
            items.forEach { item ->
                val obj = JSONObject().apply {
                    put("id", item.id)
                    put("title", item.title)
                    put("filePath", item.filePath)
                    put("thumbnailUrl", item.thumbnailUrl)
                    put("sourceUrl", item.sourceUrl)
                    put("mediaType", item.mediaType)
                    put("status", item.status)
                    put("timestamp", item.timestamp)
                    put("durationSeconds", item.durationSeconds)
                    put("sizeBytes", item.sizeBytes)
                    put("progress", item.progress.toDouble())
                    put("eta", item.eta)
                }
                array.put(obj)
            }
            val file = File(context.filesDir, "downloads_metadata.json")
            file.writeText(array.toString(4))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun load(context: Context) {
        try {
            val file = File(context.filesDir, "downloads_metadata.json")
            if (!file.exists()) return
            val text = file.readText()
            val array = JSONArray(text)
            val list = mutableListOf<DownloadResult>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    DownloadResult(
                        id = obj.optString("id", java.util.UUID.randomUUID().toString()),
                        title = obj.optString("title", ""),
                        filePath = obj.optString("filePath", ""),
                        thumbnailUrl = obj.optString("thumbnailUrl", ""),
                        sourceUrl = obj.optString("sourceUrl", ""),
                        mediaType = obj.optString("mediaType", "VIDEO"),
                        status = obj.optString("status", "FINISHED"),
                        timestamp = obj.optLong("timestamp", System.currentTimeMillis()),
                        durationSeconds = obj.optLong("durationSeconds", 0L),
                        sizeBytes = obj.optLong("sizeBytes", 0L),
                        progress = obj.optDouble("progress", 100.0).toFloat(),
                        eta = obj.optLong("eta", 0L)
                    )
                )
            }
            items.clear()
            items.addAll(list)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun updateProgress(id: String, progress: Float, eta: Long) {
        val index = items.indexOfFirst { it.id == id }
        if (index != -1) {
            val current = items[index]
            items[index] = current.copy(progress = progress, eta = eta, status = "DOWNLOADING")
        }
    }

    fun updateFinished(
        id: String,
        filePath: String,
        sizeBytes: Long,
        durationSeconds: Long,
        title: String,
        thumbnailUrl: String
    ) {
        val index = items.indexOfFirst { it.id == id }
        if (index != -1) {
            val current = items[index]
            items[index] = current.copy(
                filePath = filePath,
                sizeBytes = sizeBytes,
                durationSeconds = durationSeconds,
                title = title,
                thumbnailUrl = thumbnailUrl,
                status = "FINISHED",
                progress = 100f
            )
        }
    }

    fun updateStatus(id: String, status: String) {
        val index = items.indexOfFirst { it.id == id }
        if (index != -1) {
            val current = items[index]
            items[index] = current.copy(status = status)
        }
    }

    private fun findActivity(context: Context): android.app.Activity? {
        var ctx = context
        while (ctx is android.content.ContextWrapper) {
            if (ctx is android.app.Activity) {
                return ctx
            }
            ctx = ctx.baseContext
        }
        return null
    }

    private fun getContentUriForFilePath(context: Context, filePath: String): android.net.Uri? {
        val file = File(filePath)
        val path = file.absolutePath
        val projection = arrayOf(android.provider.BaseColumns._ID)
        val selection = android.provider.MediaStore.MediaColumns.DATA + "=?"
        val selectionArgs = arrayOf(path)

        // 1. Try MediaStore.Files
        try {
            val filesUri = android.provider.MediaStore.Files.getContentUri("external")
            context.contentResolver.query(filesUri, projection, selection, selectionArgs, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val id = cursor.getLong(cursor.getColumnIndexOrThrow(android.provider.BaseColumns._ID))
                    return android.content.ContentUris.withAppendedId(filesUri, id)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // 2. Try MediaStore.Video.Media
        try {
            val videoUri = android.provider.MediaStore.Video.Media.EXTERNAL_CONTENT_URI
            context.contentResolver.query(videoUri, projection, selection, selectionArgs, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val id = cursor.getLong(cursor.getColumnIndexOrThrow(android.provider.BaseColumns._ID))
                    return android.content.ContentUris.withAppendedId(videoUri, id)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // 3. Try MediaStore.Audio.Media
        try {
            val audioUri = android.provider.MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
            context.contentResolver.query(audioUri, projection, selection, selectionArgs, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val id = cursor.getLong(cursor.getColumnIndexOrThrow(android.provider.BaseColumns._ID))
                    return android.content.ContentUris.withAppendedId(audioUri, id)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return null
    }

    fun delete(context: Context, item: DownloadResult) {
        if (item.filePath.isNotEmpty()) {
            try {
                val file = File(item.filePath)
                var deleted = false

                // 1. Try direct file deletion (works on app-specific external dirs and legacy storage)
                if (file.exists()) {
                    deleted = file.delete()
                }

                // 2. If it still exists or file.delete() returned false, delete via MediaStore item URI
                if (!deleted || file.exists()) {
                    val contentUri = getContentUriForFilePath(context, item.filePath)
                    if (contentUri != null) {
                        try {
                            val rowsDeleted = context.contentResolver.delete(contentUri, null, null)
                            if (rowsDeleted > 0) {
                                deleted = true
                            }
                        } catch (securityEx: SecurityException) {
                            var handled = false
                            // On Android 10 (API 29), handle RecoverableSecurityException
                            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                                val recoverableException = securityEx as? android.app.RecoverableSecurityException
                                    ?: (securityEx.cause as? android.app.RecoverableSecurityException)
                                if (recoverableException != null) {
                                    val intentSender = recoverableException.userAction.actionIntent.intentSender
                                    val activity = findActivity(context)
                                    if (activity != null) {
                                        activity.startIntentSenderForResult(
                                            intentSender,
                                            1002,
                                            null,
                                            0,
                                            0,
                                            0
                                        )
                                        handled = true
                                    }
                                }
                            }
                            // On Android 11+ (API 30+), handle SecurityException via MediaStore.createDeleteRequest
                            if (!handled && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
                                val activity = findActivity(context)
                                if (activity != null) {
                                    val pendingIntent = android.provider.MediaStore.createDeleteRequest(
                                        context.contentResolver,
                                        listOf(contentUri)
                                    )
                                    activity.startIntentSenderForResult(
                                        pendingIntent.intentSender,
                                        1002,
                                        null,
                                        0,
                                        0,
                                        0
                                    )
                                }
                            }
                        }
                    }
                }

                // 3. Notify the MediaScanner that the file was deleted to update the system index
                android.media.MediaScannerConnection.scanFile(
                    context,
                    arrayOf(item.filePath),
                    null,
                    null
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        items.removeAll { it.id == item.id }
        save(context)
    }

    fun refreshFromDisk(context: Context) {
        // 1. Load from saved metadata first
        load(context)

        // 2. Discover physical files on disk to find files added externally
        val publicVideoDir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "Edge")
        val publicMusicDir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC), "Edge")
        val legacyDir = File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "Edge")

        val directories = listOf(publicVideoDir, publicMusicDir, legacyDir)
        val existingPaths = items.map { it.filePath }.filter { it.isNotEmpty() }.toSet()
        val filesToLoad = mutableListOf<File>()

        for (dir in directories) {
            if (dir.exists()) {
                dir.listFiles()
                    ?.filter { it.isFile && !it.name.startsWith(".") }
                    ?.let { filesToLoad.addAll(it) }
            }
        }

        // Sort files by last modified descending
        filesToLoad.sortByDescending { it.lastModified() }

        var changed = false
        filesToLoad.forEach { file ->
            if (file.absolutePath !in existingPaths) {
                val isAudio = file.parentFile?.name == "Music" || 
                               file.parentFile?.parentFile?.name == "Music" ||
                               listOf("mp3", "m4a", "wav", "flac", "ogg", "aac").contains(file.extension.lowercase())
                
                // Add untracked disk files to history
                items.add(
                    DownloadResult(
                        title = file.nameWithoutExtension,
                        filePath = file.absolutePath,
                        thumbnailUrl = "",
                        sourceUrl = "",
                        mediaType = if (isAudio) "AUDIO" else "VIDEO",
                        status = "FINISHED",
                        timestamp = file.lastModified(),
                        sizeBytes = file.length()
                    )
                )
                changed = true
            }
        }

        if (changed) {
            save(context)
        }
    }
}
