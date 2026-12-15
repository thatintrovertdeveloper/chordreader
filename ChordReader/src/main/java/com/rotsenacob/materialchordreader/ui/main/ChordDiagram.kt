package com.rotsenacob.materialchordreader.ui.main

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rotsenacob.materialchordreader.R
import com.rotsenacob.materialchordreader.chords.Chord
import com.rotsenacob.materialchordreader.chords.ChordRoot
import com.rotsenacob.materialchordreader.chords.NoteNaming
import com.rotsenacob.materialchordreader.helper.ChordDictionary

private const val STRING_COUNT = 6
private const val FRET_COUNT = 5

/** Standard tuning, low E (6th) to high E (1st). */
private val OPEN_STRING_ROOTS = listOf(
    ChordRoot.E, ChordRoot.A, ChordRoot.D, ChordRoot.G, ChordRoot.B, ChordRoot.E,
)

/** Names the note played on each string, muted strings included. Returns null for empty input. */
internal fun fingeringNoteNames(
    frets: List<Int?>,
    noteNaming: NoteNaming,
    mutedLabel: String,
    openLabel: String,
): String? {
    if (frets.isEmpty()) return null
    return frets.mapIndexed { string, fret ->
        when {
            fret == null -> mutedLabel
            fret == 0 -> "$openLabel ${noteNaming.getNames(OPEN_STRING_ROOTS[string]).first()}"
            fret > 0 -> {
                val rootIndex = (OPEN_STRING_ROOTS[string].ordinal + fret) % 12
                noteNaming.getNames(ChordRoot.entries[rootIndex]).first()
            }
            else -> mutedLabel
        }
    }.joinToString(", ")
}

