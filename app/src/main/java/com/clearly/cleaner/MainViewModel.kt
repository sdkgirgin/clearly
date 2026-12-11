package com.clearly.cleaner

import android.app.Application
import android.os.Environment
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class Screen { HOME, SCANNING, RESULTS, CLEANING, DONE, APPS }

data class UiState(
    val screen: Screen = Screen.HOME,
    val storage: StorageInfo = StorageInfo(0L, 0L),
    val ram: RamInfo = RamInfo(0L, 0L),
    val hasFilesAccess: Boolean = false,
    val hasUsageAccess: Boolean = false,
    val progress: Scanner.Progress? = null,
    val items: List<JunkItem> = emptyList(),
    val selected: Set<String> = emptySet(),
    val openCategory: Category? = null,
    val cleaningDone: Int = 0,
    val cleaningTotal: Int = 0,
    val outcome: Cleaner.Outcome? = null,
    val apps: List<AppCacheInfo>? = null,
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    private var scanJob: Job? = null
    private var appsJob: Job? = null

    fun refresh() {
        val ctx = getApplication<Application>()
        _state.update {
            it.copy(
                storage = SystemInfo.storage(),
                ram = SystemInfo.ram(ctx),
                hasFilesAccess = Environment.isExternalStorageManager(),
                hasUsageAccess = AppCacheReader.hasUsageAccess(ctx),
            )
        }
        val s = _state.value
        if (s.screen == Screen.APPS && s.hasUsageAccess) loadApps()
    }

    fun startScan() {
        if (!_state.value.hasFilesAccess) return
        scanJob?.cancel()
        _state.update { it.copy(screen = Screen.SCANNING, progress = null, openCategory = null) }
        scanJob = viewModelScope.launch {
            val found = Scanner(Environment.getExternalStorageDirectory()).scan { p ->
                _state.update { s -> s.copy(progress = p) }
            }
            val sorted = found.sortedByDescending { it.sizeBytes }
            val selected = sorted.filter { it.category.selectedByDefault }.map { it.path }.toSet()
            _state.update {
                it.copy(screen = Screen.RESULTS, items = sorted, selected = selected, progress = null)
            }
        }
    }

    fun cancelScan() {
        scanJob?.cancel()
        goHome()
    }

    fun toggle(path: String) = _state.update { s ->
        s.copy(selected = if (path in s.selected) s.selected - path else s.selected + path)
    }

    fun setCategory(category: Category, select: Boolean) = _state.update { s ->
        val paths = s.items.filter { it.category == category }.map { it.path }
        s.copy(selected = if (select) s.selected + paths else s.selected - paths.toSet())
    }

    fun openCategory(category: Category) = _state.update { it.copy(openCategory = category) }

    fun clean() {
        val s = _state.value
        val chosen = s.items.filter { it.path in s.selected }
        if (chosen.isEmpty()) return
        _state.update { it.copy(screen = Screen.CLEANING, cleaningDone = 0, cleaningTotal = chosen.size, openCategory = null) }
        viewModelScope.launch {
            val outcome = Cleaner.delete(getApplication(), chosen) { done, total ->
                _state.update { it.copy(cleaningDone = done, cleaningTotal = total) }
            }
            _state.update {
                it.copy(
                    screen = Screen.DONE,
                    outcome = outcome,
                    storage = SystemInfo.storage(),
                    items = emptyList(),
                    selected = emptySet(),
                )
            }
        }
    }

    fun openApps() {
        _state.update { it.copy(screen = Screen.APPS, apps = null) }
        if (_state.value.hasUsageAccess) loadApps()
    }

    fun loadApps() {
        if (appsJob?.isActive == true) return
        appsJob = viewModelScope.launch {
            val list = AppCacheReader.load(getApplication())
            _state.update { it.copy(apps = list) }
        }
    }

    fun goHome() {
        _state.update {
            it.copy(
                screen = Screen.HOME,
                openCategory = null,
                progress = null,
                storage = SystemInfo.storage(),
            )
        }
    }

    fun onBack() {
        val s = _state.value
        when (s.screen) {
            Screen.SCANNING -> cancelScan()
            Screen.RESULTS ->
                if (s.openCategory != null) _state.update { it.copy(openCategory = null) } else goHome()
            Screen.DONE, Screen.APPS -> goHome()
            else -> Unit
        }
    }
}
