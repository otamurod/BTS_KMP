package uz.otamurod.bts.core.ui.designsystem

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview

/** Provides the common header layout for titles, navigation icons, and actions. */
@Composable
fun BtsToolbar(
    modifier: Modifier = Modifier,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = BtsLayout.toolbarHeight)
                .padding(
                    start = if (leading == null) {
                        BtsLayout.extraLarge
                    } else {
                        BtsLayout.extraSmall
                    },
                    end = if (trailing == null) {
                        BtsLayout.large
                    } else {
                        BtsLayout.small
                    },
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            leading?.invoke()

            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart,
            ) {
                content()
            }

            trailing?.invoke()
        }
    }
}

@Preview(showBackground = true, widthDp = 375)
@Composable
private fun BtsToolbarPreview() {
    BtsTheme {
        BtsToolbar {
            Text(
                text = "Buyurtmalar",
                style = MaterialTheme.typography.titleLarge,
            )
        }
    }
}
