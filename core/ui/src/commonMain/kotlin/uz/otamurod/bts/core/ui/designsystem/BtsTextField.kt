package uz.otamurod.bts.core.ui.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

/** A single-line outlined field with a persistent label and optional inline feedback. */
@Composable
fun BtsTextField(
    modifier: Modifier = Modifier,
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    enabled: Boolean = true,
    showLabel: Boolean = true,
    accentBorder: Boolean = false,
    errorMessage: String? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    trailing: (@Composable () -> Unit)? = null,
) {
    val scheme = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val borderColor = when {
        errorMessage != null -> scheme.error
        !enabled -> scheme.outlineVariant
        focused -> scheme.primary
        accentBorder -> BtsColors.route
        else -> scheme.outlineVariant
    }

    val textColor = if (enabled) {
        scheme.onSurface
    } else {
        scheme.onSurfaceVariant
    }

    val shape = MaterialTheme.shapes.medium

    Column(
        modifier = modifier.fillMaxWidth(),
    ) {
        if (showLabel) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier
                    .padding(bottom = BtsLayout.extraSmall)
                    .clearAndSetSemantics {},
            )
        }

        BasicTextField(
            modifier = Modifier
                .fillMaxWidth()
                .semantics {
                    contentDescription = label
                    errorMessage?.let { error(it) }
                },
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = textColor),
            cursorBrush = SolidColor(scheme.primary),
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            interactionSource = interactionSource,
            decorationBox = { input ->
                Row(
                    modifier = Modifier
                        .heightIn(min = BtsLayout.controlHeight)
                        .background(scheme.surface, shape)
                        .border(
                            width = if (focused) 2.dp else 1.dp,
                            color = borderColor,
                            shape = shape,
                        )
                        .padding(horizontal = BtsLayout.large),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = BtsLayout.small),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        if (!showLabel && value.isEmpty()) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodyMedium,
                                color = scheme.onSurfaceVariant,
                                modifier = Modifier.clearAndSetSemantics {},
                            )
                        }
                        input()
                    }

                    if (trailing != null) {
                        Box(modifier = Modifier.padding(start = BtsLayout.small)) {
                            trailing()
                        }
                    }
                }
            },
        )

        if (errorMessage != null) {
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodySmall,
                color = scheme.error,
                modifier = Modifier
                    .padding(top = BtsLayout.extraSmall)
                    .clearAndSetSemantics {},
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 375)
@Composable
private fun BtsTextFieldPreview() {
    BtsTheme {
        BtsTextField(
            value = "12a, Yunusobod, Toshkent",
            onValueChange = {},
            label = "Qayerdan",
            accentBorder = true,
        )
    }
}
