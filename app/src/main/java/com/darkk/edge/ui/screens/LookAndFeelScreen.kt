package com.darkk.edge.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.darkk.edge.ui.theme.ColorSchemes
import com.darkk.edge.ui.theme.CustomTheme
import com.darkk.edge.ui.theme.ThemeSettings

@Composable
fun LookAndFeelScreen(onBack: () -> Unit) {
    androidx.activity.compose.BackHandler(onBack = onBack)
    val context = LocalContext.current
    val isDarkTheme = when (ThemeSettings.darkThemeMode) {
        "ON" -> true
        "OFF" -> false
        else -> isSystemInDarkTheme()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Header Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            // Title
            Text(
                text = "Look & feel",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Normal,
                    fontSize = 32.sp
                ),
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Preview Card Container
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            ) {
                PreviewDownloadCard(isDark = isDarkTheme)
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Quadrant Chips Pager
            val pageCount = 10 // 10 pages * 6 chips/page = 60 schemes
            val pagerState = rememberPagerState(
                initialPage = ThemeSettings.themeIndex / 6,
                pageCount = { pageCount }
            )

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxWidth()
            ) { page ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val startIndex = page * 6
                    for (i in 0 until 6) {
                        val index = startIndex + i
                        if (index < ColorSchemes.list.size) {
                            val theme = ColorSchemes.list[index]
                            val isSelected = ThemeSettings.themeIndex == index && !ThemeSettings.dynamicColor
                            ColorSchemeQuadChip(
                                theme = theme,
                                isDark = isDarkTheme,
                                isSelected = isSelected,
                                onClick = {
                                    ThemeSettings.saveThemeIndex(context, index)
                                    ThemeSettings.saveDynamicColor(context, false)
                                }
                            )
                        } else {
                            Spacer(modifier = Modifier.size(56.dp))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Page Indicator Dots
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                repeat(pageCount) { index ->
                    val isSelected = pagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Customization Options List
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
            ) {
                // Dynamic Color Toggle
                SettingsSwitchRow(
                    icon = Icons.Default.Edit,
                    title = "Dynamic color",
                    subtitle = "Apply colors from wallpapers to the app theme",
                    checked = ThemeSettings.dynamicColor,
                    onCheckedChange = { checked ->
                        ThemeSettings.saveDynamicColor(context, checked)
                    }
                )

                // Dark Theme Toggle
                val darkThemeSubtitle = when (ThemeSettings.darkThemeMode) {
                    "ON" -> "On"
                    "OFF" -> "Off"
                    else -> "System"
                }
                SettingsSwitchRow(
                    icon = Icons.Default.LightMode,
                    title = "Dark theme",
                    subtitle = darkThemeSubtitle,
                    checked = ThemeSettings.darkThemeMode == "ON",
                    onCheckedChange = { checked ->
                        val newMode = if (checked) "ON" else "SYSTEM"
                        ThemeSettings.saveDarkThemeMode(context, newMode)
                    }
                )

                // Display Language Card
                SettingsClickableRow(
                    icon = Icons.Default.Language,
                    title = "Display language",
                    subtitle = "English (India)",
                    onClick = {
                        Toast.makeText(context, "English (India) is selected", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }
    }
}

@Composable
fun PreviewDownloadCard(isDark: Boolean) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column {
            // Media Image/Artwork Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            ) {
                // Draw abstract doodle canvas matching screenshot aesthetics
                AbstractArtBackground()

                // Overlay Status Badge top-left: "Downloading"
                Box(
                    modifier = Modifier
                        .padding(12.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color.Black.copy(alpha = 0.8f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Downloading",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 11.sp
                        )
                    )
                }

                // Overlay Center Pause Button
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .align(Alignment.Center)
                ) {
                    // Circular track outline
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.4f),
                            style = Stroke(width = 3.dp.toPx())
                        )
                    }
                    // Animated/Progress circular track (colored with Theme primary)
                    val primaryColor = MaterialTheme.colorScheme.primary
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawArc(
                            color = primaryColor,
                            startAngle = -90f,
                            sweepAngle = 240f, // 2/3 progress
                            useCenter = false,
                            style = Stroke(width = 3.dp.toPx())
                        )
                    }
                    // Pause bars in center
                    Row(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .wrapContentSize(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 5.dp, height = 18.dp)
                                .clip(RoundedCornerShape(1.dp))
                                .background(primaryColor)
                        )
                        Box(
                            modifier = Modifier
                                .size(width = 5.dp, height = 18.dp)
                                .clip(RoundedCornerShape(1.dp))
                                .background(primaryColor)
                        )
                    }
                }

                // Overlay duration and size badge bottom-right
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color.Black.copy(alpha = 0.8f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "0.00 MB  00:00",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 11.sp
                        )
                    )
                }
            }

            // Title & Info section
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Video title sample text",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Video creator sample text",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = {}) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Options",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun AbstractArtBackground() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        // Draw the solid yellow-green background
        drawRect(color = Color(0xFFC4C535))

        val strokeWidth = 3.dp.toPx()
        val paintColor = Color.Black.copy(alpha = 0.65f)

        // Draw doodle circles/loops
        drawCircle(
            color = paintColor,
            radius = 32.dp.toPx(),
            center = androidx.compose.ui.geometry.Offset(x = size.width * 0.15f, y = size.height * 0.5f),
            style = Stroke(width = strokeWidth)
        )

        // Abstract bezier paths
        val path1 = androidx.compose.ui.graphics.Path().apply {
            moveTo(0f, size.height * 0.3f)
            quadraticTo(
                size.width * 0.2f, size.height * 0.8f,
                size.width * 0.4f, size.height * 0.4f
            )
            quadraticTo(
                size.width * 0.6f, size.height * 0.1f,
                size.width * 0.8f, size.height * 0.7f
            )
            quadraticTo(
                size.width * 0.9f, size.height * 0.9f,
                size.width, size.height * 0.5f
            )
        }
        drawPath(
            path = path1,
            color = paintColor,
            style = Stroke(width = strokeWidth)
        )

        // Simple abstract face shapes
        drawArc(
            color = paintColor,
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = androidx.compose.ui.geometry.Offset(size.width * 0.72f, size.height * 0.25f),
            size = androidx.compose.ui.geometry.Size(48.dp.toPx(), 64.dp.toPx()),
            style = Stroke(width = strokeWidth)
        )
        
        // Draw eye points and nose curves inside the abstract face
        drawCircle(
            color = paintColor,
            radius = 2.dp.toPx(),
            center = androidx.compose.ui.geometry.Offset(x = size.width * 0.77f, y = size.height * 0.4f)
        )
        drawCircle(
            color = paintColor,
            radius = 2.dp.toPx(),
            center = androidx.compose.ui.geometry.Offset(x = size.width * 0.83f, y = size.height * 0.4f)
        )
        
        val nosePath = androidx.compose.ui.graphics.Path().apply {
            moveTo(size.width * 0.8f, size.height * 0.42f)
            quadraticTo(
                size.width * 0.82f, size.height * 0.5f,
                size.width * 0.78f, size.height * 0.52f
            )
        }
        drawPath(
            path = nosePath,
            color = paintColor,
            style = Stroke(width = strokeWidth)
        )
    }
}

