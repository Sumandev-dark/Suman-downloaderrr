package com.darkk.edge.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.darkk.edge.backend.VideoExtractor
import com.darkk.edge.backend.VideoFormat
import com.darkk.edge.backend.VideoInfo
import com.darkk.edge.ui.components.DownloadConfig
import com.darkk.edge.ui.components.DownloadQuality
import com.darkk.edge.ui.components.DownloadType
import kotlinx.coroutines.launch
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PlayArrow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen() {
    var url by remember { mutableStateOf("") }
    var isFetchingInfo by remember { mutableStateOf(false) }
    var isDownloading by remember { mutableStateOf(false) }
    var selectedType by remember { mutableStateOf(DownloadType.VIDEO) }
    var selectedFormat by remember { mutableStateOf<VideoFormat?>(null) }
    var videoInfo by remember { mutableStateOf<VideoInfo?>(null) }
    var progress by remember { mutableStateOf(0f) }
    var progressText by remember { mutableStateOf("") }
    var extractedStreamUrl by remember { mutableStateOf<String?>(null) }
    var isExtractingStream by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val availableFormats = remember(videoInfo, selectedType) {
        val type = if (selectedType == DownloadType.VIDEO) "video" else "audio"
        videoInfo?.formats.orEmpty().filter { it.type == type }
    }

    LaunchedEffect(availableFormats, selectedType) {
        selectedFormat = availableFormats.firstOrNull()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = url,
            onValueChange = {
                url = it
                videoInfo = null
                selectedFormat = null
                progress = 0f
                progressText = ""
                extractedStreamUrl = null
            },
            label = { Text("Paste video URL here") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(14.dp))

        if (videoInfo == null) {
            Button(
                onClick = {
                    if (url.isBlank()) {
                        Toast.makeText(context, "Please paste a URL first", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    isFetchingInfo = true
                    progressText = "Fetching video details..."
                    extractedStreamUrl = null
                    scope.launch {
                        videoInfo = VideoExtractor.extractVideoInfo(url.trim())
                        isFetchingInfo = false
                        progressText = if (videoInfo == null) "Could not fetch details." else ""
                    }
                },
                enabled = !isFetchingInfo && !isExtractingStream,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = MaterialTheme.shapes.medium
            ) {
                if (isFetchingInfo) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                }
                Text(if (isFetchingInfo) "Reading Link..." else "Download")
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = {
                    if (url.isBlank()) {
                        Toast.makeText(context, "Please paste a URL first", Toast.LENGTH_SHORT).show()
                        return@OutlinedButton
                    }
                    isExtractingStream = true
                    progressText = "Extracting stream link..."
                    extractedStreamUrl = null
                    scope.launch {
                        val info = VideoExtractor.extractVideoInfo(url.trim())
                        isExtractingStream = false
                        if (info != null && info.streamUrl.isNotBlank()) {
                            extractedStreamUrl = info.streamUrl
                            progressText = ""
                        } else {
                            progressText = "Failed to extract stream link."
                            Toast.makeText(context, "Failed to extract stream link.", Toast.LENGTH_LONG).show()
                        }
                    }
                },
                enabled = !isFetchingInfo && !isExtractingStream,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = MaterialTheme.shapes.medium
            ) {
                if (isExtractingStream) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                }
                Text(if (isExtractingStream) "Extracting Stream..." else "Extract Stream")
            }
        }

        if (videoInfo == null && extractedStreamUrl != null) {
            extractedStreamUrl?.let { streamUrl ->
                Spacer(modifier = Modifier.height(20.dp))
                ExtractedStreamCard(
                    streamUrl = streamUrl,
                    onCopy = {
                        Toast.makeText(context, "Copied stream URL to clipboard", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }

        videoInfo?.let { info ->
            Spacer(modifier = Modifier.height(16.dp))
            VideoDetailsCard(info = info)

            Spacer(modifier = Modifier.height(16.dp))
            MediaTypeSelector(
                selectedType = selectedType,
                onSelected = {
                    selectedType = it
                    progress = 0f
                    progressText = ""
                }
            )

            Spacer(modifier = Modifier.height(12.dp))
            FormatDropdown(
                label = if (selectedType == DownloadType.VIDEO) "Video quality" else "Music quality",
                formats = availableFormats,
                selectedFormat = selectedFormat,
                onSelected = { selectedFormat = it }
            )

            Spacer(modifier = Modifier.height(18.dp))
            Button(
                onClick = {
                    val format = selectedFormat
                    if (format == null) {
                        Toast.makeText(context, "No quality available for this link", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    isDownloading = true
                    progress = 0f
                    progressText = "Starting download..."
                    scope.launch {
                        try {
                            VideoExtractor.downloadVideo(
                                context,
                                url.trim(),
                                DownloadConfig(selectedType, DownloadQuality.BEST, format.id)
                            ) { percent, line ->
                                progress = percent / 100f
                                progressText = line
                            }
                            progress = 1f
                            progressText = "Download complete. Check Downloads."
                        } catch (_: Exception) {
                            progressText = "Download failed."
                        } finally {
                            isDownloading = false
                        }
                    }
                },
                enabled = !isDownloading && selectedFormat != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = MaterialTheme.shapes.medium
            ) {
                Text(if (isDownloading) "Downloading..." else "Download Now")
            }
        }

        if (isDownloading || progressText.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            if (isDownloading) {
                LinearProgressIndicator(
                    progress = { progress.coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
            Text(text = progressText, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun MediaTypeSelector(
    selectedType: DownloadType,
    onSelected: (DownloadType) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        FilterChip(
            selected = selectedType == DownloadType.VIDEO,
            onClick = { onSelected(DownloadType.VIDEO) },
            label = { Text("Video") },
            modifier = Modifier.weight(1f)
        )
        FilterChip(
            selected = selectedType == DownloadType.AUDIO,
            onClick = { onSelected(DownloadType.AUDIO) },
            label = { Text("Music") },
            modifier = Modifier.weight(1f)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FormatDropdown(
    label: String,
    formats: List<VideoFormat>,
    selectedFormat: VideoFormat?,
    onSelected: (VideoFormat) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { if (formats.isNotEmpty()) expanded = !expanded },
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = selectedFormat?.displayLabel().orEmpty(),
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth(),
            enabled = formats.isNotEmpty()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            formats.forEach { format ->
                DropdownMenuItem(
                    text = { Text(format.displayLabel()) },
                    onClick = {
                        onSelected(format)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun VideoDetailsCard(info: VideoInfo) {
    Card(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium) {
        Column {
            if (info.thumbnailUrl.isNotBlank()) {
                AsyncImage(
                    model = info.thumbnailUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp),
                    contentScale = ContentScale.Crop
                )
            }
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = info.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = listOfNotNull(
                        info.uploader.takeIf { it.isNotBlank() },
                        formatDuration(info.durationSeconds).takeIf { it.isNotBlank() },
                        formatViews(info.viewCount).takeIf { it.isNotBlank() },
                        info.extractor.takeIf { it.isNotBlank() }
                    ).joinToString(" • "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun VideoFormat.displayLabel(): String {
    val size = formatBytes(filesize)
    return listOf(label, size.takeIf { it.isNotBlank() }, id).filterNotNull().joinToString(" • ")
}

private fun formatDuration(seconds: Long): String {
    if (seconds <= 0) return ""
    val hours = seconds / 3600
    val minutes = (seconds % 3600) / 60
    val secs = seconds % 60
    return if (hours > 0) "%d:%02d:%02d".format(hours, minutes, secs) else "%d:%02d".format(minutes, secs)
}

private fun formatViews(views: Long): String {
    if (views <= 0) return ""
    return "%,d views".format(views)
}

private fun formatBytes(bytes: Long): String {
    if (bytes <= 0L) return ""
    val units = listOf("B", "KB", "MB", "GB")
    var value = bytes.toDouble()
    var unit = 0
    while (value >= 1024 && unit < units.lastIndex) {
        value /= 1024
        unit++
    }
    return "%.1f %s".format(value, units[unit])
}

@Composable
private fun ExtractedStreamCard(
    streamUrl: String,
    onCopy: () -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = androidx.compose.ui.platform.LocalClipboardManager.current
    val uriHandler = androidx.compose.ui.platform.LocalUriHandler.current

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = "Extracted Stream URL",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.height(10.dp))
            
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 120.dp),
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
                border = androidx.compose.foundation.BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp)
                ) {
                    androidx.compose.foundation.text.selection.SelectionContainer {
                        Text(
                            text = streamUrl,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 5,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        clipboardManager.setText(androidx.compose.ui.text.AnnotatedString(streamUrl))
                        onCopy()
                    },
                    modifier = Modifier.weight(1f),
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Copy")
                }
                
                Button(
                    onClick = {
                        try {
                            uriHandler.openUri(streamUrl)
                        } catch (e: Exception) {
                            Toast.makeText(context, "Could not open browser", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.weight(1f),
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Play",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Play")
                }
            }
        }
    }
}
