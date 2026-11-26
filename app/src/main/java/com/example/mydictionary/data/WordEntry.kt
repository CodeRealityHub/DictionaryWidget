package com.example.mydictionary.data

data class WordEntry(
    val id: Long,
    val word: String,
    val partOfSpeech: String = "",
    val pronunciation: String = "",
    val meaning: String,
    val example: String = ""
)

val PARTS_OF_SPEECH = listOf(
    "noun", "verb", "adjective", "adverb",
    "pronoun", "preposition", "conjunction", "interjection", "phrase"
)

/** Used by the widget: the word to show plus its position in the list. */
data class WidgetWord(val entry: WordEntry, val position: Int, val total: Int)
