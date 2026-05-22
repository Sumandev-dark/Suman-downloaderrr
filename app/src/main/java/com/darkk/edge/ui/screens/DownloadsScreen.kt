package com.darkk.edge.ui.screens

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.darkk.edge.backend.DownloadHistory
import com.darkk.edge.backend.DownloadResult
import com.darkk.edge.backend.VideoExtractor
import com.darkk.edge.ui.components.DownloadConfig
import com.darkk.edge.ui.components.DownloadQuality
import com.darkk.edge.ui.components.DownloadType
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun DownloadsScreen(onNavigateToHome: () -> Unit = {}) {
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        DownloadHistory.refreshFromDisk(context)
    }

    var selectedItemForMenu by remember { mutableStateOf<DownloadResult?>(null) }

    val audioCount = remember(DownloadHistory.items) { DownloadHistory.items.count { it.mediaType.uppercase() == "AUDIO" } }
        val videoCount = remember(DownloadHistory.items) { DownloadHistory.items.count { it.mediaType.uppercase() == "VIDEO" } }
    val countText = remember(audioCount, videoCount) {
        buildString {
            if (audioCount > 0) {
                append("$audioCount audio${if (audioCount > 1) "s" else ""}")
            }
            if (videoCount > 0) {
                if (isNotEmpty()) append(", ")
                append("$videoCount video${if (videoCount > 1) "s" else ""}")
            }
            if (isEmpty()) {
                append("0 items")
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Media Summary Count Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = countText,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                )
            }

            // Downloads List
            if (DownloadHistory.items.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No items in this queue",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(DownloadHistory.items, key = { it.id }) { item ->
                        DownloadItemCard(
                            item = item,
                            onMenuClick = { selectedItemForMenu = item }
                        )
                    }
                }
            }
        }

        // Bottom Sheet modal menu
        if (selectedItemForMenu != null) {
            DownloadDetailBottomSheet(
                item = selectedItemForMenu!!,
                onDismiss = { selectedItemForMenu = null }
            )
        }
    }
}