@Composable
fun ColorSchemeQuadChip(
    theme: CustomTheme,
    isDark: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val primary = if (isDark) theme.primaryDark else theme.primaryLight
    val secondary = if (isDark) theme.secondaryDark else theme.secondaryLight
    val tertiary = if (isDark) theme.tertiaryDark else theme.tertiaryLight
    val background = if (isDark) theme.backgroundDark else theme.backgroundLight

    // In the screenshots, the chip is a rounded square containing a circle split in 4 quadrants
    Card(
        modifier = Modifier
            .size(56.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .border(
                width = if (isSelected) 2.dp else 0.dp,
                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                shape = RoundedCornerShape(16.dp)
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = background.copy(alpha = 0.25f)
        )
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(36.dp)) {
                // Draw 4 quadrants of a circle
                // Top-Left (180 to 270)
                drawArc(
                    color = primary,
                    startAngle = 180f,
                    sweepAngle = 90f,
                    useCenter = true
                )
                // Top-Right (270 to 360)
                drawArc(
                    color = secondary,
                    startAngle = 270f,
                    sweepAngle = 90f,
                    useCenter = true
                )
                // Bottom-Right (0 to 90)
                drawArc(
                    color = background,
                    startAngle = 0f,
                    sweepAngle = 90f,
                    useCenter = true
                )
                // Bottom-Left (90 to 180)
                drawArc(
                    color = tertiary,
                    startAngle = 90f,
                    sweepAngle = 90f,
                    useCenter = true
                )
            }
        }
    }
}

@Composable
fun SettingsSwitchRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp
                ),
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            thumbContent = if (checked) {
                {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        modifier = Modifier.size(SwitchDefaults.IconSize)
                    )
                }
            } else null
        )
    }
}

@Composable
fun SettingsClickableRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp
                ),
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
