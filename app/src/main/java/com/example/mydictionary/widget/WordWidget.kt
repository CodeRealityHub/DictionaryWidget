package com.example.mydictionary.widget

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.ImageProvider
import androidx.glance.action.Action
import androidx.glance.action.ActionParameters
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontStyle
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.mydictionary.MainActivity
import com.example.mydictionary.R
import com.example.mydictionary.data.WidgetWord
import com.example.mydictionary.data.WordRepository

/** Colours + background for one theme. The widget follows the app's light/dark switch. */
private class WidgetPalette(
    val background: Int,
    val title: Color,
    val word: Color,
    val meaning: Color,
    val pos: Color,
    val pill: Color,
    val pillText: Color
)

private val DarkPalette = WidgetPalette(
    background = R.drawable.widget_bg_gradient,
    title = Color(0xFF8FB4FF),
    word = Color(0xFFFFFFFF),
    meaning = Color(0xFFC7CDE0),
    pos = Color(0xFFFFC857),
    pill = Color(0xFF4C6FFF),
    pillText = Color(0xFFFFFFFF)
)

private val LightPalette = WidgetPalette(
    background = R.drawable.widget_bg_light,
    title = Color(0xFF1F3A5F),
    word = Color(0xFF1C1B1A),
    meaning = Color(0xFF5B5547),
    pos = Color(0xFF8C2F39),
    pill = Color(0xFF1F3A5F),
    pillText = Color(0xFFFFFFFF)
)

/** Fixed colour (same in light and dark) as a Glance ColorProvider. */
private fun cp(color: Color): ColorProvider =
    androidx.glance.color.ColorProvider(day = color, night = color)

/**
 * Changing this value in the widget's state forces Glance to redraw it.
 * Without it, an already-running widget session can keep showing the old word.
 */
private val RefreshKey = longPreferencesKey("refresh_tick")

class WordWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Single

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            // Reading the state makes this block run again every time it changes
            val tick = currentState<Preferences>()[RefreshKey] ?: 0L
            val data = readWidgetData(context, tick)
            WidgetContent(
                context = context,
                current = data.first,
                palette = if (data.second) DarkPalette else LightPalette
            )
        }
    }
}

/** Current word + whether the dark theme is selected. */
@Suppress("UNUSED_PARAMETER")
private fun readWidgetData(context: Context, tick: Long): Pair<WidgetWord?, Boolean> =
    WordRepository.getWidgetWord(context) to WordRepository.isDarkMode(context)

/** Theme button on the widget: route the change through the activity so app and widget stay in sync. */
class ToggleThemeAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        context.startActivity(
            Intent(context, MainActivity::class.java).apply {
                action = MainActivity.ACTION_TOGGLE_THEME
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            }
        )
    }
}

/** "Next" button on the widget: show the next saved word. */
class NextWordAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        WordRepository.advanceWidgetIndex(context)
        updateAppWidgetState(context, glanceId) { prefs ->
            prefs[RefreshKey] = System.currentTimeMillis()
        }
        WordWidget().update(context, glanceId)
    }
}

/** Call this after words or the theme change in the app. */
suspend fun refreshWordWidgets(context: Context) {
    val manager = GlanceAppWidgetManager(context)
    manager.getGlanceIds(WordWidget::class.java).forEach { id ->
        updateAppWidgetState(context, id) { prefs ->
            prefs[RefreshKey] = System.currentTimeMillis()
        }
    }
    WordWidget().updateAll(context)
}

private fun openAddAction(context: Context): Action = actionStartActivity(
    Intent(context, MainActivity::class.java).apply {
        action = MainActivity.ACTION_ADD
    }
)

private fun openWordAction(context: Context, id: Long): Action = actionStartActivity(
    Intent(context, MainActivity::class.java).apply {
        action = MainActivity.ACTION_OPEN_WORD
        // unique data so each word gets its own PendingIntent (extras alone are ignored)
        data = Uri.parse("mydictionary://word/$id")
        putExtra(MainActivity.EXTRA_WORD_ID, id)
    }
)

private fun openAppAction(context: Context): Action = actionStartActivity(
    Intent(context, MainActivity::class.java).apply {
        action = Intent.ACTION_MAIN
    }
)

@Composable
private fun WidgetContent(context: Context, current: WidgetWord?, palette: WidgetPalette) {
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ImageProvider(palette.background))
            .cornerRadius(24.dp)
            .padding(14.dp)
    ) {
        // ---- top row: title + buttons ----
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "DICTIONARY",
                modifier = GlanceModifier.defaultWeight(),
                style = TextStyle(
                    color = cp(palette.title),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            if (current != null) {
                Pill("Next", actionRunCallback<NextWordAction>(), palette)
                Spacer(GlanceModifier.width(6.dp))
            }
            Pill(
                if (palette === DarkPalette) "☀ Light" else "☾ Dark",
                actionRunCallback<ToggleThemeAction>(),
                palette
            )
            Spacer(GlanceModifier.width(6.dp))
            Pill("+ Add", openAddAction(context), palette)
        }

        Spacer(GlanceModifier.height(8.dp))

        if (current == null) {
            Column(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .defaultWeight()
                    .clickable(openAppAction(context))
            ) {
                Text(
                    text = "No words yet",
                    style = TextStyle(
                        color = cp(palette.word),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = "Tap + Add to save your first word.",
                    style = TextStyle(color = cp(palette.meaning), fontSize = 13.sp)
                )
            }
        } else {
            val entry = current.entry
            Column(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .defaultWeight()
                    .clickable(openWordAction(context, entry.id))
            ) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = entry.word,
                        maxLines = 1,
                        style = TextStyle(
                            color = cp(palette.word),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    if (entry.partOfSpeech.isNotBlank()) {
                        Spacer(GlanceModifier.width(8.dp))
                        Text(
                            text = entry.partOfSpeech,
                            maxLines = 1,
                            style = TextStyle(
                                color = cp(palette.pos),
                                fontSize = 13.sp,
                                fontStyle = FontStyle.Italic
                            )
                        )
                    }
                }
                Spacer(GlanceModifier.height(4.dp))
                Text(
                    text = entry.meaning,
                    maxLines = 3,
                    style = TextStyle(color = cp(palette.meaning), fontSize = 14.sp)
                )
            }
            Text(
                text = "${current.position} of ${current.total}",
                style = TextStyle(color = cp(palette.meaning), fontSize = 11.sp)
            )
        }
    }
}

@Composable
private fun Pill(label: String, action: Action, palette: WidgetPalette) {
    Box(
        modifier = GlanceModifier
            .background(cp(palette.pill))
            .cornerRadius(14.dp)
            .padding(horizontal = 12.dp, vertical = 5.dp)
            .clickable(action),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = TextStyle(
                color = cp(palette.pillText),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        )
    }
}
