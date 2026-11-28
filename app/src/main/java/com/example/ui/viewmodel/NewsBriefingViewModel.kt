package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.entity.UserBriefingEntity
import com.example.data.remote.gemini.GeminiClient
import com.example.data.remote.gemini.GeneratedNewsSummary
import com.example.data.repository.UserBriefingRepository
import com.example.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NewsBriefingUiState(
    val availableTopics: List<String> = listOf(
        "Artificial Intelligence",
        "Developer Tools",
        "Product Management",
        "AI Agents",
        "Software Engineering",
        "Startups",
        "Machine Learning",
        "Cloud & Infra",
        "Cybersecurity",
        "Research"
    ),
    val selectedTopics: Set<String> = setOf(
        "Artificial Intelligence",
        "Developer Tools",
        "Product Management"
    ),
    val activeFilterTopic: String? = null,
    val customTopicInput: String = "",
    val summaries: List<GeneratedNewsSummary> = emptyList(),
    val savedRoomBriefings: List<UserBriefingEntity> = emptyList(),
    val savedTitles: Set<String> = emptySet(),
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val lastGeneratedTime: Long = 0L,
    val successToast: String? = null
)

class NewsBriefingViewModel(
    private val geminiClient: GeminiClient,
    private val userBriefingRepository: UserBriefingRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(NewsBriefingUiState())
    val uiState: StateFlow<NewsBriefingUiState> = _uiState.asStateFlow()

    init {
        // Sync with User's preferred topics from UserRepository
        viewModelScope.launch {
            userRepository.userProfile.collectLatest { profile ->
                if (profile.selectedTopics.isNotEmpty()) {
                    _uiState.update { current ->
                        val combinedAvailable = (current.availableTopics + profile.selectedTopics).distinct()
                        current.copy(
                            availableTopics = combinedAvailable,
                            selectedTopics = profile.selectedTopics.toSet()
                        )
                    }
                }
            }
        }

        // Observe Room Saved Briefings
        viewModelScope.launch {
            userBriefingRepository.getAllBriefings().collectLatest { briefings ->
                _uiState.update { current ->
                    current.copy(
                        savedRoomBriefings = briefings,
                        savedTitles = briefings.map { it.title.trim().lowercase() }.toSet()
                    )
                }
            }
        }

        // Generate initial batch on first launch
        generateSummaries()
    }

    fun toggleTopic(topic: String) {
        _uiState.update { current ->
            val updated = current.selectedTopics.toMutableSet()
            if (updated.contains(topic)) {
                if (updated.size > 1) { // Keep at least one topic
                    updated.remove(topic)
                }
            } else {
                updated.add(topic)
            }
            current.copy(selectedTopics = updated)
        }
    }

    fun setTopicFilter(topic: String?) {
        _uiState.update { it.copy(activeFilterTopic = topic) }
    }

    fun updateCustomTopicInput(text: String) {
        _uiState.update { it.copy(customTopicInput = text) }
    }

    fun addCustomTopic() {
        val topic = _uiState.value.customTopicInput.trim()
        if (topic.isNotBlank()) {
            _uiState.update { current ->
                val newAvailable = (current.availableTopics + topic).distinct()
                val newSelected = current.selectedTopics + topic
                current.copy(
                    availableTopics = newAvailable,
                    selectedTopics = newSelected,
                    customTopicInput = ""
                )
            }
        }
    }

    fun generateSummaries() {
        viewModelScope.launch {
            val currentState = _uiState.value
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successToast = null) }

            val topicsList = currentState.selectedTopics.toList()
            val userBio = userRepository.userProfile.value.bio

            val result = geminiClient.generatePersonalizedSummaries(
                topics = topicsList,
                userBio = userBio
            )

            result.onSuccess { generatedList ->
                _uiState.update {
                    it.copy(
                        summaries = generatedList,
                        isLoading = false,
                        lastGeneratedTime = System.currentTimeMillis(),
                        errorMessage = null,
                        successToast = "Briefing updated via Gemini intelligence"
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = err.localizedMessage ?: "Failed to generate briefing. Please try again."
                    )
                }
            }
        }
    }

    fun saveBriefingToRoom(summary: GeneratedNewsSummary) {
        viewModelScope.launch {
            try {
                userBriefingRepository.createBriefing(
                    title = summary.title,
                    topic = summary.topic,
                    summary = summary.summary,
                    whyItMatters = summary.whyItMatters,
                    keyTakeaways = summary.keyTakeaways,
                    sourceNotes = summary.sourceNotes
                )
                _uiState.update {
                    it.copy(successToast = "Saved to Briefing Vault")
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(errorMessage = "Could not save briefing: ${e.message}")
                }
            }
        }
    }

    fun removeSavedBriefingByTitle(title: String) {
        viewModelScope.launch {
            val found = _uiState.value.savedRoomBriefings.firstOrNull {
                it.title.equals(title, ignoreCase = true)
            }
            if (found != null) {
                userBriefingRepository.deleteBriefingById(found.id)
                _uiState.update {
                    it.copy(successToast = "Removed from Vault")
                }
            }
        }
    }

    fun clearToast() {
        _uiState.update { it.copy(successToast = null, errorMessage = null) }
    }
}

class NewsBriefingViewModelFactory(
    private val geminiClient: GeminiClient,
    private val userBriefingRepository: UserBriefingRepository,
    private val userRepository: UserRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(NewsBriefingViewModel::class.java)) {
            return NewsBriefingViewModel(geminiClient, userBriefingRepository, userRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
