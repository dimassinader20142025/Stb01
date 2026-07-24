package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.GeminiProgramAssistant
import com.example.data.db.AppDatabase
import com.example.data.model.ChannelEntity
import com.example.data.model.EpgProgramEntity
import com.example.data.model.PortalEntity
import com.example.data.model.PortalType
import com.example.data.model.RecordingEntity
import com.example.data.model.WatchHistoryEntity
import com.example.data.repository.IptvRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class IptvViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    val repository = IptvRepository(db)

    val activePortal: StateFlow<PortalEntity?> = repository.activePortal
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allPortals: StateFlow<List<PortalEntity>> = repository.allPortals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteChannels: StateFlow<List<ChannelEntity>> = repository.favoriteChannels
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allRecordings: StateFlow<List<RecordingEntity>> = repository.allRecordings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val watchHistory: StateFlow<List<WatchHistoryEntity>> = repository.watchHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedCategory = MutableStateFlow("Toutes")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val categories: StateFlow<List<String>> = activePortal
        .flatMapLatest { portal: PortalEntity? ->
            if (portal != null) repository.getCategoriesForPortal(portal.id) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allChannelsForPortal: StateFlow<List<ChannelEntity>> = activePortal
        .flatMapLatest { portal: PortalEntity? ->
            if (portal != null) repository.getChannelsForPortal(portal.id) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredChannels: StateFlow<List<ChannelEntity>> = combine(
        allChannelsForPortal,
        _selectedCategory,
        _searchQuery
    ) { channelsList: List<ChannelEntity>, category: String, query: String ->
        var list = channelsList
        if (query.isNotBlank()) {
            list = list.filter {
                it.name.contains(query, ignoreCase = true) ||
                it.category.contains(query, ignoreCase = true)
            }
        }
        if (category.isNotBlank() && category != "Toutes") {
            list = list.filter { it.category.equals(category, ignoreCase = true) }
        }
        list
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedChannel = MutableStateFlow<ChannelEntity?>(null)
    val selectedChannel: StateFlow<ChannelEntity?> = _selectedChannel.asStateFlow()

    private val _currentProgram = MutableStateFlow<EpgProgramEntity?>(null)
    val currentProgram: StateFlow<EpgProgramEntity?> = _currentProgram.asStateFlow()

    val channelEpgList: StateFlow<List<EpgProgramEntity>> = _selectedChannel
        .flatMapLatest { channel: ChannelEntity? ->
            if (channel != null) repository.getEpgForChannel(channel.id) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Recording State
    private val _isRecordingActive = MutableStateFlow(false)
    val isRecordingActive: StateFlow<Boolean> = _isRecordingActive.asStateFlow()

    private val _recordingSeconds = MutableStateFlow(0)
    val recordingSeconds: StateFlow<Int> = _recordingSeconds.asStateFlow()

    private var recordingJob: Job? = null

    // Gemini AI Assistant State
    private val _geminiInsight = MutableStateFlow<String?>(null)
    val geminiInsight: StateFlow<String?> = _geminiInsight.asStateFlow()

    private val _isGeminiLoading = MutableStateFlow(false)
    val isGeminiLoading: StateFlow<Boolean> = _isGeminiLoading.asStateFlow()

    private val _geminiError = MutableStateFlow<String?>(null)
    val geminiError: StateFlow<String?> = _geminiError.asStateFlow()

    // Portal Sync / Import State
    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _syncMessage = MutableStateFlow<String?>(null)
    val syncMessage: StateFlow<String?> = _syncMessage.asStateFlow()

    init {
        viewModelScope.launch {
            repository.initializeDefaultDataIfNeeded()
        }
    }

    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectChannel(channel: ChannelEntity) {
        _selectedChannel.value = channel
        _geminiInsight.value = null
        _geminiError.value = null

        viewModelScope.launch {
            repository.logWatchHistory(channel)
            val currProg = repository.getCurrentProgram(channel.id)
            _currentProgram.value = currProg
        }
    }

    fun toggleFavorite(channel: ChannelEntity) {
        viewModelScope.launch {
            repository.toggleFavorite(channel.id, !channel.isFavorite)
        }
    }

    fun switchPortal(portalId: Long) {
        viewModelScope.launch {
            repository.setActivePortal(portalId)
            _selectedCategory.value = "Toutes"
            _selectedChannel.value = null
        }
    }

    fun updatePortal(portal: PortalEntity, autoSync: Boolean = true) {
        viewModelScope.launch {
            repository.updatePortal(portal)
            if (autoSync) {
                syncPortalById(portal.id)
            }
        }
    }

    fun updateActivePortalDetails(name: String, url: String, mac: String, autoSync: Boolean = true) {
        viewModelScope.launch {
            val current = activePortal.value
            if (current != null) {
                val updated = current.copy(
                    name = name,
                    url = url,
                    macAddress = mac
                )
                repository.updatePortal(updated)
                if (autoSync) {
                    _isSyncing.value = true
                    _syncMessage.value = "Mise à jour du portail & importation des chaînes/VOD..."
                    val count = repository.refreshPortalChannelsAndVod(updated)
                    _isSyncing.value = false
                    _syncMessage.value = "$count chaînes & VOD importées avec succès !"
                    delay(3000)
                    _syncMessage.value = null
                }
            }
        }
    }

    fun syncActivePortalChannelsAndVod(m3uContent: String? = null) {
        viewModelScope.launch {
            val current = activePortal.value ?: return@launch
            _isSyncing.value = true
            _syncMessage.value = "Importation et synchronisation des chaînes & VOD..."
            val count = repository.refreshPortalChannelsAndVod(current, m3uContent)
            _isSyncing.value = false
            _syncMessage.value = "$count chaînes & VOD synchronisées !"
            delay(3000)
            _syncMessage.value = null
        }
    }

    fun syncPortalById(portalId: Long) {
        viewModelScope.launch {
            val target = allPortals.value.find { it.id == portalId } ?: activePortal.value
            if (target != null) {
                _isSyncing.value = true
                _syncMessage.value = "Importation pour ${target.name}..."
                val count = repository.refreshPortalChannelsAndVod(target)
                _isSyncing.value = false
                _syncMessage.value = "$count chaînes & VOD chargées !"
                delay(3000)
                _syncMessage.value = null
            }
        }
    }

    fun addPortal(name: String, url: String, type: PortalType, mac: String, m3uContent: String? = null) {
        viewModelScope.launch {
            _isSyncing.value = true
            _syncMessage.value = "Création du portail et importation des chaînes & VOD..."
            val portal = PortalEntity(
                name = name,
                type = type,
                url = url,
                macAddress = mac,
                isActive = true
            )
            val newId = repository.addPortal(portal, m3uContent)
            _selectedCategory.value = "Toutes"
            _isSyncing.value = false
            _syncMessage.value = "Nouveau portail et liste de chaînes VOD importés !"
            delay(3000)
            _syncMessage.value = null
        }
    }

    fun deletePortal(portalId: Long) {
        viewModelScope.launch {
            repository.deletePortal(portalId)
        }
    }

    fun startRecording(channel: ChannelEntity, durationSec: Int = 30) {
        if (_isRecordingActive.value) return
        _isRecordingActive.value = true
        _recordingSeconds.value = 0

        recordingJob = viewModelScope.launch {
            val progTitle = _currentProgram.value?.title ?: "Émission Direct"
            for (sec in 1..durationSec) {
                delay(1000)
                _recordingSeconds.value = sec
            }
            repository.recordStream(channel, progTitle, durationSec.toLong())
            _isRecordingActive.value = false
        }
    }

    fun stopRecording() {
        recordingJob?.cancel()
        _isRecordingActive.value = false
    }

    fun deleteRecording(recordingId: Long) {
        viewModelScope.launch {
            repository.deleteRecording(recordingId)
        }
    }

    fun askGeminiForProgramInsights(programTitle: String, channelName: String, description: String, query: String? = null) {
        viewModelScope.launch {
            _isGeminiLoading.value = true
            _geminiError.value = null
            _geminiInsight.value = null

            val result = GeminiProgramAssistant.getProgramInsights(programTitle, channelName, description, query)
            _isGeminiLoading.value = false

            result.onSuccess { text ->
                _geminiInsight.value = text
            }.onFailure { err ->
                _geminiError.value = err.message ?: "Erreur inconnue de l'assistant IA."
            }
        }
    }
}
