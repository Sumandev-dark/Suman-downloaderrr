package com.darkk.edge.backend

import android.content.Context
import android.os.Environment
import android.util.Log
import android.widget.Toast
import com.chaquo.python.Python
import com.darkk.edge.ui.components.DownloadConfig
import com.darkk.edge.ui.components.DownloadQuality
import com.darkk.edge.ui.components.DownloadType
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

object VideoExtractor {
    private const val TAG = "VideoExtractor"
    private const val PY_MODULE = "ytdlp_bridge"

    suspend fun init(context: Context) = withContext(Dispatchers.IO) {
        ensurePython()
    }

    suspend fun extractVideoInfo(url: String): VideoInfo? = withContext(Dispatchers.IO) {
        try {
            val json = ensurePython()
                .getModule(PY_MODULE)
                .callAttr("extract_info", url)
                .toString()
            val data = JSONObject(json)
            VideoInfo(
                title = data.optString("title", "Video"),
                url = data.optString("webpage_url", url),
                thumbnailUrl = data.optString("thumbnail", ""),
                uploader = data.optString("uploader", ""),
                durationSeconds = data.optLong("duration", 0L),
                viewCount = data.optLong("view_count", 0L),
                description = data.optString("description", ""),
                extractor = data.optString("extractor", ""),
                formats = parseFormats(data.optJSONArray("formats") ?: JSONArray()),
                streamUrl = data.optString("stream_url", "")
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error extracting video info", e)
            null
        }
    }

    suspend fun downloadVideo(
        context: Context,
        url: String,
        config: DownloadConfig = DownloadConfig(DownloadType.VIDEO, DownloadQuality.BEST),
        onProgress: (Float, String) -> Unit
    ): DownloadResult = coroutineScope {
        val downloadId = java.util.UUID.randomUUID().toString()
        val placeholder = DownloadResult(
            id = downloadId,
            title = url,
            filePath = "",
            thumbnailUrl = "",
            sourceUrl = url,
            mediaType = config.type.name,
            status = "DOWNLOADING",
            progress = 0f,
            timestamp = System.currentTimeMillis()
        )
        withContext(Dispatchers.Main) {
            DownloadHistory.add(placeholder)
            DownloadHistory.save(context)
        }

        try {
            val tempDownloadDir = File(
                context.getExternalFilesDir(null),
                "temp_downloads"
            )
            if (!tempDownloadDir.exists()) tempDownloadDir.mkdirs()
            val progressFile = File(context.cacheDir, "yt_dlp_progress.json")
            progressFile.delete()

            var pollingJob: Job? = null
            pollingJob = launch(Dispatchers.IO) {
                while (true) {
                    if (progressFile.exists()) {
                        val progress = runCatching { JSONObject(progressFile.readText()) }.getOrNull()
                        if (progress != null) {
                            val percent = progress.optDouble("percent", 0.0).toFloat().coerceIn(0f, 100f)
                            val eta = progress.optLong("eta", 0L)
                            val status = progress.optString("status", "downloading")
                            withContext(Dispatchers.Main) {
                                DownloadHistory.updateProgress(downloadId, percent, eta)
                                onProgress(percent, "${percent.toInt()}% • $status • ETA ${eta}s")
                            }
                        }
                    }
                    delay(500)
                }
            }

            val resultJson = withContext(Dispatchers.IO) {
                ensurePython()
                    .getModule(PY_MODULE)
                    .callAttr(
                        "download",
                        url,
                        tempDownloadDir.absolutePath,
                        config.type.name.lowercase(),
                        config.quality.name.lowercase(),
                        config.formatId ?: "",
                        progressFile.absolutePath
                    )
                    .toString()
            }
            pollingJob.cancel()

            val result = JSONObject(resultJson)
            val tempPath = result.optString("filepath", tempDownloadDir.absolutePath)
            val tempFile = File(tempPath)

            val finalFile = if (tempFile.exists() && tempFile.isFile) {
                val publicDirType = if (config.type == DownloadType.AUDIO) {
                    Environment.DIRECTORY_MUSIC
                } else {
                    Environment.DIRECTORY_DOWNLOADS
                }
                val publicDir = File(
                    Environment.getExternalStoragePublicDirectory(publicDirType),
                    "Edge"
                )
                if (!publicDir.exists()) publicDir.mkdirs()

                val destFile = File(publicDir, tempFile.name)
                try {
                    tempFile.copyTo(destFile, overwrite = true)
                    tempFile.delete()
                    // Register with media scanner so it's indexed immediately
                    android.media.MediaScannerConnection.scanFile(
                        context,
                        arrayOf(destFile.absolutePath),
                        null,
                        null
                    )
                    destFile
                } catch (e: Exception) {
                    Log.e(TAG, "Error copying file to public directory, keeping temp", e)
                    tempFile
                }
            } else {
                tempFile
            }

            val path = finalFile.absolutePath
            val duration = result.optLong("duration", 0L)
            val title = result.optString("title", finalFile.nameWithoutExtension)
            val thumbnail = result.optString("thumbnail", "")

            withContext(Dispatchers.Main) {
                DownloadHistory.updateFinished(
                    id = downloadId,
                    filePath = path,
                    sizeBytes = finalFile.length(),
                    durationSeconds = duration,
                    title = title,
                    thumbnailUrl = thumbnail
                )
                DownloadHistory.save(context)
                onProgress(100f, "Saved: $path")
                Toast.makeText(context, "Saved: ${finalFile.parentFile?.name}/${finalFile.name}", Toast.LENGTH_LONG).show()
            }
            DownloadHistory.items.firstOrNull { it.id == downloadId } ?: placeholder.copy(
                filePath = path,
                sizeBytes = finalFile.length(),
                durationSeconds = duration,
                title = title,
                thumbnailUrl = thumbnail,
                status = "FINISHED",
                progress = 100f
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error downloading video", e)
            withContext(Dispatchers.Main) {
                DownloadHistory.updateStatus(downloadId, "CANCELED")
                DownloadHistory.save(context)
                Toast.makeText(context, "Download failed: ${e.message}", Toast.LENGTH_LONG).show()
            }
            throw e
        }
    }

    private fun parseFormats(array: JSONArray): List<VideoFormat> {
        return buildList {
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                add(
                    VideoFormat(
                        id = item.optString("id"),
                        label = item.optString("label"),
                        type = item.optString("type"),
                        ext = item.optString("ext"),
                        height = item.optInt("height", 0),
                        abr = item.optDouble("abr", 0.0),
                        filesize = item.optLong("filesize", 0L),
                        url = item.optString("url", "")
                    )
                )
            }
        }
    }

    private fun ensurePython(): Python {
        if (!Python.isStarted()) {
            throw IllegalStateException("Python backend is not initialized")
        }
        return Python.getInstance()
    }
}

data class VideoInfo(
    val title: String,
    val url: String,
    val thumbnailUrl: String,
    val uploader: String,
    val durationSeconds: Long,
    val viewCount: Long,
    val description: String,
    val extractor: String,
    val formats: List<VideoFormat>,
    val streamUrl: String = ""
)

data class VideoFormat(
    val id: String,
    val label: String,
    val type: String,
    val ext: String,
    val height: Int,
    val abr: Double,
    val filesize: Long,
    val url: String = ""
)

data class DownloadResult(
    val id: String = java.util.UUID.randomUUID().toString(),
    val title: String,
    val filePath: String,
    val thumbnailUrl: String,
    val sourceUrl: String,
    val mediaType: String,
    val status: String = "FINISHED", // "FINISHED", "DOWNLOADING", "CANCELED"
    val timestamp: Long = System.currentTimeMillis(),
    val durationSeconds: Long = 0L,
    val sizeBytes: Long = 0L,
    val progress: Float = 100f,
    val eta: Long = 0L
)
