package com.drivetheory.app.ui.common

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.drivetheory.app.domain.model.Question
import com.drivetheory.app.ui.strings.LocalStrings
import com.drivetheory.app.ui.theme.LocalQuizColors

/** How one option is drawn: before the answer, after it in practice, or in exam mode (never revealed). */
private enum class OptionLook { IDLE, SELECTED, RIGHT, WRONG_PICK, DIMMED }

/**
 * The question, its picture (if any) and its options. [revealed] colours the right option green and a wrong pick red;
 * the mock test keeps it false until the end.
 */
@Composable
fun QuestionCard(
    question: Question,
    language: String,
    selected: Set<Int>,
    revealed: Boolean,
    onOptionClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(14.dp)) {
        question.image?.let { image ->
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                BankImage(
                    path = image,
                    contentDescription = null,
                    modifier = Modifier.fillMaxWidth().height(170.dp).padding(16.dp),
                )
            }
        }
        Text(
            text = question.text[language],
            style = MaterialTheme.typography.titleLarge,
        )
        if (question.isMultiSelect && !revealed) {
            Text(
                text = LocalStrings.current.selectAll,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        if (question.hasImageOptions) {
            ImageOptionsGrid(question, selected, revealed, onOptionClick)
        } else {
            question.options.forEachIndexed { index, option ->
                TextOption(
                    letter = ('A' + index).toString(),
                    text = option.text[language],
                    look = lookOf(question, index, selected, revealed),
                    enabled = !revealed,
                    onClick = { onOptionClick(index) },
                )
            }
        }
    }
}

private fun lookOf(question: Question, index: Int, selected: Set<Int>, revealed: Boolean): OptionLook {
    val isPicked = index in selected
    if (!revealed) return if (isPicked) OptionLook.SELECTED else OptionLook.IDLE
    if (index in question.correct) return OptionLook.RIGHT
    return if (isPicked) OptionLook.WRONG_PICK else OptionLook.DIMMED
}

@Composable
private fun TextOption(
    letter: String,
    text: String,
    look: OptionLook,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val quiz = LocalQuizColors.current
    val scheme = MaterialTheme.colorScheme
    val style = optionStyle(look, scheme.primary, quiz.correctContainer, quiz.wrongContainer, quiz.correct, quiz.wrong)
    val container by animateColorAsState(style.container ?: scheme.surfaceContainerLow, tween(260), label = "optBg")
    val border by animateColorAsState(style.border ?: scheme.outlineVariant, tween(260), label = "optBorder")
    val alpha by animateFloatAsState(if (look == OptionLook.DIMMED) 0.5f else 1f, tween(260), label = "optAlpha")
    PressableSurface(
        onClick = onClick,
        enabled = enabled,
        color = container,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { this.alpha = alpha }
            .popOn(if (look == OptionLook.RIGHT) 1 else 0, peak = 1.04f),
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = CircleShape,
                color = if (look == OptionLook.SELECTED) scheme.primary else scheme.surfaceContainerHighest,
                border = BorderStroke(1.5.dp, border),
                modifier = Modifier.size(34.dp).popOn(if (look == OptionLook.SELECTED) 1 else 0, peak = 1.25f),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = letter,
                        fontWeight = FontWeight.Bold,
                        color = if (look == OptionLook.SELECTED) scheme.onPrimary else scheme.onSurface,
                    )
                }
            }
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
            )
            ResultIcon(look)
        }
    }
}

@Composable
private fun ImageOptionsGrid(
    question: Question,
    selected: Set<Int>,
    revealed: Boolean,
    onOptionClick: (Int) -> Unit,
) {
    val quiz = LocalQuizColors.current
    val scheme = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        question.options.indices.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { index ->
                    val look = lookOf(question, index, selected, revealed)
                    val style = optionStyle(look, scheme.primary, quiz.correctContainer, quiz.wrongContainer, quiz.correct, quiz.wrong)
                    val container by animateColorAsState(style.container ?: scheme.surfaceContainerLow, tween(260), label = "imgBg")
                    val border by animateColorAsState(style.border ?: scheme.outlineVariant, tween(260), label = "imgBorder")
                    val alpha by animateFloatAsState(if (look == OptionLook.DIMMED) 0.45f else 1f, tween(260), label = "imgAlpha")
                    PressableSurface(
                        onClick = { onOptionClick(index) },
                        enabled = !revealed,
                        color = container,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .graphicsLayer { this.alpha = alpha }
                            .popOn(if (look == OptionLook.RIGHT) 1 else 0, peak = 1.06f)
                            .popOn(if (look == OptionLook.SELECTED) 1 else 0, peak = 1.05f),
                    ) {
                        Box {
                            Surface(
                                color = Color.Transparent,
                                border = BorderStroke(if (look == OptionLook.IDLE) 1.dp else 3.dp, border),
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier.matchParentSize(),
                            ) {}
                            BankImage(
                                path = question.options[index].image.orEmpty(),
                                contentDescription = null,
                                modifier = Modifier.fillMaxWidth().aspectRatio(1f).padding(18.dp),
                            )
                            Box(modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)) {
                                ResultIcon(look)
                            }
                        }
                    }
                }
                if (row.size == 1) Box(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun ResultIcon(look: OptionLook) {
    val quiz = LocalQuizColors.current
    AnimatedVisibility(
        visible = look == OptionLook.RIGHT || look == OptionLook.WRONG_PICK,
        enter = scaleIn(spring(dampingRatio = Spring.DampingRatioHighBouncy, stiffness = Spring.StiffnessMedium)),
        exit = scaleOut(),
    ) {
        if (look == OptionLook.WRONG_PICK) {
            Icon(Icons.Rounded.Cancel, contentDescription = null, tint = quiz.wrong, modifier = Modifier.size(28.dp))
        } else {
            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = quiz.correct, modifier = Modifier.size(28.dp))
        }
    }
}

private data class OptionStyle(val container: Color?, val border: Color?)

private fun optionStyle(
    look: OptionLook,
    primary: Color,
    correctContainer: Color,
    wrongContainer: Color,
    correct: Color,
    wrong: Color,
): OptionStyle = when (look) {
    OptionLook.IDLE, OptionLook.DIMMED -> OptionStyle(null, null)
    OptionLook.SELECTED -> OptionStyle(null, primary)
    OptionLook.RIGHT -> OptionStyle(correctContainer, correct)
    OptionLook.WRONG_PICK -> OptionStyle(wrongContainer, wrong)
}