@Composable
fun ChordDiagramList(
    chord: Chord,
    modifier: Modifier = Modifier,
    noteNaming: NoteNaming = NoteNaming.English,
) {
    val guitarChords = ChordDictionary.getGuitarChordsForChord(chord)
    if (guitarChords.isEmpty()) {
        Text(
            text = stringResource(R.string.no_guitar_chord_available),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = modifier,
        )
        return
    }

    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        guitarChords.chunked(2).forEachIndexed { rowIndex, row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                row.forEachIndexed { columnIndex, fingering ->
                    val variationNumber = rowIndex * 2 + columnIndex + 1
                    ChordDiagram(
                        fingering = fingering,
                        label = "${stringResource(R.string.variation)} $variationNumber",
                        description = chordDiagramDescription(
                            chordName = chord.toPrintableString(noteNaming),
                            variationNumber = variationNumber,
                            fingering = fingering,
                            noteNaming = noteNaming,
                        ),
                        modifier = Modifier.weight(1f),
                    )
                }
                if (row.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun chordDiagramDescription(
    chordName: String,
    variationNumber: Int,
    fingering: String,
    noteNaming: NoteNaming,
): String {
    val frets = parseFingering(fingering)
    val mutedLabel = stringResource(R.string.chord_string_muted)
    val notes = if (frets != null) {
        fingeringNoteNames(
            frets,
            noteNaming,
            mutedLabel = mutedLabel,
            openLabel = stringResource(R.string.chord_string_open),
        )?.let { stringResource(R.string.chord_string_notes, it) }
            ?: stringResource(R.string.chord_string_notes, mutedLabel)
    } else {
        stringResource(R.string.chord_string_notes, mutedLabel)
    }
    return stringResource(R.string.chord_diagram_description, chordName, variationNumber, notes)
}

@Composable
private fun ChordDiagram(
    fingering: String,
    label: String,
    description: String,
    modifier: Modifier = Modifier,
) {
    val frets = remember(fingering) { parseFingering(fingering) }
    val lineColor = MaterialTheme.colorScheme.onSurface
    val mutedColor = MaterialTheme.colorScheme.onSurfaceVariant
    val density = LocalDensity.current
    val fretLabelPaint = remember(density, mutedColor) {
        Paint().apply {
            isAntiAlias = true
            textSize = with(density) { 10.sp.toPx() }
            color = mutedColor.toArgb()
            typeface = Typeface.DEFAULT_BOLD
        }
    }

    Column(
        modifier = modifier.clearAndSetSemantics {
            contentDescription = description
        },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (frets == null) {
            Text(
                text = fingering,
                style = MaterialTheme.typography.bodySmall,
                color = mutedColor,
            )
        } else {
            Canvas(Modifier.width(96.dp).height(120.dp)) {
                drawChord(frets, lineColor, mutedColor, fretLabelPaint)
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = mutedColor,
        )
    }
}

private fun DrawScope.drawChord(
    frets: List<Int?>,
    lineColor: Color,
    mutedColor: Color,
    fretLabelPaint: Paint,
) {
    val left = 24.dp.toPx()
    val top = 18.dp.toPx()
    val right = 4.dp.toPx()
    val bottom = 4.dp.toPx()
    val stringGap = (size.width - left - right) / (STRING_COUNT - 1)
    val fretGap = (size.height - top - bottom) / FRET_COUNT
    val lineWidth = 1.dp.toPx()

    val fretted = frets.filterNotNull().filter { it > 0 }
    val maxFret = fretted.maxOrNull() ?: 0
    val baseFret = if (maxFret <= FRET_COUNT) 1 else fretted.minOrNull() ?: 1

    for (fret in 0..FRET_COUNT) {
        val y = top + fret * fretGap
        drawLine(
            color = lineColor,
            start = Offset(left, y),
            end = Offset(left + (STRING_COUNT - 1) * stringGap, y),
            strokeWidth = if (fret == 0 && baseFret == 1) 3.dp.toPx() else lineWidth,
        )
    }
    for (string in 0 until STRING_COUNT) {
        val x = left + string * stringGap
        drawLine(
            color = lineColor,
            start = Offset(x, top),
            end = Offset(x, top + FRET_COUNT * fretGap),
            strokeWidth = lineWidth,
        )
    }

    if (baseFret > 1) {
        drawContext.canvas.nativeCanvas.drawText(
            "${baseFret}fr",
            0f,
            top + fretGap / 2 + 3.dp.toPx(),
            fretLabelPaint,
        )
    }

    val markerY = top - 9.dp.toPx()
    for (string in 0 until STRING_COUNT) {
        val x = left + string * stringGap
        when (frets[string]) {
            null -> {
                val arm = 3.dp.toPx()
                drawLine(mutedColor, Offset(x - arm, markerY - arm), Offset(x + arm, markerY + arm), lineWidth)
                drawLine(mutedColor, Offset(x - arm, markerY + arm), Offset(x + arm, markerY - arm), lineWidth)
            }

            0 -> drawCircle(
                color = mutedColor,
                radius = 3.dp.toPx(),
                center = Offset(x, markerY),
                style = Stroke(width = lineWidth),
            )

            else -> Unit
        }
    }

    for (fret in 2..maxFret) {
        val strings = frets.indices.filter { frets[it] == fret }
        if (strings.size < 2) continue
        val first = strings.first()
        val last = strings.last()
        val clear = (first..last).all { frets[it] == null || (frets[it] ?: 0) >= fret }
        val relative = fret - baseFret
        if (!clear || relative !in 0 until FRET_COUNT) continue
        val y = top + (relative + 0.5f) * fretGap
        val cap = 4.dp.toPx()
        drawRoundRect(
            color = lineColor,
            topLeft = Offset(left + first * stringGap - cap, y - cap),
            size = Size((last - first) * stringGap + cap * 2, cap * 2),
            cornerRadius = CornerRadius(cap),
        )
    }

    for (string in 0 until STRING_COUNT) {
        val fret = frets[string] ?: continue
        if (fret <= 0) continue
        val relative = fret - baseFret
        if (relative !in 0 until FRET_COUNT) continue
        drawCircle(
            color = lineColor,
            radius = minOf(stringGap, fretGap) * 0.3f,
            center = Offset(left + string * stringGap, top + (relative + 0.5f) * fretGap),
        )
    }
}

/**
 * Parses a chord dictionary fingering such as "x32010" or "x101212130" into six
 * string positions: null for a muted string, 0 for open, otherwise the fret.
 *
 * Fret numbers can be two digits, so the parse backtracks until it finds exactly
 * six strings. Single digits are preferred when both readings fit.
 */
internal fun parseFingering(fingering: String): List<Int?>? {
    val result = ArrayList<Int?>(STRING_COUNT)

    fun parse(index: Int, remaining: Int): Boolean {
        if (remaining == 0) return index == fingering.length
        if (index >= fingering.length) return false
        val char = fingering[index]
        if (char == 'x' || char == 'X') {
            result.add(null)
            if (parse(index + 1, remaining - 1)) return true
            result.removeAt(result.lastIndex)
            return false
        }
        if (!char.isDigit()) return false

        result.add(char - '0')
        if (parse(index + 1, remaining - 1)) return true
        result.removeAt(result.lastIndex)

        if (char == '1' && index + 1 < fingering.length && fingering[index + 1].isDigit()) {
            result.add(10 + (fingering[index + 1] - '0'))
            if (parse(index + 2, remaining - 1)) return true
            result.removeAt(result.lastIndex)
        }
        return false
    }

    return if (parse(0, STRING_COUNT)) result else null
}