@Composable
private fun DownloadItemCard(
    item: DownloadResult,
    onMenuClick: () -> Unit
) {
    val file = File(item.filePath)
    val context = LocalContext.current

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                if (item.status == "FINISHED") {
                    openFileInDefaultApp(context, item.filePath)
                } else {
                    onMenuClick()
                }
            },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column {
            // Top thumbnail container
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                // If thumbnail is valid, render it
                if (item.thumbnailUrl.isNotBlank()) {
                    AsyncImage(
                        model = item.thumbnailUrl,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else if (file.exists() && file.isFile) {
                    LocalMediaThumbnail(file = file, modifier = Modifier.fillMaxSize())
                }

                // Overlay status badge top-left
                val statusText = when (item.status) {
                    "DOWNLOADING" -> "Downloading ${item.progress.toInt()}%"
                    "CANCELED" -> "Canceled"
                    else -> "Finished"
                }
                Box(
                    modifier = Modifier
                        .padding(12.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(alpha = 0.7f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )
                }

                // Overlay center download arrow
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                        .align(Alignment.Center),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Download,
                        contentDescription = "Download Arrow",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(28.dp)
                    )
                }

                // Overlay size and duration badge bottom-right
                val durationText = formatDuration(item.durationSeconds)
                val sizeText = formatBytes(if (item.status == "FINISHED") file.length() else item.sizeBytes)
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(alpha = 0.7f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "$sizeText  $durationText",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )
                }
            }

            // Bottom title row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val displayName = item.title.ifBlank { item.sourceUrl }
                Text(
                    text = displayName,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onMenuClick) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Options",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DownloadDetailBottomSheet(
    item: DownloadResult,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sdf = remember { java.text.SimpleDateFormat("dd-MMM-yyyy h:mm a", java.util.Locale.ENGLISH) }
    val formattedDate = remember(item.timestamp) {
        sdf.format(java.util.Date(item.timestamp)).replace("AM", "am").replace("PM", "pm")
    }

    val metadataList = remember { mutableStateListOf<Pair<String, String>>() }
    LaunchedEffect(item) {
        metadataList.clear()
        val file = File(item.filePath)
        if (item.status == "FINISHED" && file.exists() && file.isFile) {
            withContext(Dispatchers.IO) {
                val retriever = MediaMetadataRetriever()
                try {
                    retriever.setDataSource(file.absolutePath)
                    
                    val keys = mapOf(
                        MediaMetadataRetriever.METADATA_KEY_TITLE to "Title",
                        MediaMetadataRetriever.METADATA_KEY_ARTIST to "Artist",
                        MediaMetadataRetriever.METADATA_KEY_ALBUM to "Album",
                        MediaMetadataRetriever.METADATA_KEY_ALBUMARTIST to "Album Artist",
                        MediaMetadataRetriever.METADATA_KEY_AUTHOR to "Author / Creator",
                        MediaMetadataRetriever.METADATA_KEY_COMPOSER to "Composer",
                        MediaMetadataRetriever.METADATA_KEY_WRITER to "Writer",
                        MediaMetadataRetriever.METADATA_KEY_GENRE to "Genre",
                        MediaMetadataRetriever.METADATA_KEY_YEAR to "Year",
                        MediaMetadataRetriever.METADATA_KEY_DATE to "Date Created",
                        MediaMetadataRetriever.METADATA_KEY_MIMETYPE to "Mime Type",
                        MediaMetadataRetriever.METADATA_KEY_BITRATE to "Bitrate"
                    )
                    
                    for ((key, label) in keys) {
                        val value = retriever.extractMetadata(key)
                        if (!value.isNullOrBlank()) {
                            withContext(Dispatchers.Main) {
                                metadataList.add(label to value)
                            }
                        }
                    }
                    
                    val width = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)
                    val height = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)
                    if (!width.isNullOrBlank() && !height.isNullOrBlank()) {
                        withContext(Dispatchers.Main) {
                            metadataList.add("Resolution" to "${width}x${height}")
                        }
                    }
                    
                    val frameRate = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_CAPTURE_FRAMERATE)
                    if (!frameRate.isNullOrBlank()) {
                        withContext(Dispatchers.Main) {
                            metadataList.add("Frame Rate" to "${frameRate} fps")
                        }
                    }
                } catch (e: Exception) {
                    // Ignore
                } finally {
                    try {
                        retriever.release()
                    } catch (_: Exception) {}
                }
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(),
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(bottom = 40.dp, start = 24.dp, end = 24.dp)
        ) {
            // Title link
            val displayTitle = item.title.ifBlank { item.sourceUrl }
            Text(
                text = displayTitle,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Status label
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val (statusIcon, statusLabel) = when (item.status) {
                    "DOWNLOADING" -> Pair(Icons.Default.Download, "Downloading ${item.progress.toInt()}%")
                    "CANCELED" -> Pair(Icons.Default.Cancel, "Canceled")
                    else -> Pair(Icons.Default.CheckCircle, "Finished")
                }
                Icon(
                    imageVector = statusIcon,
                    contentDescription = statusLabel,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = statusLabel,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Actions row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // 1. Delete button
                SheetActionButton(
                    icon = Icons.Default.DeleteOutline,
                    label = "Delete"
                ) {
                    DownloadHistory.delete(context, item)
                    Toast.makeText(context, "Item deleted", Toast.LENGTH_SHORT).show()
                    onDismiss()
                }

                // 2. Copy Link button
                SheetActionButton(
                    icon = Icons.Default.ContentCopy,
                    label = "Copy link"
                ) {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                    val clip = android.content.ClipData.newPlainText("Source URL", item.sourceUrl)
                    clipboard.setPrimaryClip(clip)
                    Toast.makeText(context, "Link copied to clipboard", Toast.LENGTH_SHORT).show()
                    onDismiss()
                }

                // 3. Open Link button
                SheetActionButton(
                    icon = Icons.AutoMirrored.Filled.OpenInNew,
                    label = "Open link"
                ) {
                    try {
                        val intent = Intent(Intent.ACTION_VIEW, android.net.Uri.parse(item.sourceUrl))
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        Toast.makeText(context, "Could not open link: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                    onDismiss()
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 1.dp)
            Spacer(modifier = Modifier.height(24.dp))

            // Media Info Section
            Text(
                text = "Media info",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            // File Downloaded Date
            MediaInfoDetailRow(
                icon = Icons.Default.Download,
                title = "Downloaded on",
                subtitle = formattedDate
            )

            Spacer(modifier = Modifier.height(14.dp))
            val sizeText = formatBytes(if (item.status == "FINISHED") File(item.filePath).length() else item.sizeBytes)
            val durationText = formatDuration(item.durationSeconds)
            MediaInfoDetailRow(
                icon = Icons.Default.Info,
                title = "Size & Duration",
                subtitle = "$sizeText  ·  $durationText"
            )

            if (item.filePath.isNotEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))
                MediaInfoDetailRow(
                    icon = Icons.Default.Folder,
                    title = "File Path",
                    subtitle = item.filePath
                )
            }

            // Extracted metadata keys
            for (meta in metadataList) {
                Spacer(modifier = Modifier.height(14.dp))
                MediaInfoDetailRow(
                    icon = getMetadataIcon(meta.first),
                    title = meta.first,
                    subtitle = meta.second
                )
            }

            // Source Link Info Row
            if (item.sourceUrl.isNotEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))
                MediaInfoDetailRow(
                    icon = Icons.Default.Link,
                    title = "Source Link",
                    subtitle = item.sourceUrl
                )
            }
        }
    }
}

