package uz.otamurod.bts.orders.ui.screen.widgets

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import uz.otamurod.bts.core.ui.designsystem.BtsTheme
import uz.otamurod.bts.orders.resources.Res
import uz.otamurod.bts.orders.resources.connection_restored
import uz.otamurod.bts.orders.resources.internet_settings
import uz.otamurod.bts.orders.resources.offline_enable_internet
import uz.otamurod.bts.orders.resources.offline_enable_internet_ios
import uz.otamurod.bts.orders.resources.offline_orders
import uz.otamurod.bts.orders.resources.offline_title

@Composable
internal fun InternetConnectionNoticeWidget(
    isOffline: Boolean,
    message: StringResource,
    modifier: Modifier = Modifier,
) {
    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    val canShowNotice = lifecycleState.isAtLeast(Lifecycle.State.RESUMED) && LocalWindowInfo.current.isWindowFocused
    var wasOffline by remember { mutableStateOf(false) }
    var showRestored by remember { mutableStateOf(false) }

    LaunchedEffect(isOffline, canShowNotice) {
        if (isOffline) {
            wasOffline = true
            showRestored = false
        } else if (canShowNotice && (wasOffline || showRestored)) {
            // Start the countdown when the user can see the notice after leaving system settings.
            wasOffline = false
            showRestored = true
            delay(3.seconds)
            showRestored = false
        }
    }

    when {
        isOffline -> OfflineNotice(
            message = message,
            onOpenSettings = rememberOpenInternetSettings(),
            modifier = modifier,
        )

        showRestored -> Surface(
            modifier = modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ) {
            Text(
                text = stringResource(Res.string.connection_restored),
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier
                    .semantics {
                        liveRegion = LiveRegionMode.Polite
                    }
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            )
        }
    }
}

@Composable
private fun OfflineNotice(
    message: StringResource,
    onOpenSettings: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
    ) {
        Row(
            modifier = Modifier.padding(
                start = 16.dp,
                end = 8.dp,
                top = 8.dp,
                bottom = 8.dp,
            ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .semantics(mergeDescendants = true) {
                        liveRegion = LiveRegionMode.Polite
                    },
            ) {
                Text(
                    text = stringResource(Res.string.offline_title),
                    style = MaterialTheme.typography.labelLarge,
                )

                Text(
                    text = stringResource(
                        if (onOpenSettings == null) {
                            Res.string.offline_enable_internet_ios
                        } else {
                            Res.string.offline_enable_internet
                        },
                    ),
                    style = MaterialTheme.typography.bodySmall,
                )

                Text(
                    text = stringResource(message),
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            if (onOpenSettings != null) {
                TextButton(onClick = onOpenSettings) {
                    Text(text = stringResource(Res.string.internet_settings))
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 375)
@Composable
private fun OfflineNoticePreview() {
    BtsTheme {
        OfflineNotice(
            message = Res.string.offline_orders,
            onOpenSettings = {},
        )
    }
}
