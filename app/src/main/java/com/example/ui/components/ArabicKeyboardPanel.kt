package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.KeyboardHide
import androidx.compose.material.icons.rounded.SpaceBar
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R

private val row1Letters = listOf("ض", "ص", "ث", "ق", "ف", "غ", "ع", "ه", "خ", "ح", "ج", "د")
private val row2Letters = listOf("ش", "س", "ي", "ب", "ل", "ا", "ت", "ن", "م", "ك", "ط")
private val row3Letters = listOf("ئ", "ء", "ؤ", "ر", "لا", "ى", "ة", "و", "ز", "ظ")

private val row1Numbers = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
private val row2Extra = listOf("أ", "إ", "آ", "لأ", "لإ", "لآ", "-", "/", ":", "،")
private val row3Symbols = listOf(".", "؛", "؟", "!", "(", ")", "+", "#", "*")

@Composable
fun ArabicKeyboardPanel(
    onKeyPress: (String) -> Unit,
    onBackspace: () -> Unit,
    onSpace: () -> Unit,
    onHide: () -> Unit,
    preferNumbersMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    var numbersMode by remember { mutableStateOf(preferNumbersMode) }
    androidx.compose.runtime.LaunchedEffect(preferNumbersMode) {
        numbersMode = preferNumbersMode
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("arabic_keyboard_panel"),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 6.dp,
        shadowElevation = 8.dp,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        // Keep standard physical left-to-right keyboard layout regardless of app RTL
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 6.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (!numbersMode) {
                    KeyRow(keys = row1Letters, onKeyPress = onKeyPress)
                    KeyRow(keys = row2Letters, onKeyPress = onKeyPress)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        row3Letters.forEach { key ->
                            KeyboardKey(
                                label = key,
                                onClick = { onKeyPress(key) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        ActionKey(
                            onClick = onBackspace,
                            modifier = Modifier
                                .weight(1.4f)
                                .testTag("arabic_key_backspace")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                contentDescription = stringResource(R.string.keyboard_backspace),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                } else {
                    KeyRow(keys = row1Numbers, onKeyPress = onKeyPress)
                    KeyRow(keys = row2Extra, onKeyPress = onKeyPress)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        row3Symbols.forEach { key ->
                            KeyboardKey(
                                label = key,
                                onClick = { onKeyPress(key) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        ActionKey(
                            onClick = onBackspace,
                            modifier = Modifier
                                .weight(1.4f)
                                .testTag("arabic_key_backspace")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                contentDescription = stringResource(R.string.keyboard_backspace),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Bottom Utility Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ActionKey(
                        onClick = { numbersMode = !numbersMode },
                        modifier = Modifier
                            .weight(1.3f)
                            .testTag("arabic_key_mode_toggle")
                    ) {
                        Text(
                            text = if (numbersMode) "أ ب ج" else "123",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    ActionKey(
                        onClick = onSpace,
                        modifier = Modifier
                            .weight(3.5f)
                            .testTag("arabic_key_space"),
                        isPrimarySpace = true
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SpaceBar,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.keyboard_space),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    ActionKey(
                        onClick = onHide,
                        modifier = Modifier
                            .weight(1.3f)
                            .testTag("arabic_key_hide")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.KeyboardHide,
                            contentDescription = stringResource(R.string.keyboard_done),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KeyRow(
    keys: List<String>,
    onKeyPress: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        keys.forEach { key ->
            KeyboardKey(
                label = key,
                onClick = { onKeyPress(key) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun KeyboardKey(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shadowElevation = 1.dp,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(44.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                fontSize = 17.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ActionKey(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isPrimarySpace: Boolean = false,
    content: @Composable () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (isPrimarySpace) {
            MaterialTheme.colorScheme.surface
        } else {
            MaterialTheme.colorScheme.primaryContainer
        },
        contentColor = if (isPrimarySpace) {
            MaterialTheme.colorScheme.onSurface
        } else {
            MaterialTheme.colorScheme.onPrimaryContainer
        },
        shadowElevation = 1.dp,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(46.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            content()
        }
    }
}
