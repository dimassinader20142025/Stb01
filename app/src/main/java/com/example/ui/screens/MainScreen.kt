package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Dvr
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ChannelEntity
import com.example.data.model.EpgProgramEntity
import com.example.data.model.PortalEntity
import com.example.ui.components.FullVideoPlayer
import com.example.ui.components.GeminiInsightDialog
import com.example.ui.viewmodel.IptvViewModel

enum class MainTab(val title: String, val icon: ImageVector) {
    CHANNELS("Chaînes", Icons.Default.Tv),
    EPG("Guide EPG", Icons.Default.CalendarToday),
    FAVORITES("Favoris", Icons.Default.Star),
    RECORDINGS("Enregistrements", Icons.Default.Videocam),
    PORTALS("Portails STB", Icons.Default.Dvr),
    SETTINGS("Paramètres", Icons.Default.Settings)
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: IptvViewModel
) {
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.screenWidthDp > configuration.screenHeightDp

    var currentTab by remember { mutableStateOf(MainTab.CHANNELS) }

    val activePortal by viewModel.activePortal.collectAsState()
    val allPortals by viewModel.allPortals.collectAsState()
    val filteredChannels by viewModel.filteredChannels.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedChannel by viewModel.selectedChannel.collectAsState()
    val currentProgram by viewModel.currentProgram.collectAsState()
    val channelEpgList by viewModel.channelEpgList.collectAsState()
    val favoriteChannels by viewModel.favoriteChannels.collectAsState()
    val allRecordings by viewModel.allRecordings.collectAsState()
    val isRecordingActive by viewModel.isRecordingActive.collectAsState()
    val recordingSeconds by viewModel.recordingSeconds.collectAsState()

    val geminiInsight by viewModel.geminiInsight.collectAsState()
    val isGeminiLoading by viewModel.isGeminiLoading.collectAsState()
    val geminiError by viewModel.geminiError.collectAsState()

    val isSyncing by viewModel.isSyncing.collectAsState()
    val syncMessage by viewModel.syncMessage.collectAsState()

    var showGeminiDialog by remember { mutableStateOf(false) }
    var geminiProgramContext by remember { mutableStateOf<Pair<String, String>?>(null) } // Title, Channel

    var showAiAgentSheet by remember { mutableStateOf(false) }
    @OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
    val aiAgentSheetState = androidx.compose.material3.rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var isPlayerFullScreen by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        if (isLandscape) {
            // Landscape Layout with Navigation Rail
            Row(modifier = Modifier.fillMaxSize()) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ) {
                    Spacer(modifier = Modifier.height(12.dp))
                    MainTab.entries.forEach { tab ->
                        NavigationRailItem(
                            selected = currentTab == tab,
                            onClick = { currentTab = tab },
                            icon = { Icon(imageVector = tab.icon, contentDescription = tab.title) },
                            label = { Text(text = tab.title, fontSize = 11.sp) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                            ),
                            modifier = Modifier.testTag("tab_${tab.name.lowercase()}")
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    StbTopHeader(
                        activePortal = activePortal,
                        isSyncing = isSyncing,
                        syncMessage = syncMessage,
                        onOpenAiAgent = { showAiAgentSheet = true }
                    )
                    TabContent(
                        tab = currentTab,
                        viewModel = viewModel,
                        filteredChannels = filteredChannels,
                        categories = categories,
                        selectedCategory = selectedCategory,
                        searchQuery = searchQuery,
                        selectedChannel = selectedChannel,
                        channelEpgList = channelEpgList,
                        favoriteChannels = favoriteChannels,
                        allRecordings = allRecordings,
                        allPortals = allPortals,
                        activePortal = activePortal,
                        onChannelClick = { channel ->
                            viewModel.selectChannel(channel)
                            isPlayerFullScreen = true
                        },
                        onAskGeminiForProgram = { program ->
                            geminiProgramContext = Pair(program.title, program.channelName)
                            viewModel.askGeminiForProgramInsights(program.title, program.channelName, program.description)
                            showGeminiDialog = true
                        }
                    )
                }
            }
        } else {
            // Portrait Layout with Bottom Navigation Bar
            Scaffold(
                bottomBar = {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 8.dp
                    ) {
                        MainTab.entries.forEach { tab ->
                            NavigationBarItem(
                                selected = currentTab == tab,
                                onClick = { currentTab = tab },
                                icon = { Icon(imageVector = tab.icon, contentDescription = tab.title) },
                                label = { Text(text = tab.title, fontSize = 10.sp, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag("tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    StbTopHeader(
                        activePortal = activePortal,
                        isSyncing = isSyncing,
                        syncMessage = syncMessage,
                        onOpenAiAgent = { showAiAgentSheet = true }
                    )
                    TabContent(
                        tab = currentTab,
                        viewModel = viewModel,
                        filteredChannels = filteredChannels,
                        categories = categories,
                        selectedCategory = selectedCategory,
                        searchQuery = searchQuery,
                        selectedChannel = selectedChannel,
                        channelEpgList = channelEpgList,
                        favoriteChannels = favoriteChannels,
                        allRecordings = allRecordings,
                        allPortals = allPortals,
                        activePortal = activePortal,
                        onChannelClick = { channel ->
                            viewModel.selectChannel(channel)
                            isPlayerFullScreen = true
                        },
                        onAskGeminiForProgram = { program ->
                            geminiProgramContext = Pair(program.title, program.channelName)
                            viewModel.askGeminiForProgramInsights(program.title, program.channelName, program.description)
                            showGeminiDialog = true
                        }
                    )
                }
            }
        }

        // Bottom Playing Bar when channel selected but not fullscreen
        if (selectedChannel != null && !isPlayerFullScreen) {
            val ch = selectedChannel!!
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(bottom = if (isLandscape) 0.dp else 80.dp, start = 12.dp, end = 12.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .clickable { isPlayerFullScreen = true }
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "En lecture",
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = "EN DIRECT : ${ch.name}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = currentProgram?.title ?: "Programme TV",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(MaterialTheme.colorScheme.primary)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Fullscreen,
                            contentDescription = "Plein Écran",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Plein écran",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }

        // Fullscreen Player Modal
        if (isPlayerFullScreen && selectedChannel != null) {
            FullVideoPlayer(
                channel = selectedChannel!!,
                currentProgram = currentProgram,
                allChannels = filteredChannels,
                isRecording = isRecordingActive,
                recordingSeconds = recordingSeconds,
                onStartRecording = { viewModel.startRecording(selectedChannel!!) },
                onStopRecording = { viewModel.stopRecording() },
                onChannelSelect = { viewModel.selectChannel(it) },
                onToggleFavorite = { viewModel.toggleFavorite(it) },
                onAskGemini = {
                    val prog = currentProgram
                    val title = prog?.title ?: "Émission Direct ${selectedChannel!!.name}"
                    geminiProgramContext = Pair(title, selectedChannel!!.name)
                    viewModel.askGeminiForProgramInsights(
                        programTitle = title,
                        channelName = selectedChannel!!.name,
                        description = prog?.description ?: "Diffusion live sur ${selectedChannel!!.name}"
                    )
                    showGeminiDialog = true
                },
                onClosePlayer = { isPlayerFullScreen = false }
            )
        }

        // Gemini AI Dialog
        if (showGeminiDialog) {
            val (progTitle, chName) = geminiProgramContext ?: Pair("Programme TV", "Chaîne")
            GeminiInsightDialog(
                programTitle = progTitle,
                channelName = chName,
                insightText = geminiInsight,
                isLoading = isGeminiLoading,
                errorMessage = geminiError,
                onDismiss = { showGeminiDialog = false },
                onAskCustomQuery = { query ->
                    viewModel.askGeminiForProgramInsights(progTitle, chName, "Diffusion TV Direct", query)
                }
            )
        }

        // Realtime AI Repair Agent Sheet
        if (showAiAgentSheet) {
            com.example.ui.components.AiAgentDiagnosticSheet(
                sheetState = aiAgentSheetState,
                repository = viewModel.repository,
                onDismiss = { showAiAgentSheet = false }
            )
        }
    }
}

@Composable
fun TabContent(
    tab: MainTab,
    viewModel: IptvViewModel,
    filteredChannels: List<ChannelEntity>,
    categories: List<String>,
    selectedCategory: String,
    searchQuery: String,
    selectedChannel: ChannelEntity?,
    channelEpgList: List<EpgProgramEntity>,
    favoriteChannels: List<ChannelEntity>,
    allRecordings: List<com.example.data.model.RecordingEntity>,
    allPortals: List<com.example.data.model.PortalEntity>,
    activePortal: com.example.data.model.PortalEntity?,
    onChannelClick: (ChannelEntity) -> Unit,
    onAskGeminiForProgram: (EpgProgramEntity) -> Unit
) {
    when (tab) {
        MainTab.CHANNELS -> ChannelsScreen(
            channels = filteredChannels,
            categories = categories,
            selectedCategory = selectedCategory,
            searchQuery = searchQuery,
            onCategorySelected = { viewModel.selectCategory(it) },
            onSearchQueryChanged = { viewModel.setSearchQuery(it) },
            onChannelClick = onChannelClick,
            onFavoriteToggle = { viewModel.toggleFavorite(it) },
            onSyncChannelsAndVod = { viewModel.syncActivePortalChannelsAndVod() }
        )
        MainTab.EPG -> EpgScreen(
            channels = filteredChannels,
            selectedChannel = selectedChannel,
            epgPrograms = channelEpgList,
            onSelectChannel = { viewModel.selectChannel(it) },
            onPlayChannel = onChannelClick,
            onAskGeminiForProgram = onAskGeminiForProgram
        )
        MainTab.FAVORITES -> FavoritesScreen(
            favoriteChannels = favoriteChannels,
            onChannelClick = onChannelClick,
            onFavoriteToggle = { viewModel.toggleFavorite(it) }
        )
        MainTab.RECORDINGS -> RecordingsScreen(
            recordings = allRecordings,
            onPlayRecording = { rec ->
                val dummyChannel = ChannelEntity(
                    id = rec.channelId,
                    portalId = 1L,
                    channelNumber = 999,
                    name = rec.channelName,
                    streamUrl = rec.streamUrl
                )
                viewModel.selectChannel(dummyChannel)
            },
            onDeleteRecording = { viewModel.deleteRecording(it) }
        )
        MainTab.PORTALS -> PortalsScreen(
            portals = allPortals,
            activePortal = activePortal,
            onSwitchPortal = { viewModel.switchPortal(it) },
            onAddPortal = { name, url, type, mac, m3uContent ->
                viewModel.addPortal(name, url, type, mac, m3uContent)
            },
            onDeletePortal = { viewModel.deletePortal(it) },
            onSyncPortal = { portalId -> viewModel.syncPortalById(portalId) }
        )
        MainTab.SETTINGS -> SettingsScreen(
            activePortal = activePortal,
            allPortals = allPortals,
            isSyncing = viewModel.isSyncing.collectAsState().value,
            syncMessage = viewModel.syncMessage.collectAsState().value,
            onUpdatePortalDetails = { name, url, mac ->
                viewModel.updateActivePortalDetails(name, url, mac)
            },
            onSwitchPortal = { portalId ->
                viewModel.switchPortal(portalId)
            },
            onSavePortalEntity = { portal ->
                viewModel.updatePortal(portal)
            },
            onSyncChannelsAndVod = {
                viewModel.syncActivePortalChannelsAndVod()
            }
        )
    }
}

@Composable
fun StbTopHeader(
    activePortal: PortalEntity?,
    isSyncing: Boolean = false,
    syncMessage: String? = null,
    onOpenAiAgent: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Tv,
                        contentDescription = "STB Logo",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "STB Emulator",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (isSyncing) {
                        Text(
                            text = "Importation en cours...",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    } else if (!syncMessage.isNullOrBlank()) {
                        Text(
                            text = syncMessage,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                // Agent IA Realtime Badge
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.clickable { onOpenAiAgent() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Agent IA",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Agent IA",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Connection Badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "CONNECTÉ",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // MAC Info Chip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Virtual MAC Address",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = activePortal?.macAddress ?: "00:1A:79:4F:A2:1C",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

