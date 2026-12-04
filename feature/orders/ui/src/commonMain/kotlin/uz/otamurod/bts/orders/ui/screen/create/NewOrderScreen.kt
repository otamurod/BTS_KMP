package uz.otamurod.bts.orders.ui.screen.create

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.LifecycleStartEffect
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import uz.otamurod.bts.core.domain.model.Coordinates
import uz.otamurod.bts.core.domain.model.LocationStatus
import uz.otamurod.bts.core.ui.designsystem.BtsTheme
import uz.otamurod.bts.core.ui.map.OrderMap
import uz.otamurod.bts.core.ui.map.OrderMapState
import uz.otamurod.bts.core.ui.map.OrderMapStop
import uz.otamurod.bts.orders.resources.Res
import uz.otamurod.bts.orders.resources.create_order_title
import uz.otamurod.bts.orders.resources.map_key_missing
import uz.otamurod.bts.orders.resources.offline_create_pending
import uz.otamurod.bts.orders.resources.offline_create_ready
import uz.otamurod.bts.orders.ui.model.NewOrderState
import uz.otamurod.bts.orders.ui.screen.create.widgets.NewOrderFormWidget
import uz.otamurod.bts.orders.ui.screen.widgets.InternetConnectionNoticeWidget
import uz.otamurod.bts.orders.ui.screen.widgets.OrderBackToolbarWidget

@Composable
fun NewOrderScreen(
    mapEnabled: Boolean,
    onBack: () -> Unit,
    onCreated: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: NewOrderViewModel = koinViewModel(),
) {
    val focus = LocalFocusManager.current

    LifecycleStartEffect(mapEnabled) {
        if (mapEnabled) {
            viewModel.startLocation()
        }

        onStopOrDispose {
            viewModel.stopLocation()
        }
    }

    val currentOnCreated by rememberUpdatedState(onCreated)
    LaunchedEffect(viewModel.state.saved) {
        if (viewModel.state.saved) {
            currentOnCreated()
        }
    }

    NewOrderView(
        state = viewModel.state,
        mapEnabled = mapEnabled,
        actions = NewOrderActions(
            onBack = onBack,
            onEdit = viewModel::edit,
            onStopMoved = viewModel::usePoint,
            onRetry = viewModel::retry,
            onSettings = viewModel::openSettings,
            onConfirm = {
                focus.clearFocus()
                viewModel.confirm()
            },
        ),
        modifier = modifier,
    )
}

@Composable
private fun NewOrderView(
    state: NewOrderState,
    mapEnabled: Boolean,
    actions: NewOrderActions,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .imePadding(),
    ) {
        OrderBackToolbarWidget(title = stringResource(Res.string.create_order_title), onBack = actions.onBack)

        if (mapEnabled) {
            val offlineMessage = if (state.route == null) {
                Res.string.offline_create_pending
            } else {
                Res.string.offline_create_ready
            }

            InternetConnectionNoticeWidget(
                isOffline = state.isOffline,
                message = offlineMessage,
            )
        }

        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            val formMaxHeight = maxHeight * 0.78f

            Column(
                modifier = Modifier.fillMaxSize(),
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background),
                    contentAlignment = Alignment.Center,
                ) {
                    if (mapEnabled) {
                        OrderMap(
                            state = OrderMapState(
                                pickup = state.pickup.pin,
                                delivery = state.delivery.pin,
                                user = null,
                                route = state.route?.geometry.orEmpty(),
                            ),
                            onStopMoved = if (state.saving) {
                                null
                            } else {
                                actions.onStopMoved
                            },
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        Text(
                            text = stringResource(Res.string.map_key_missing),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }

                NewOrderFormWidget(
                    state = state,
                    mapEnabled = mapEnabled,
                    maxHeight = formMaxHeight,
                    onEdit = actions.onEdit,
                    onRetry = actions.onRetry,
                    onSettings = actions.onSettings,
                    onConfirm = actions.onConfirm,
                )
            }
        }
    }
}

private class NewOrderActions(
    val onBack: () -> Unit,
    val onEdit: (OrderMapStop, String) -> Unit,
    val onStopMoved: (OrderMapStop, Coordinates) -> Unit,
    val onRetry: (OrderMapStop) -> Unit,
    val onSettings: () -> Unit,
    val onConfirm: () -> Unit,
)

@Preview(showBackground = true, widthDp = 375, heightDp = 730)
@Composable
private fun NewOrderViewPreview() {
    BtsTheme {
        NewOrderView(
            state = NewOrderState(location = LocationStatus.PermissionDenied, awaitingPickupFix = false),
            mapEnabled = false,
            actions = NewOrderActions(
                onBack = {},
                onEdit = { _, _ -> },
                onStopMoved = { _, _ -> },
                onRetry = {},
                onSettings = {},
                onConfirm = {},
            ),
        )
    }
}
