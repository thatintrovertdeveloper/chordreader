package com.rotsenacob.materialchordreader.ui.settings

import android.preference.PreferenceManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rotsenacob.materialchordreader.R
import com.rotsenacob.materialchordreader.chords.NoteNaming
import com.rotsenacob.materialchordreader.data.ColorScheme
import com.rotsenacob.materialchordreader.helper.PreferenceHelper
import com.rotsenacob.materialchordreader.ui.common.TooltipIconButton
import com.rotsenacob.materialchordreader.ui.theme.ChordReaderTheme

private sealed interface SettingsDialog {
    data object TextSize : SettingsDialog
    data object ColorScheme : SettingsDialog
    data object NoteNaming : SettingsDialog
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onRecreate: () -> Unit,
    onNoteNamingChanged: () -> Unit,
) {
    val context = LocalContext.current
    val prefs = remember { PreferenceManager.getDefaultSharedPreferences(context) }

    val textSizeEntries = stringArrayResource(R.array.text_sizes)
    val textSizeValues = stringArrayResource(R.array.text_size_values)
    val schemeEntries = stringArrayResource(R.array.color_schemes)
    val noteNamingNames = stringArrayResource(R.array.note_namings)
    val noteNamingValues = stringArrayResource(R.array.note_namings_values)
    val noteNamingExplanations = stringArrayResource(R.array.note_namings_explanations)
    val textSizeKey = stringResource(R.string.pref_text_size)
    val textSizeMedium = stringResource(R.string.text_size_medium_value)
    val backLabel = stringResource(R.string.back)

    var textSizeValue by remember {
        mutableStateOf(
            prefs.getString(textSizeKey, textSizeMedium) ?: textSizeMedium
        )
    }
    var scheme by remember {
        mutableStateOf(PreferenceHelper.getColorScheme(context) ?: ColorScheme.Android)
    }
    var noteNaming by remember { mutableStateOf(PreferenceHelper.getNoteNaming(context)) }
    var firstRun by remember { mutableStateOf(PreferenceHelper.getFirstRunPreference(context)) }
    var dialog by remember { mutableStateOf<SettingsDialog?>(null) }

    fun setTextSize(value: String) {
        prefs.edit().putString(textSizeKey, value).apply()
        textSizeValue = value
        PreferenceHelper.clearCache()
    }

    fun setScheme(value: String) {
        val selected = ColorScheme.findByPreferenceName(value, context) ?: ColorScheme.Dark
        PreferenceHelper.setColorScheme(context, selected)
        PreferenceHelper.clearCache()
        scheme = selected
        onRecreate()
    }

    fun setNoteNaming(value: String) {
        PreferenceHelper.setNoteNaming(context, value)
        PreferenceHelper.clearCache()
        noteNaming = NoteNaming.valueOf(value)
        onNoteNamingChanged()
    }

    BackHandler(onBack = onBack)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings)) },
                navigationIcon = {
                    TooltipIconButton(
                        label = backLabel,
                        onClick = onBack,
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                },
            )
        },
    ) { padding ->
        Box(
            Modifier.fillMaxSize().padding(padding),
            contentAlignment = Alignment.TopCenter,
        ) {
        LazyColumn(Modifier.widthIn(max = 640.dp).fillMaxHeight()) {
            item {
                SettingsSectionHeader(stringResource(R.string.pref_category_appearance))
            }
            item {
                ListItem(
                    headlineContent = { Text(stringResource(R.string.pref_text_size_title)) },
                    supportingContent = {
                        Text(
                            stringResource(
                                R.string.pref_text_size_summary,
                                textSizeEntries[textSizeValues.indexOf(textSizeValue).coerceAtLeast(0)],
                            )
                        )
                    },
                    trailingContent = { DisclosureIcon() },
                    modifier = Modifier.clickable { dialog = SettingsDialog.TextSize },
                )
            }
            item {
                ListItem(
                    headlineContent = { Text(stringResource(R.string.pref_scheme_title)) },
                    supportingContent = { Text(stringResource(scheme.nameResource)) },
                    trailingContent = { DisclosureIcon() },
                    modifier = Modifier.clickable { dialog = SettingsDialog.ColorScheme },
                )
            }
            item {
                HorizontalDivider(Modifier.padding(vertical = 8.dp))
                SettingsSectionHeader(stringResource(R.string.pref_category_configuration))
            }
            item {
                ListItem(
                    headlineContent = { Text(stringResource(R.string.pref_note_naming_title)) },
                    supportingContent = { Text(stringResource(noteNaming.printableNameResource)) },
                    trailingContent = { DisclosureIcon() },
                    modifier = Modifier.clickable { dialog = SettingsDialog.NoteNaming },
                )
            }
            item {
                ListItem(
                    headlineContent = { Text(stringResource(R.string.pref_first_run_title)) },
                    supportingContent = { Text(stringResource(R.string.pref_first_run_summary)) },
                    trailingContent = {
                        // The row is the only toggle target; the checkbox is display-only.
                        // Role.Checkbox on the row provides the single accessible control.
                        Checkbox(checked = firstRun, onCheckedChange = null)
                    },
                    modifier = Modifier.selectable(
                        selected = firstRun,
                        role = Role.Checkbox,
                        onClick = {
                            firstRun = !firstRun
                            PreferenceHelper.setFirstRunPreference(context, firstRun)
                        },
                    ),
                )
            }
        }
        }
    }

    when (dialog) {
        SettingsDialog.TextSize -> ChoiceDialog(
            title = stringResource(R.string.pref_text_size_title),
            entries = textSizeEntries.toList(),
            selected = textSizeValues.indexOf(textSizeValue),
            onSelect = { setTextSize(textSizeValues[it]) },
            onDismiss = { dialog = null },
        )

        SettingsDialog.ColorScheme -> ChoiceDialog(
            title = stringResource(R.string.pref_scheme_title),
            description = stringResource(R.string.pref_scheme_description),
            entries = schemeEntries.toList(),
            selected = schemeEntries.indexOf(stringResource(scheme.nameResource)),
            onSelect = { setScheme(schemeEntries[it]) },
            onDismiss = { dialog = null },
        )

        SettingsDialog.NoteNaming -> AlertDialog(
            onDismissRequest = { dialog = null },
            title = { Text(stringResource(R.string.pref_note_naming_title)) },
            text = {
                Column {
                    noteNamingValues.forEachIndexed { index, value ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .selectable(
                                    selected = noteNaming.name == value,
                                    role = Role.RadioButton,
                                    onClick = { setNoteNaming(value); dialog = null },
                                )
                                .padding(vertical = 8.dp),
                        ) {
                            RadioButton(selected = noteNaming.name == value, onClick = null)
                            Column(Modifier.padding(start = 12.dp)) {
                                Text(noteNamingNames[index], style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    noteNamingExplanations[index],
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { dialog = null }) {
                    Text(stringResource(android.R.string.cancel))
                }
            },
        )

        null -> Unit
    }
}

@Composable
private fun DisclosureIcon() {
    Icon(
        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun SettingsSectionHeader(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 4.dp),
    )
}

@Composable
private fun ChoiceDialog(
    title: String,
    description: String? = null,
    entries: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                if (description != null) {
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 8.dp),
                    )
                }
                entries.forEachIndexed { index, entry ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = index == selected,
                                role = Role.RadioButton,
                                onClick = { onSelect(index); onDismiss() },
                            )
                            .padding(vertical = 8.dp),
                    ) {
                        RadioButton(selected = index == selected, onClick = null)
                        Text(
                            text = entry,
                            modifier = Modifier.padding(start = 12.dp),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(android.R.string.cancel))
            }
        },
    )
}

@Preview(showBackground = true)
@Composable
private fun SettingsScreenPreview() {
    ChordReaderTheme {
        SettingsScreen(onBack = {}, onRecreate = {}, onNoteNamingChanged = {})
    }
}
