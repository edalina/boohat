@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.boohat.app.ui

import android.animation.ValueAnimator
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.boohat.app.data.ExerciseEntity
import com.boohat.app.data.ExerciseGuide
import com.boohat.app.data.ExerciseGuides
import com.boohat.app.data.Muscle
import com.boohat.app.data.MuscleMap
import com.boohat.app.ui.drawings.PreviewColors
import com.boohat.app.ui.drawings.drawingFor
import com.boohat.app.ui.drawings.previews
import com.boohat.app.ui.theme.Accent
import com.boohat.app.ui.theme.CardShape
import com.boohat.app.ui.theme.LocalBhPalette
import com.boohat.app.ui.theme.Panel
import com.boohat.app.ui.theme.Panel2
import com.boohat.app.ui.theme.TextHi
import com.boohat.app.ui.theme.TextLo

/** Muscles that hold the body steady. Shown in the preview only; they earn no points. */
private val steadying = mapOf("Push-up" to listOf(Muscle.ABS))

/** The animated figure with its muscle key and play controls. Shows nothing if the exercise has no drawing. */
@Composable
fun ExercisePreview(exercise: ExerciseEntity, modifier: Modifier = Modifier) {
    val drawing = remember(exercise.name) { drawingFor(exercise.name) } ?: return
    val palette = LocalBhPalette.current
    val colors = remember(palette) { PreviewColors(palette) }
    // Starts paused if the phone is set to remove animations.
    var playing by remember(drawing) { mutableStateOf(ValueAnimator.areAnimatorsEnabled()) }
    val position = remember(drawing) { mutableFloatStateOf(0f) }

    LaunchedEffect(drawing, playing) {
        if (!playing) return@LaunchedEffect
        var seconds = drawing.timing.secondsAt(position.floatValue)
        var last = withFrameNanos { it }
        while (true) {
            withFrameNanos { now ->
                seconds = (seconds + ((now - last) / 1e9f).coerceAtMost(0.05f)) % drawing.timing.cycleSeconds
                last = now
                position.floatValue = drawing.timing.positionAt(seconds)
            }
        }
    }

    Column(modifier) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
            Canvas(
                Modifier
                    .heightIn(max = 300.dp)
                    .aspectRatio(drawing.width / drawing.height)
                    .semantics { contentDescription = drawing.description; role = Role.Image },
            ) {
                val scale = size.width / drawing.width
                withTransform({
                    scale(scale, scale, Offset.Zero)
                    translate(-drawing.left, -drawing.top)
                }) {
                    with(drawing) { draw(position.floatValue, colors) }
                }
            }
            drawing.view?.let {
                Text(it, style = MaterialTheme.typography.labelSmall, color = TextLo, modifier = Modifier.align(Alignment.TopStart))
            }
        }
        Spacer(Modifier.height(10.dp))
        MuscleKey(exercise, colors)
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { playing = !playing }) {
                Icon(
                    if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (playing) "Pause preview" else "Play preview",
                    tint = TextHi,
                )
            }
            PositionSlider(
                position = { position.floatValue },
                playing = playing,
                onChange = { playing = false; position.floatValue = it },
                modifier = Modifier.weight(1f).padding(end = 8.dp),
            )
        }
    }
}

/** On its own so that only the slider, not the whole preview, updates on every frame. */
@Composable
private fun PositionSlider(position: () -> Float, playing: Boolean, onChange: (Float) -> Unit, modifier: Modifier) {
    val value = position()
    val state = remember { SliderState(value) }
    SideEffect { state.value = value }
    // While it's playing, screen readers skip the slider: it would announce a new value on every frame.
    Box(if (playing) modifier.clearAndSetSemantics {} else modifier) {
        Slider(
            state = state,
            onValueChange = onChange,
            // Thinner and greyer than usual, so the figure stands out instead.
            thumb = { Box(Modifier.size(14.dp).background(TextHi, CircleShape)) },
            track = {
                SliderDefaults.Track(
                    sliderState = it,
                    colors = SliderDefaults.colors(activeTrackColor = TextLo, inactiveTrackColor = Panel2),
                    drawStopIndicator = null,
                    thumbTrackGapSize = 0.dp,
                    modifier = Modifier.height(4.dp),
                )
            },
            modifier = Modifier.semantics { contentDescription = "Position in the movement" },
        )
    }
}

