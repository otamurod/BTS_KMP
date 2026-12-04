package uz.otamurod.bts.orders.ui.screen.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.LifecycleStartEffect
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import uz.otamurod.bts.core.domain.model.Coordinates
import uz.otamurod.bts.core.domain.model.LocationStatus
import uz.otamurod.bts.core.ui.designsystem.BtsTheme
import uz.otamurod.bts.core.ui.map.OrderMap
import uz.otamurod.bts.core.ui.map.OrderMapState
import uz.otamurod.bts.orders.domain.sample.SampleDataProvider
import uz.otamurod.bts.orders.resources.Res
import uz.otamurod.bts.orders.resources.back_to_orders
import uz.otamurod.bts.orders.resources.offline_route_pending
import uz.otamurod.bts.orders.resources.offline_route_visible
import uz.otamurod.bts.orders.resources.order_not_found
import uz.otamurod.bts.orders.resources.order_number
import uz.otamurod.bts.orders.resources.orders_error
import uz.otamurod.bts.orders.resources.retry
import uz.otamurod.bts.orders.ui.model.OrderDetailState
import uz.otamurod.bts.orders.ui.screen.detail.widgets.OrderDetailMessageWidget
import uz.otamurod.bts.orders.ui.screen.detail.widgets.OrderDetailReadyWidget
import uz.otamurod.bts.orders.ui.screen.widgets.InternetConnectionNoticeWidget
import uz.otamurod.bts.orders.ui.screen.widgets.OrderBackToolbarWidget

/** Displays a saved order and its host-rendered map. */
@Composable
fun OrderDetailScreen(
    orderId: String,
    onBack: () -> Unit,
    mapEnabled: Boolean,
    viewModel: OrderDetailViewModel = koinViewModel(),
) {
    LaunchedEffect(orderId) {
        viewModel.observe(orderId)
    }

    LifecycleStartEffect(mapEnabled) {
        viewModel.startForeground(mapEnabled)

        onStopOrDispose {
            viewModel.stopForeground()
        }
    }

    OrderDetailView(
        state = viewModel.state,
        mapEnabled = mapEnabled,
        route = viewModel.route,
        completedSegments = viewModel.completedSegments,
        waypoints = viewModel.waypoints,
        routeFailed = viewModel.routeFailed,
        isOffline = viewModel.isOffline,
        locationStatus = viewModel.locationStatus,
        actions = OrderDetailActions(
            onBack = onBack,
            onRetry = viewModel::retry,
            onRetryRoute = viewModel::retryRoute,
            onWaypointAdded = viewModel::addWaypoint,
            onOpenLocationSettings = viewModel::openLocationSettings,
        ),
    )
}

@Composable
private fun OrderDetailView(
    state: OrderDetailState,
    mapEnabled: Boolean,
    route: List<Coordinates>,
    completedSegments: Int,
    waypoints: List<Coordinates>,
    routeFailed: Boolean,
    locationStatus: LocationStatus,
    actions: OrderDetailActions,
    isOffline: Boolean = false,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface),
    ) {
        OrderBackToolbarWidget(
            title = when (state) {
                is OrderDetailState.Ready -> stringResource(Res.string.order_number, state.order.number)
                else -> ""
            },
            onBack = actions.onBack,
        )

        if (mapEnabled && state is OrderDetailState.Ready) {
            InternetConnectionNoticeWidget(
                isOffline = isOffline,
                message = if (route.isEmpty()) {
                    Res.string.offline_route_pending
                } else {
                    Res.string.offline_route_visible
                },
            )
        }

        when (state) {
            OrderDetailState.Loading -> Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }

            OrderDetailState.Missing -> OrderDetailMessageWidget(
                message = stringResource(Res.string.order_not_found),
                actionLabel = stringResource(Res.string.back_to_orders),
                onAction = actions.onBack,
            )

            OrderDetailState.Failed -> OrderDetailMessageWidget(
                message = stringResource(Res.string.orders_error),
                actionLabel = stringResource(Res.string.retry),
                onAction = actions.onRetry,
            )

            is OrderDetailState.Ready -> OrderDetailReadyWidget(
                order = state.order,
                mapEnabled = mapEnabled,
                routeFailed = routeFailed && !isOffline,
                locationStatus = locationStatus,
                onRetryRoute = actions.onRetryRoute,
                onOpenLocationSettings = actions.onOpenLocationSettings,
            ) { modifier ->
                OrderMap(
                    modifier = modifier,
                    state = OrderMapState(
                        pickup = state.order.pickup.coordinates,
                        delivery = state.order.delivery.coordinates,
                        user = (locationStatus as? LocationStatus.Available)?.coordinates,
                        route = route,
                        completedSegments = completedSegments,
                        waypoints = waypoints,
                    ),
                    onWaypointAdded = actions.onWaypointAdded,
                )
            }
        }
    }
}

private class OrderDetailActions(
    val onBack: () -> Unit,
    val onRetry: () -> Unit,
    val onRetryRoute: () -> Unit,
    val onWaypointAdded: (Coordinates) -> Unit,
    val onOpenLocationSettings: () -> Unit,
)

@Preview(showBackground = true, widthDp = 375, heightDp = 812)
@Composable
private fun OrderDetailViewPreview() {
    BtsTheme {
        OrderDetailView(
            state = OrderDetailState.Ready(
                SampleDataProvider().provide().first(),
            ),
            mapEnabled = false,
            route = emptyList(),
            completedSegments = 0,
            waypoints = emptyList(),
            routeFailed = false,
            locationStatus = LocationStatus.WaitingForFix,
            actions = OrderDetailActions(
                onBack = {},
                onRetry = {},
                onRetryRoute = {},
                onWaypointAdded = {},
                onOpenLocationSettings = {},
            ),
        )
    }
}
