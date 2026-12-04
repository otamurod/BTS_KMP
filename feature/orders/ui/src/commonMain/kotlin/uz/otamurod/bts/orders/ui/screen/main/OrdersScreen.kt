package uz.otamurod.bts.orders.ui.screen.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.icerock.moko.permissions.DeniedAlwaysException
import dev.icerock.moko.permissions.DeniedException
import dev.icerock.moko.permissions.Permission
import dev.icerock.moko.permissions.compose.BindEffect
import dev.icerock.moko.permissions.compose.rememberPermissionsControllerFactory
import dev.icerock.moko.permissions.location.LOCATION
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import uz.otamurod.bts.core.domain.interactor.InternetConnectionInteractorApi
import uz.otamurod.bts.core.domain.model.Coordinates
import uz.otamurod.bts.core.domain.model.LocationStatus
import uz.otamurod.bts.core.ui.designsystem.BtsButton
import uz.otamurod.bts.core.ui.designsystem.BtsLayout
import uz.otamurod.bts.core.ui.designsystem.BtsTheme
import uz.otamurod.bts.orders.domain.interactor.OrdersRankingHelper
import uz.otamurod.bts.orders.domain.sample.SampleDataProvider
import uz.otamurod.bts.orders.resources.Res
import uz.otamurod.bts.orders.resources.offline_orders
import uz.otamurod.bts.orders.resources.orders_empty
import uz.otamurod.bts.orders.resources.orders_error
import uz.otamurod.bts.orders.resources.orders_no_results
import uz.otamurod.bts.orders.resources.retry
import uz.otamurod.bts.orders.ui.model.OrdersState
import uz.otamurod.bts.orders.ui.screen.main.widgets.CenterMessageWidget
import uz.otamurod.bts.orders.ui.screen.main.widgets.LocationNoticeWidget
import uz.otamurod.bts.orders.ui.screen.main.widgets.OrderCardWidget
import uz.otamurod.bts.orders.ui.screen.main.widgets.OrdersToolbarWidget
import uz.otamurod.bts.orders.ui.screen.widgets.InternetConnectionNoticeWidget

@Composable
fun OrdersScreen(
    onOrderClick: (String) -> Unit,
    resetSearch: Boolean = false,
    onSearchReset: () -> Unit = {},
    viewModel: OrdersViewModel = koinViewModel(),
) {
    val connection = koinInject<InternetConnectionInteractorApi>()
    val isOnline by remember(connection) {
        connection.observe()
    }.collectAsStateWithLifecycle(initialValue = true)

    val permissionsFactory = rememberPermissionsControllerFactory()
    val permissionsController = remember(permissionsFactory) {
        permissionsFactory.createPermissionsController()
    }
    val scope = rememberCoroutineScope()
    var permissionRequested by rememberSaveable { mutableStateOf(false) }

    BindEffect(permissionsController)

    val currentOnSearchReset by rememberUpdatedState(onSearchReset)
    LaunchedEffect(resetSearch) {
        if (resetSearch) {
            viewModel.showSearch(false)
            currentOnSearchReset()
        }
    }

    LifecycleStartEffect(viewModel) {
        viewModel.startForeground()

        onStopOrDispose {
            viewModel.stopForeground()
        }
    }

    LaunchedEffect(permissionsController) {
        if (permissionsController.isPermissionGranted(Permission.LOCATION)) {
            viewModel.onPermissionResult(true)
        } else if (!permissionRequested) {
            permissionRequested = true

            try {
                permissionsController.providePermission(Permission.LOCATION)
                viewModel.onPermissionResult(true)
            } catch (_: DeniedAlwaysException) {
                viewModel.onPermissionResult(false)
            } catch (_: DeniedException) {
                viewModel.onPermissionResult(false)
            }
        } else {
            viewModel.onPermissionResult(false)
        }
    }

    LifecycleEventEffect(
        event = Lifecycle.Event.ON_RESUME,
    ) {
        scope.launch {
            viewModel.onPermissionResult(
                granted = permissionsController.isPermissionGranted(Permission.LOCATION),
            )
        }
    }

    OrdersView(
        state = viewModel.state,
        locationStatus = viewModel.locationStatus,
        searchQuery = viewModel.searchQuery,
        isSearchVisible = viewModel.isSearchVisible,
        isOffline = !isOnline,
        actions = OrdersScreenActions(
            onOrderClick = onOrderClick,
            onSearchClick = {
                viewModel.showSearch(!viewModel.isSearchVisible)
            },
            onQueryChange = viewModel::updateSearchQuery,
            onRetry = viewModel::retry,
            onOpenSettings = {
                if (viewModel.locationStatus == LocationStatus.PermissionDenied) {
                    permissionsController.openAppSettings()
                } else {
                    viewModel.openLocationSettings()
                }
            },
        ),
    )
}

