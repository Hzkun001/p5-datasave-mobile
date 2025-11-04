package id.antasari.p5datasave_230104040118.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.antasari.p5datasave_230104040118.data.prefs.PreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MainUiState(
    val darkTheme: Boolean = false
)

class MainViewModel(private val repo: PreferencesRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(MainUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadInitialTheme()
    }

    private fun loadInitialTheme() {
        val currentPrefs = repo.load()
        _uiState.update { it.copy(darkTheme = currentPrefs.dark) }
    }

    fun onDarkThemeChanged(isDark: Boolean) {
        viewModelScope.launch {
            _uiState.update { it.copy(darkTheme = isDark) }
            val currentPrefs = repo.load()
            repo.save(currentPrefs.copy(dark = isDark))
        }
    }
}
