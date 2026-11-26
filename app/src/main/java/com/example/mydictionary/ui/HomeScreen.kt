package com.example.mydictionary.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mydictionary.data.WordEntry

/** Word matches first, then words containing the text, then meanings containing it. */
fun searchWords(words: List<WordEntry>, query: String): List<WordEntry> {
    val t = query.trim().lowercase()
    val sorted = words.sortedBy { it.word.lowercase() }
    if (t.isEmpty()) return sorted
    fun score(e: WordEntry): Int {
        val w = e.word.lowercase()
        return when {
            w == t -> 0
            w.startsWith(t) -> 1
            w.contains(t) -> 2
            e.meaning.lowercase().contains(t) -> 3
            else -> 99
        }
    }
    return sorted
        .map { it to score(it) }
        .filter { it.second < 99 }
        .sortedBy { it.second }
        .map { it.first }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    words: List<WordEntry>,
    loaded: Boolean,
    query: String,
    onQueryChange: (String) -> Unit,
    onOpen: (Long) -> Unit,
    onAdd: (String) -> Unit,
    isDark: Boolean,
    onToggleTheme: () -> Unit
) {
    val searching = query.isNotBlank()
    val results = remember(words, query) { searchWords(words, query) }
    val grouped = remember(results, searching) {
        if (searching) emptyMap()
        else results.groupBy { e ->
            val c = e.word.first().uppercaseChar()
            if (c.isLetter()) c else '#'
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { onAdd("") },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Add word", fontWeight = FontWeight.SemiBold) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // ---- Header (title + light/dark switch) ----
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "Dictionary",
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 34.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        if (words.size == 1) "1 word" else "${words.size} words",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Box(
                    Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable(onClick = onToggleTheme),
                    contentAlignment = Alignment.Center
                ) {
                    // dark now -> show sun (tap for light); light now -> show moon (tap for dark)
                    Text(if (isDark) "\u2600\uFE0F" else "\uD83C\uDF19", fontSize = 22.sp)
                }
            }

            // ---- Search ----
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                placeholder = { Text("Search a word or meaning") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(28.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                )
            )

            // ---- Content ----
            when {
                !loaded -> Unit
                words.isEmpty() -> EmptyState(
                    title = "No words yet",
                    subtitle = "Tap \"Add word\" to save your first word and its meaning."
                )
                searching && results.isEmpty() -> EmptyState(
                    title = "No match for \"${query.trim()}\"",
                    subtitle = "It is not in your dictionary yet.",
                    actionLabel = "Add \"${query.trim()}\"",
                    onAction = { onAdd(query.trim()) }
                )
                else -> LazyColumn(contentPadding = PaddingValues(bottom = 96.dp)) {
                    if (searching) {
                        item(key = "count") {
                            Text(
                                if (results.size == 1) "1 result" else "${results.size} results",
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        items(results, key = { it.id }) { WordRow(it) { onOpen(it.id) } }
                    } else {
                        grouped.forEach { (letter, list) ->
                            stickyHeader(key = "header_$letter") { LetterHeader(letter) }
                            items(list, key = { it.id }) { WordRow(it) { onOpen(it.id) } }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LetterHeader(letter: Char) {
    Box(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 20.dp, vertical = 6.dp)
    ) {
        Text(
            letter.toString(),
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun WordRow(entry: WordEntry, onClick: () -> Unit) {
    Column {
        Column(
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    entry.word,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
                if (entry.partOfSpeech.isNotBlank()) {
                    Spacer(Modifier.width(8.dp))
                    Text(
                        entry.partOfSpeech,
                        fontStyle = FontStyle.Italic,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                entry.meaning,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                fontSize = 15.sp,
                lineHeight = 21.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 20.dp),
            color = MaterialTheme.colorScheme.outlineVariant
        )
    }
}

@Composable
private fun EmptyState(
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: () -> Unit = {}
) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            title,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            subtitle,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (actionLabel != null) {
            Spacer(Modifier.height(8.dp))
            Button(onClick = onAction) { Text(actionLabel) }
        }
    }
}
