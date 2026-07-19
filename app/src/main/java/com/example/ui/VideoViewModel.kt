package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.BuildConfig
import com.example.data.AppDatabase
import com.example.data.VideoGeneration
import com.example.data.VideoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class VideoViewModel(application: Application) : AndroidViewModel(application) {

    private val database: AppDatabase by lazy {
        Room.databaseBuilder(
            application,
            AppDatabase::class.java,
            "kb_editz_videos.db"
        ).fallbackToDestructiveMigration().build()
    }

    private val repository: VideoRepository by lazy {
        VideoRepository(application, database.videoGenerationDao())
    }

    // List of all generations from DB
    val history: StateFlow<List<VideoGeneration>> = repository.allGenerations
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Form inputs and screen states
    private val _selectedImageUri = MutableStateFlow<Uri?>(null)
    val selectedImageUri: StateFlow<Uri?> = _selectedImageUri.asStateFlow()

    private val _prompt = MutableStateFlow("")
    val prompt: StateFlow<String> = _prompt.asStateFlow()

    private val _aspectRatio = MutableStateFlow("16:9") // "16:9" or "9:16"
    val aspectRatio: StateFlow<String> = _aspectRatio.asStateFlow()

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    private val _playingVideo = MutableStateFlow<VideoGeneration?>(null)
    val playingVideo: StateFlow<VideoGeneration?> = _playingVideo.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        resumePendingGenerations()
    }

    fun setSelectedImageUri(uri: Uri?) {
        _selectedImageUri.value = uri
    }

    fun setPrompt(text: String) {
        _prompt.value = text
    }

    fun setAspectRatio(ratio: String) {
        _aspectRatio.value = ratio
    }

    fun selectVideoToPlay(video: VideoGeneration?) {
        _playingVideo.value = video
    }

    fun clearError() {
        _error.value = null
    }

    private fun resumePendingGenerations() {
        viewModelScope.launch {
            try {
                val pending = repository.getPendingGenerations()
                val apiKey = BuildConfig.GEMINI_API_KEY
                if (apiKey.isNotEmpty() && apiKey != "MY_GEMINI_API_KEY") {
                    for (gen in pending) {
                        if (gen.operationName != null) {
                            launch {
                                repository.pollOperation(gen, apiKey)
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun triggerGeneration() {
        val currentPrompt = _prompt.value.trim()
        val currentImage = _selectedImageUri.value
        val currentRatio = _aspectRatio.value

        if (currentPrompt.isEmpty()) {
            _error.value = "Please enter an animation prompt"
            return
        }

        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            _error.value = "Gemini/Veo API Key is missing. Please add it via the Secrets panel in AI Studio."
            return
        }

        viewModelScope.launch {
            _isGenerating.value = true
            try {
                repository.generateVideo(
                    prompt = currentPrompt,
                    aspectRatio = currentRatio,
                    imageUri = currentImage
                )
                // Clear inputs on success triggering
                _prompt.value = ""
                _selectedImageUri.value = null
            } catch (e: Exception) {
                e.printStackTrace()
                _error.value = e.localizedMessage ?: "Failed to generate video"
            } finally {
                _isGenerating.value = false
            }
        }
    }

    fun deleteGeneration(id: Int) {
        viewModelScope.launch {
            repository.delete(id)
            if (_playingVideo.value?.id == id) {
                _playingVideo.value = null
            }
        }
    }
}