/** Names the coloured muscles, using the same rules as the muscle points. */
@Composable
private fun MuscleKey(exercise: ExerciseEntity, colors: PreviewColors) {
    val targets = remember(exercise) { MuscleMap.targetsOf(exercise) }
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.padding(horizontal = 4.dp),
    ) {
        KeyItem("Main", targets.main, colors.main)
        KeyItem("Helping", targets.helpers, colors.helper)
        KeyItem("Steadying", steadying[exercise.name].orEmpty(), colors.main, filled = false)
    }
}

@Composable
private fun KeyItem(label: String, muscles: List<Muscle>, color: Color, filled: Boolean = true) {
    if (muscles.isEmpty()) return
    Row(verticalAlignment = Alignment.CenterVertically) {
        val corner = RoundedCornerShape(3.dp)
        Box(Modifier.size(12.dp).then(if (filled) Modifier.background(color, corner) else Modifier.border(1.5.dp, color, corner)))
        Spacer(Modifier.width(6.dp))
        Text(
            "$label: " + muscles.joinToString(", ") { it.label.lowercase() },
            style = MaterialTheme.typography.bodySmall,
            color = TextHi,
        )
    }
}

/** Set up, steps, common mistakes and breathing. */
@Composable
fun GuideText(guide: ExerciseGuide, modifier: Modifier = Modifier) {
    Column(modifier) {
        GuideHeading("Set up")
        GuideBody(guide.setUp)
        GuideHeading("Steps")
        guide.steps.forEachIndexed { i, step ->
            Row(Modifier.padding(bottom = 6.dp)) {
                Text(
                    "${i + 1}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = Accent,
                    modifier = Modifier.width(22.dp),
                )
                Text(step, style = MaterialTheme.typography.bodyMedium, color = TextHi)
            }
        }
        GuideHeading("Common mistakes")
        guide.mistakes.forEach { mistake ->
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) { append("${mistake.problem}: ") }
                    append(mistake.fix.replaceFirstChar { it.lowercase() })
                },
                style = MaterialTheme.typography.bodyMedium,
                color = TextHi,
                modifier = Modifier.padding(bottom = 6.dp),
            )
        }
        GuideHeading("Breathing")
        GuideBody(guide.breathing)
        Spacer(Modifier.height(14.dp))
        Text(ExerciseGuides.SAFETY_NOTE, style = MaterialTheme.typography.bodySmall, color = TextLo)
    }
}

@Composable
private fun GuideHeading(text: String) =
    SectionLabel(text, Modifier.padding(top = 14.dp, bottom = 6.dp).semantics { heading() })

@Composable
private fun GuideBody(text: String) = Text(text, style = MaterialTheme.typography.bodyMedium, color = TextHi)

/** The exercise page's "How to" card: tap the title to open or close it. */
@Composable
fun GuideCard(guide: ExerciseGuide, open: Boolean, onToggle: () -> Unit) {
    Surface(color = Panel, shape = CardShape, modifier = Modifier.fillMaxWidth()) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClickLabel = if (open) "Close guide" else "Open guide", onClick = onToggle)
                    .padding(16.dp),
            ) {
                Text("How to", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                Icon(
                    if (open) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                    contentDescription = null,
                    tint = TextLo,
                )
            }
            if (open) GuideText(guide, Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp))
        }
    }
}

/** True if there is a preview or guide to show for this exercise. */
fun hasHowTo(exerciseName: String): Boolean = exerciseName in previews || ExerciseGuides.of(exerciseName) != null

/** Preview and guide in a sheet over the workout, so nobody loses their place. */
@Composable
fun HowToSheet(exercise: ExerciseEntity, onDismiss: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Panel,
    ) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, bottom = 24.dp)) {
            Text(exercise.name, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(12.dp))
            ExercisePreview(exercise)
            ExerciseGuides.of(exercise.name)?.let { GuideText(it) }
        }
    }
}

/** Small tappable chip that opens [HowToSheet], next to the rest and unit chips. */
@Composable
fun HowToChip(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(Panel2)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp),
    ) {
        Icon(Icons.AutoMirrored.Rounded.HelpOutline, contentDescription = null, tint = TextLo, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(4.dp))
        Text("How to", style = MaterialTheme.typography.labelMedium, color = TextLo)
    }
}
