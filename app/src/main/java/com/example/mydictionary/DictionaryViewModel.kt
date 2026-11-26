package com.example.mydictionary

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mydictionary.data.WordEntry
import com.example.mydictionary.data.WordRepository
import com.example.mydictionary.widget.refreshWordWidgets
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface Screen {
    data object Home : Screen
    data class Detail(val id: Long) : Screen
    data class Edit(val id: Long?, val prefill: String = "") : Screen
}

class DictionaryViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext get() = getApplication<Application>()

    private val _words = MutableStateFlow<List<WordEntry>>(emptyList())
    val words: StateFlow<List<WordEntry>> = _words.asStateFlow()

    private val _loaded = MutableStateFlow(false)
    val loaded: StateFlow<Boolean> = _loaded.asStateFlow()

    private val _isDark = MutableStateFlow(WordRepository.isDarkMode(application))
    val isDark: StateFlow<Boolean> = _isDark.asStateFlow()

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _screen = MutableStateFlow<Screen>(Screen.Home)
    val screen: StateFlow<Screen> = _screen.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            _words.value = WordRepository.getAll(appContext)
            _loaded.value = true
        }
    }

    // ---------------- theme ----------------

    /** Switch between light and dark; the widget follows the same choice. */
    fun toggleTheme() {
        val newValue = !_isDark.value
        _isDark.value = newValue
        viewModelScope.launch(Dispatchers.IO) {
            WordRepository.setDarkMode(appContext, newValue)
            refreshWordWidgets(appContext)
        }
    }

    // ---------------- navigation ----------------

    fun setQuery(value: String) { _query.value = value }
    fun openAdd(prefill: String = "") { _screen.value = Screen.Edit(null, prefill) }
    fun openEdit(id: Long) { _screen.value = Screen.Edit(id) }
    fun openDetail(id: Long) { _screen.value = Screen.Detail(id) }
    fun goHome() { _screen.value = Screen.Home }

    fun back() {
        _screen.value = when (val s = _screen.value) {
            is Screen.Edit -> if (s.id != null) Screen.Detail(s.id) else Screen.Home
            else -> Screen.Home
        }
    }

    // ---------------- data ----------------

    /** Returns an error message to show, or null when saved. */
    fun saveWord(
        id: Long?,
        word: String,
        partOfSpeech: String,
        pronunciation: String,
        meaning: String,
        example: String
    ): String? {
        val w = word.trim()
        val m = meaning.trim()
        if (w.isEmpty()) return "Please enter a word"
        if (m.isEmpty()) return "Please enter the meaning"
        if (_words.value.any { it.word.equals(w, ignoreCase = true) && it.id != id }) {
            return "\"$w\" is already in your dictionary"
        }

        val entry = WordEntry(
            id = id ?: System.currentTimeMillis(),
            word = w,
            partOfSpeech = partOfSpeech.trim(),
            pronunciation = pronunciation.trim(),
            meaning = m,
            example = example.trim()
        )
        mutate {
            if (id == null) WordRepository.add(appContext, entry)
            else WordRepository.update(appContext, entry)
        }
        if (id == null) {
            _query.value = ""
            _screen.value = Screen.Home
        } else {
            _screen.value = Screen.Detail(id)
        }
        return null
    }

    fun deleteWord(id: Long) {
        mutate { WordRepository.delete(appContext, id) }
        _screen.value = Screen.Home
    }

    private fun mutate(block: () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            block()
            _words.value = WordRepository.getAll(appContext)
            refreshWordWidgets(appContext)
        }
    }
}
