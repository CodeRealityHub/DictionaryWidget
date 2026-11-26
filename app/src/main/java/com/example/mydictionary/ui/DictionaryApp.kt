package com.example.mydictionary.ui

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mydictionary.DictionaryViewModel
import com.example.mydictionary.Screen

@Composable
fun DictionaryApp(
    vm: DictionaryViewModel,
    isDark: Boolean,
    onToggleTheme: () -> Unit
) {
    val screen by vm.screen.collectAsStateWithLifecycle()
    val words by vm.words.collectAsStateWithLifecycle()
    val loaded by vm.loaded.collectAsStateWithLifecycle()
    val query by vm.query.collectAsStateWithLifecycle()

    BackHandler(enabled = screen !is Screen.Home) { vm.back() }

    when (val s = screen) {
        is Screen.Home -> HomeScreen(
            words = words,
            loaded = loaded,
            query = query,
            onQueryChange = vm::setQuery,
            onOpen = vm::openDetail,
            onAdd = vm::openAdd,
            isDark = isDark,
            onToggleTheme = onToggleTheme
        )

        is Screen.Detail -> {
            val entry = words.firstOrNull { it.id == s.id }
            // The word was deleted (or does not exist): go back to the list
            if (entry == null && loaded) {
                LaunchedEffect(s) { vm.goHome() }
            }
            DetailScreen(
                entry = entry,
                onBack = vm::back,
                onEdit = { vm.openEdit(s.id) },
                onDelete = { vm.deleteWord(s.id) }
            )
        }

        is Screen.Edit -> {
            val existing = s.id?.let { id -> words.firstOrNull { it.id == id } }
            if (s.id == null || existing != null) {
                key(s) {
                    EditScreen(
                        existing = existing,
                        prefillWord = s.prefill,
                        onBack = vm::back,
                        onSave = { w, p, pr, m, e -> vm.saveWord(s.id, w, p, pr, m, e) }
                    )
                }
            }
        }
    }
}
