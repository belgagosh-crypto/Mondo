package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.WorkerEntity
import com.example.data.WorkerRepository
import com.example.model.TradeCategory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

data class DirectoryUiState(
    val allWorkers: List<WorkerEntity> = emptyList(),
    val filteredWorkers: List<WorkerEntity> = emptyList(),
    val favoriteWorkers: List<WorkerEntity> = emptyList(),
    val tradeCounts: Map<TradeCategory, Pair<Int, Int>> = emptyMap(),
    val searchQuery: String = "",
    val selectedTrade: TradeCategory? = null,
    val availableOnly: Boolean = false,
    val totalCount: Int = 0,
    val availableCount: Int = 0,
    val favoriteCount: Int = 0,
    val isLoading: Boolean = true
)

sealed interface UiEvent {
    data class WorkerSaved(val workerName: String) : UiEvent
    data class WorkerDeleted(val workerName: String) : UiEvent
    data object SaveFailed : UiEvent
    data object BackupExported : UiEvent
    data class BackupImported(val count: Int) : UiEvent
    data object BackupFailed : UiEvent
}

class WorkersViewModel(
    private val repository: WorkerRepository
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedTrade = MutableStateFlow<TradeCategory?>(null)
    private val availableOnly = MutableStateFlow(false)

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _events = MutableSharedFlow<UiEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    val uiState: StateFlow<DirectoryUiState> = combine(
        repository.allWorkers,
        searchQuery,
        selectedTrade,
        availableOnly
    ) { workers, query, trade, onlyAvailable ->
        val normalizedQuery = query.trim().lowercase()
        val filtered = workers.filter { worker ->
            val matchesTrade = trade == null || worker.trade == trade
            val matchesAvailability = !onlyAvailable || worker.isAvailable
            val matchesQuery = normalizedQuery.isEmpty() ||
                worker.name.lowercase().contains(normalizedQuery) ||
                worker.trade.titleAr.lowercase().contains(normalizedQuery) ||
                worker.cityOrArea.lowercase().contains(normalizedQuery) ||
                worker.phone.lowercase().contains(normalizedQuery) ||
                worker.notes.lowercase().contains(normalizedQuery)
            matchesTrade && matchesAvailability && matchesQuery
        }

        val counts = TradeCategory.entries.associateWith { category ->
            val inCategory = workers.filter { it.trade == category }
            inCategory.size to inCategory.count { it.isAvailable }
        }

        DirectoryUiState(
            allWorkers = workers,
            filteredWorkers = filtered,
            favoriteWorkers = workers.filter { it.isFavorite },
            tradeCounts = counts,
            searchQuery = query,
            selectedTrade = trade,
            availableOnly = onlyAvailable,
            totalCount = workers.size,
            availableCount = workers.count { it.isAvailable },
            favoriteCount = workers.count { it.isFavorite },
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DirectoryUiState()
    )

    fun observeWorker(id: Long): Flow<WorkerEntity?> = repository.observeWorker(id)

    suspend fun getWorkerById(id: Long): WorkerEntity? = repository.getWorker(id)

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun selectTrade(trade: TradeCategory?) {
        selectedTrade.value = trade
    }

    fun toggleAvailableOnly() {
        availableOnly.value = !availableOnly.value
    }

    fun clearFilters() {
        searchQuery.value = ""
        selectedTrade.value = null
        availableOnly.value = false
    }

    fun toggleFavorite(worker: WorkerEntity) {
        viewModelScope.launch {
            try {
                repository.setFavorite(worker.id, !worker.isFavorite)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _events.tryEmit(UiEvent.SaveFailed)
            }
        }
    }

    fun setAvailability(workerId: Long, isAvailable: Boolean) {
        viewModelScope.launch {
            try {
                repository.setAvailable(workerId, isAvailable)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _events.tryEmit(UiEvent.SaveFailed)
            }
        }
    }

    fun setRating(workerId: Long, rating: Int) {
        viewModelScope.launch {
            try {
                repository.setRating(workerId, rating)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _events.tryEmit(UiEvent.SaveFailed)
            }
        }
    }

    fun recordJobCompleted(workerId: Long) {
        viewModelScope.launch {
            try {
                repository.recordJobCompleted(workerId)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _events.tryEmit(UiEvent.SaveFailed)
            }
        }
    }

    fun saveWorker(
        existingId: Long = 0L,
        name: String,
        trade: TradeCategory,
        phone: String,
        cityOrArea: String,
        rateNote: String,
        experienceYears: Int,
        rating: Int,
        isAvailable: Boolean,
        isFavorite: Boolean,
        notes: String,
        jobsCompleted: Int = 0,
        createdAt: Long = System.currentTimeMillis(),
        onSaved: (Long) -> Unit = {}
    ) {
        if (_isSaving.value) return
        val trimmedName = name.trim()
        val normalizedPhone = normalizeDigits(phone.trim())
        if (trimmedName.isEmpty() || normalizedPhone.isEmpty()) {
            _events.tryEmit(UiEvent.SaveFailed)
            return
        }

        viewModelScope.launch {
            _isSaving.value = true
            try {
                val savedId = repository.saveWorker(
                    WorkerEntity(
                        id = existingId,
                        name = trimmedName,
                        tradeId = trade.id,
                        phone = normalizedPhone,
                        cityOrArea = cityOrArea.trim(),
                        rateNote = rateNote.trim(),
                        experienceYears = experienceYears.coerceAtLeast(0),
                        rating = rating.coerceIn(1, 5),
                        isAvailable = isAvailable,
                        isFavorite = isFavorite,
                        notes = notes.trim(),
                        jobsCompleted = jobsCompleted.coerceAtLeast(0),
                        createdAt = createdAt
                    )
                )
                // Ensure newly saved worker isn't hidden by a stale filter
                if (existingId == 0L) {
                    if (selectedTrade.value != null && selectedTrade.value != trade) {
                        selectedTrade.value = null
                    }
                    if (availableOnly.value && !isAvailable) {
                        availableOnly.value = false
                    }
                    if (searchQuery.value.isNotBlank()) {
                        searchQuery.value = ""
                    }
                }
                _events.tryEmit(UiEvent.WorkerSaved(trimmedName))
                onSaved(savedId)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _events.tryEmit(UiEvent.SaveFailed)
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun deleteWorker(workerId: Long, workerName: String = "", onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            try {
                repository.deleteWorker(workerId)
                _events.tryEmit(UiEvent.WorkerDeleted(workerName))
                onDeleted()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _events.tryEmit(UiEvent.SaveFailed)
            }
        }
    }

    suspend fun exportWorkersAsJson(): String {
        val workers = repository.allWorkers.first()
        val array = JSONArray()
        workers.forEach { worker ->
            val obj = JSONObject().apply {
                put("name", worker.name)
                put("tradeId", worker.tradeId)
                put("phone", worker.phone)
                put("cityOrArea", worker.cityOrArea)
                put("rateNote", worker.rateNote)
                put("experienceYears", worker.experienceYears)
                put("rating", worker.rating)
                put("isAvailable", worker.isAvailable)
                put("isFavorite", worker.isFavorite)
                put("notes", worker.notes)
                put("jobsCompleted", worker.jobsCompleted)
            }
            array.put(obj)
        }
        return array.toString(2)
    }

    fun importWorkersFromJson(jsonText: String) {
        viewModelScope.launch {
            try {
                val array = JSONArray(jsonText)
                var imported = 0
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val name = obj.optString("name").trim()
                    val phone = normalizeDigits(obj.optString("phone").trim())
                    if (name.isEmpty() || phone.isEmpty()) continue

                    repository.saveWorker(
                        WorkerEntity(
                            name = name,
                            tradeId = TradeCategory.fromId(obj.optString("tradeId")).id,
                            phone = phone,
                            cityOrArea = obj.optString("cityOrArea"),
                            rateNote = obj.optString("rateNote"),
                            experienceYears = obj.optInt("experienceYears", 1).coerceAtLeast(0),
                            rating = obj.optInt("rating", 5).coerceIn(1, 5),
                            isAvailable = obj.optBoolean("isAvailable", true),
                            isFavorite = obj.optBoolean("isFavorite", false),
                            notes = obj.optString("notes"),
                            jobsCompleted = obj.optInt("jobsCompleted", 0).coerceAtLeast(0)
                        )
                    )
                    imported++
                }
                _events.tryEmit(UiEvent.BackupImported(imported))
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _events.tryEmit(UiEvent.BackupFailed)
            }
        }
    }

    fun notifyBackupExported() {
        _events.tryEmit(UiEvent.BackupExported)
    }

    fun notifyBackupFailed() {
        _events.tryEmit(UiEvent.BackupFailed)
    }

    private fun normalizeDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when (ch) {
                in '٠'..'٩' -> sb.append(('0'.code + (ch.code - '٠'.code)).toChar())
                in '۰'..'۹' -> sb.append(('0'.code + (ch.code - '۰'.code)).toChar())
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    companion object {
        fun provideFactory(repository: WorkerRepository): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return WorkersViewModel(repository) as T
                }
            }
        }
    }
}