@Composable
private fun OrdersView(
    state: OrdersState,
    locationStatus: LocationStatus,
    searchQuery: String,
    isSearchVisible: Boolean,
    isOffline: Boolean = false,
    actions: OrdersScreenActions,
) {
    val listState = rememberLazyListState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface),
    ) {
        OrdersToolbarWidget(
            searchQuery = searchQuery,
            isSearchVisible = isSearchVisible,
            onSearchClick = actions.onSearchClick,
            onQueryChange = actions.onQueryChange,
        )

        InternetConnectionNoticeWidget(
            isOffline = isOffline,
            message = Res.string.offline_orders,
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
        ) {
            when (state) {
                OrdersState.Loading -> CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = MaterialTheme.colorScheme.primary,
                )

                OrdersState.Failed -> Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(text = stringResource(Res.string.orders_error))

                    Spacer(modifier = Modifier.height(12.dp))

                    BtsButton(text = stringResource(Res.string.retry), onClick = actions.onRetry)
                }

                is OrdersState.Ready -> {
                    when {
                        state.totalCount == 0 -> CenterMessageWidget(
                            message = stringResource(Res.string.orders_empty),
                        )

                        state.orders.isEmpty() -> CenterMessageWidget(
                            message = stringResource(Res.string.orders_no_results),
                        )

                        else -> LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            state = listState,
                            contentPadding = PaddingValues(BtsLayout.large),
                            verticalArrangement = Arrangement.spacedBy(BtsLayout.large),
                        ) {
                            items(state.orders, key = { it.id }) { order ->
                                OrderCardWidget(
                                    order = order,
                                    onClick = {
                                        actions.onOrderClick(order.id)
                                    },
                                )
                            }
                        }
                    }
                }
            }
            if (locationStatus == LocationStatus.PermissionDenied ||
                locationStatus == LocationStatus.ServicesDisabled
            ) {
                LocationNoticeWidget(
                    modifier = Modifier.align(Alignment.BottomCenter),
                    locationStatus = locationStatus,
                    onOpenSettings = actions.onOpenSettings,
                )
            }
        }
    }
}

private class OrdersScreenActions(
    val onOrderClick: (String) -> Unit,
    val onSearchClick: () -> Unit,
    val onQueryChange: (String) -> Unit,
    val onRetry: () -> Unit,
    val onOpenSettings: () -> Unit,
)

private val previewActions = OrdersScreenActions(
    onOrderClick = {},
    onSearchClick = {},
    onQueryChange = {},
    onRetry = {},
    onOpenSettings = {},
)

@Preview(showBackground = true, widthDp = 375, heightDp = 730)
@Composable
private fun OrdersViewPreview() {
    BtsTheme {
        OrdersView(
            state = OrdersState.Ready(
                orders = OrdersRankingHelper.rank(
                    orders = SampleDataProvider().provide(),
                    deviceCoordinates = Coordinates(41.3111, 69.2797),
                ),
                totalCount = 20,
            ),
            locationStatus = LocationStatus.WaitingForFix,
            searchQuery = "",
            isSearchVisible = false,
            actions = previewActions,
        )
    }
}

@Preview(showBackground = true, widthDp = 375, heightDp = 730)
@Composable
private fun OrdersViewEmptyPreview() {
    BtsTheme {
        OrdersView(
            state = OrdersState.Ready(emptyList(), 0),
            locationStatus = LocationStatus.WaitingForFix,
            searchQuery = "",
            isSearchVisible = false,
            actions = previewActions,
        )
    }
}

@Preview(showBackground = true, widthDp = 375, heightDp = 730)
@Composable
private fun OrdersViewLoadingPreview() {
    BtsTheme {
        OrdersView(
            state = OrdersState.Loading,
            locationStatus = LocationStatus.WaitingForFix,
            searchQuery = "",
            isSearchVisible = false,
            actions = previewActions,
        )
    }
}

@Preview(showBackground = true, widthDp = 375, heightDp = 730)
@Composable
private fun OrdersViewErrorPreview() {
    BtsTheme {
        OrdersView(
            state = OrdersState.Failed,
            locationStatus = LocationStatus.WaitingForFix,
            searchQuery = "",
            isSearchVisible = false,
            actions = previewActions,
        )
    }
}