@Composable
private fun getMetadataIcon(label: String): androidx.compose.ui.graphics.vector.ImageVector {
    return when (label) {
        "Title" -> Icons.Default.Title
        "Artist", "Album Artist" -> Icons.Default.Person
        "Album" -> Icons.Default.Album
        "Author / Creator", "Writer" -> Icons.Default.Create
        "Composer" -> Icons.Default.MusicNote
        "Genre" -> Icons.Default.Category
        "Year", "Date Created" -> Icons.Default.Event
        "Mime Type" -> Icons.Default.Info
        "Bitrate" -> Icons.Default.Speed
        "Resolution" -> Icons.Default.AspectRatio
        "Frame Rate" -> Icons.Default.Speed
        else -> Icons.Default.Info
    }
}

@Composable
private fun MediaInfoDetailRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String
) {
    Row(
        verticalAlignment = Alignment.Top,
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}


@Composable
private fun SheetActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isActive: Boolean = false,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(if (isActive) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant)
                .then(
                    if (!isActive) Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                    else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isActive) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
        )
    }
}

@Composable
private fun LocalMediaThumbnail(file: File, modifier: Modifier = Modifier) {
    var thumbnail by remember(file) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(file) {
        withContext(Dispatchers.IO) {
            thumbnail = getLocalMediaThumbnail(file)
        }
    }

    if (thumbnail != null) {
        Image(
            bitmap = thumbnail!!.asImageBitmap(),
            contentDescription = null,
            modifier = modifier,
            contentScale = ContentScale.Crop
        )
    }
}

private fun getLocalMediaThumbnail(file: File): Bitmap? {
    if (!file.exists()) return null
    val retriever = MediaMetadataRetriever()
    return try {
        retriever.setDataSource(file.absolutePath)
        val art = retriever.embeddedPicture
        if (art != null) {
            BitmapFactory.decodeByteArray(art, 0, art.size)
        } else {
            retriever.getFrameAtTime(0, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
        }
    } catch (e: Exception) {
        null
    } finally {
        try {
            retriever.release()
        } catch (_: Exception) {}
    }
}

private fun openFileInDefaultApp(context: Context, filePath: String) {
    val file = File(filePath)
    if (!file.exists()) {
        Toast.makeText(context, "File does not exist", Toast.LENGTH_SHORT).show()
        return
    }

    try {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )

        val extension = file.extension.lowercase()
        val mimeType = when (extension) {
            "mp3", "m4a", "wav", "flac", "ogg", "aac" -> "audio/*"
            "mp4", "mkv", "webm", "avi", "3gp" -> "video/*"
            else -> "*/*"
        }

        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mimeType)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(
            context,
            "Could not open file: ${e.message}",
            Toast.LENGTH_LONG
        ).show()
    }
}

private fun formatBytes(bytes: Long): String {
    if (bytes <= 0L) return "0.00 MB"
    val mb = bytes.toDouble() / (1024 * 1024)
    return "%.2f MB".format(mb)
}

private fun formatDuration(seconds: Long): String {
    if (seconds <= 0) return "00:00"
    val minutes = seconds / 60
    val secs = seconds % 60
    return "%02d:%02d".format(minutes, secs)
}
