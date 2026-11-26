package com.example.mydictionary

import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mydictionary.ui.DictionaryApp
import com.example.mydictionary.ui.theme.MyDictionaryTheme

class MainActivity : ComponentActivity() {

    companion object {
        const val ACTION_ADD = "com.example.mydictionary.ACTION_ADD"
        const val ACTION_OPEN_WORD = "com.example.mydictionary.ACTION_OPEN_WORD"
        const val ACTION_TOGGLE_THEME = "com.example.mydictionary.ACTION_TOGGLE_THEME"
        const val EXTRA_WORD_ID = "word_id"
    }

    private val viewModel: DictionaryViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) handleIntent(intent)

        setContent {
            val dark by viewModel.isDark.collectAsStateWithLifecycle()

            // Keep status/navigation bar icons readable in the chosen theme
            DisposableEffect(dark) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(
                        AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT
                    ) { dark },
                    navigationBarStyle = SystemBarStyle.auto(
                        AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT
                    ) { dark }
                )
                onDispose { }
            }

            MyDictionaryTheme(darkTheme = dark) {
                DictionaryApp(
                    vm = viewModel,
                    isDark = dark,
                    onToggleTheme = viewModel::toggleTheme
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    /** Widget taps arrive here: "+ Add" opens the add screen, tapping a word opens it. */
    private fun handleIntent(intent: Intent?) {
        when (intent?.action) {
            ACTION_ADD -> viewModel.openAdd()
            ACTION_TOGGLE_THEME -> viewModel.toggleTheme()
            ACTION_OPEN_WORD -> {
                val id = intent.getLongExtra(EXTRA_WORD_ID, -1L)
                if (id >= 0) viewModel.openDetail(id)
            }
        }
    }
}
