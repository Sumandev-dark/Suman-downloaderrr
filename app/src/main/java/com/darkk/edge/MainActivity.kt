package com.darkk.edge

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.unit.dp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import com.darkk.edge.ui.components.DownloadBottomSheet
import com.darkk.edge.ui.components.GlassPillNavBar
import com.darkk.edge.ui.components.TopBar
import com.darkk.edge.ui.screens.DownloadsScreen
import com.darkk.edge.ui.screens.HomeScreen
import com.darkk.edge.ui.screens.SettingsScreen
import com.darkk.edge.ui.screens.LookAndFeelScreen
import com.darkk.edge.ui.theme.EdgeTheme

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.Manifest
import android.os.Build
import android.widget.Toast
import android.content.Context
import com.darkk.edge.backend.VideoExtractor
import kotlinx.coroutines.launch
import androidx.activity.compose.BackHandler

class MainActivity : ComponentActivity() {
    private val sharedUrlState = mutableStateOf<String?>(null)

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        if (intent?.action == Intent.ACTION_SEND && intent.type == "text/plain") {
            sharedUrlState.value = intent.getStringExtra(Intent.EXTRA_TEXT)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleIntent(intent)
        
        setContent {
            EdgeTheme {
                var lookAndFeelVisible by remember { mutableStateOf(false) }
                val pagerState = androidx.compose.foundation.pager.rememberPagerState(
                    initialPage = 0,
                    pageCount = { if (lookAndFeelVisible) 4 else 3 }
                )
                val routes = remember { listOf("home", "downloads", "settings") }
                val scope = rememberCoroutineScope()
                var currentRoute by remember { mutableStateOf("home") }

                LaunchedEffect(pagerState.currentPage) {
                    if (pagerState.currentPage < routes.size) {
                        currentRoute = routes[pagerState.currentPage]
                    }
                }

                LaunchedEffect(pagerState.currentPage, pagerState.isScrollInProgress) {
                    if (pagerState.currentPage < 3 && !pagerState.isScrollInProgress) {
                        lookAndFeelVisible = false
                    }
                }

                LaunchedEffect(lookAndFeelVisible) {
                    if (lookAndFeelVisible) {
                        pagerState.animateScrollToPage(3)
                    }
                }

                if (pagerState.currentPage == 1 || pagerState.currentPage == 2) {
                    BackHandler {
                        scope.launch {
                            pagerState.animateScrollToPage(0)
                        }
                    }
                }

                val sharedUrl = sharedUrlState.value
                var showBottomSheet by remember { mutableStateOf(sharedUrl != null) }

                LaunchedEffect(sharedUrl) {
                    if (sharedUrl != null) showBottomSheet = true
                }

                // Permission Launcher
                val storagePermissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestPermission()
                ) { isGranted ->
                    // Handle result
                }

                LaunchedEffect(Unit) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        storagePermissionLauncher.launch(Manifest.permission.READ_MEDIA_VIDEO)
                    } else {
                        storagePermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    }
                }

                val showBars = pagerState.currentPage != 3

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        if (showBars) {
                            TopBar(
                                title = when (currentRoute) {
                                    "home" -> "Edge Downloader"
                                    "downloads" -> "Downloads"
                                    "settings" -> "Settings"
                                    else -> "Edge"
                                }
                            )
                        }
                    },
                    bottomBar = {
                        if (showBars) {
                            GlassPillNavBar(
                                currentRoute = currentRoute,
                                onNavigate = { route ->
                                    val index = routes.indexOf(route)
                                    if (index >= 0) {
                                        scope.launch {
                                            pagerState.animateScrollToPage(index)
                                        }
                                    }
                                }
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(if (showBars) innerPadding else PaddingValues(0.dp))
                    ) {
                        androidx.compose.foundation.pager.HorizontalPager(
                            state = pagerState,
                            modifier = Modifier.fillMaxSize()
                        ) { page ->
                            when (page) {
                                0 -> HomeScreen()
                                1 -> DownloadsScreen(onNavigateToHome = {
                                    scope.launch {
                                        pagerState.animateScrollToPage(0)
                                    }
                                })
                                2 -> SettingsScreen(onNavigateToLookAndFeel = {
                                    lookAndFeelVisible = true
                                })
                                3 -> LookAndFeelScreen(onBack = {
                                    scope.launch {
                                        pagerState.animateScrollToPage(2)
                                    }
                                })
                            }
                        }
                    }

                    val context = androidx.compose.ui.platform.LocalContext.current

                    if (showBottomSheet && sharedUrl != null) {
                        DownloadBottomSheet(
                            url = sharedUrl,
                            onDownloadClick = { config ->
                                scope.launch {
                                    VideoExtractor.downloadVideo(context, sharedUrl, config) { progress, line ->
                                        // Update notification or UI if needed
                                    }
                                    showBottomSheet = false
                                    sharedUrlState.value = null // Reset state
                                    Toast.makeText(context as Context, "Download Started", Toast.LENGTH_SHORT).show()
                                }
                            },
                            onDismiss = { 
                                showBottomSheet = false 
                                sharedUrlState.value = null // Reset state
                            }
                        )
                    }
                }
            }
        }
    }
}
