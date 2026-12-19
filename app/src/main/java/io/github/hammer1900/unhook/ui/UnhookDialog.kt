package io.github.hammer1900.unhook.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import io.github.hammer1900.unhook.ui.theme.LocalUnhookPalette

/**
 * The one dialog shell. It draws edge-to-edge so it can consume the IME inset itself: the dialog
 * stays centered in the space above the keyboard instead of extending behind it. A tap outside
 * the surface dismisses; the surface consumes taps so its scrollable text and actions stay put.
 */
@Suppress("LongMethod", "LongParameterList")
@Composable
fun UnhookDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    dismissButton: (@Composable () -> Unit)? = null,
    title: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null,
    shape: Shape = RoundedCornerShape(24.dp),
    containerColor: Color = LocalUnhookPalette.current.surface,
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        val scrimInteraction = remember { MutableInteractionSource() }
        Box(Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable(
                        interactionSource = scrimInteraction,
                        indication = null,
                        onClick = onDismissRequest,
                    ),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing),
            ) {
                BoxWithConstraints(Modifier.fillMaxSize()) {
                    val compact = maxHeight < 360.dp
                    val outerHorizontal = if (compact) 8.dp else 20.dp
                    val outerVertical = if (compact) 4.dp else 24.dp
                    val innerPadding = if (compact) 8.dp else 24.dp
                    val titleBottom = if (compact) 4.dp else 16.dp
                    val textBottom = if (compact) 4.dp else 24.dp
                    val buttonSpacing = if (compact) 4.dp else 8.dp
                    val buttonRowSpacing = if (compact) 4.dp else 12.dp
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(
                                horizontal = outerHorizontal,
                                vertical = outerVertical,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = modifier
                                .sizeIn(minWidth = 280.dp, maxWidth = 560.dp)
                                .fillMaxWidth()
                                .pointerInput(Unit) {
                                    awaitPointerEventScope {
                                        while (true) {
                                            awaitPointerEvent()
                                        }
                                    }
                                },
                        ) {
                            Surface(
                                shape = shape,
                                color = containerColor,
                                tonalElevation = 6.dp,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(innerPadding),
                                ) {
                                    if (title != null) {
                                        Box(Modifier.padding(bottom = titleBottom)) {
                                            title()
                                        }
                                    }
                                    if (text != null) {
                                        Box(
                                            modifier = Modifier
                                                .weight(1f, fill = false)
                                                .padding(bottom = textBottom),
                                        ) {
                                            text()
                                        }
                                    }
                                    FlowRow(
                                        modifier = Modifier.align(Alignment.End),
                                        horizontalArrangement =
                                            Arrangement.spacedBy(
                                                buttonSpacing,
                                                Alignment.End,
                                            ),
                                        verticalArrangement =
                                            Arrangement.spacedBy(buttonRowSpacing),
                                    ) {
                                        if (dismissButton != null) dismissButton()
                                        confirmButton()
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
