package uz.otamurod.bts.orders.ui.screen.detail.widgets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import uz.otamurod.bts.core.domain.model.LocationStatus
import uz.otamurod.bts.core.ui.designsystem.BtsLayout
import uz.otamurod.bts.core.ui.designsystem.BtsTheme
import uz.otamurod.bts.orders.domain.model.Order
import uz.otamurod.bts.orders.domain.sample.SampleDataProvider
import uz.otamurod.bts.orders.resources.Res
import uz.otamurod.bts.orders.resources.distance_km
import uz.otamurod.bts.orders.resources.map_key_missing
import uz.otamurod.bts.orders.resources.retry
import uz.otamurod.bts.orders.resources.route_error
import uz.otamurod.bts.orders.ui.screen.main.widgets.LocationNoticeWidget
import uz.otamurod.bts.orders.ui.screen.widgets.OrderStopsWidget
import uz.otamurod.bts.orders.ui.utils.OrderDistanceFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun OrderDetailReadyWidget(
    order: Order,
    mapEnabled: Boolean,
    routeFailed: Boolean,
    locationStatus: LocationStatus,
    modifier: Modifier = Modifier,
    onRetryRoute: () -> Unit,
    onOpenLocationSettings: () -> Unit,
    map: @Composable (Modifier) -> Unit,
) {
    val peekHeight = BtsLayout.controlHeight
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Expanded,
        enabledValues = setOf(SheetValue.PartiallyExpanded, SheetValue.Expanded),
    )
    var sheetContentHeightPx by remember { mutableIntStateOf(0) }
    val sheetContentHeight = with(LocalDensity.current) {
        sheetContentHeightPx.toDp()
    }

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
    ) {
        val maxSheetContentHeight = (maxHeight * 0.65f - peekHeight).coerceAtLeast(0.dp)
        val scaffoldState = rememberBottomSheetScaffoldState(bottomSheetState = sheetState)

        BottomSheetScaffold(
            scaffoldState = scaffoldState,
            sheetPeekHeight = peekHeight,
            sheetMaxWidth = Dp.Unspecified,
            sheetShape = BtsLayout.sheetShape,
            sheetContainerColor = MaterialTheme.colorScheme.surface,
            sheetShadowElevation = 1.dp,
            containerColor = MaterialTheme.colorScheme.background,
            sheetDragHandle = {
                Box(
                    contentAlignment = Alignment.Center,
                ) {
                    BottomSheetDefaults.DragHandle(
                        width = 64.dp,
                        height = 3.dp,
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )
                }
            },
            sheetContent = {
                OrderDetailSheetContent(
                    modifier = Modifier
                        .heightIn(max = maxSheetContentHeight)
                        .onSizeChanged {
                            sheetContentHeightPx = it.height
                        },
                    order = order,
                )
            },
        ) { padding ->
            // Use the settled sheet state so dragging does not repeatedly refit the native map.
            val mapBottomPadding by remember {
                derivedStateOf {
                    if (sheetState.currentValue == SheetValue.Expanded) {
                        peekHeight + sheetContentHeight
                    } else {
                        padding.calculateBottomPadding()
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = mapBottomPadding),
            ) {
                OrderDetailMap(
                    modifier = Modifier.weight(1f),
                    mapEnabled = mapEnabled,
                    routeFailed = routeFailed,
                    onRetryRoute = onRetryRoute,
                    map = map,
                )

                if (locationStatus == LocationStatus.PermissionDenied ||
                    locationStatus == LocationStatus.ServicesDisabled
                ) {
                    LocationNoticeWidget(
                        locationStatus = locationStatus,
                        onOpenSettings = onOpenLocationSettings,
                    )
                }
            }
        }
    }
}

@Composable
private fun OrderDetailMap(
    modifier: Modifier,
    mapEnabled: Boolean,
    routeFailed: Boolean,
    onRetryRoute: () -> Unit,
    map: @Composable (Modifier) -> Unit,
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        if (mapEnabled) {
            map(Modifier.fillMaxSize())

            if (routeFailed) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(BtsLayout.medium),
                    color = MaterialTheme.colorScheme.surface,
                    shape = MaterialTheme.shapes.medium,
                    shadowElevation = 2.dp,
                ) {
                    Row(
                        modifier = Modifier.padding(start = BtsLayout.medium),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(Res.string.route_error),
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f, fill = false),
                        )

                        TextButton(onClick = onRetryRoute) {
                            Text(text = stringResource(Res.string.retry))
                        }
                    }
                }
            }
        } else {
            Text(
                text = stringResource(Res.string.map_key_missing),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun OrderDetailSheetContent(
    modifier: Modifier,
    order: Order,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(
                start = BtsLayout.large,
                end = BtsLayout.large,
                bottom = BtsLayout.large,
            ),
        verticalArrangement = Arrangement.spacedBy(BtsLayout.medium),
    ) {
        Text(
            text = stringResource(
                Res.string.distance_km,
                OrderDistanceFormatter.kilometers(order.distanceMeters),
            ),
            modifier = Modifier.align(Alignment.CenterHorizontally),
            style = MaterialTheme.typography.titleMedium,
        )

        HorizontalDivider()

        OrderStopsWidget(
            pickup = order.pickup,
            delivery = order.delivery,
        )
    }
}

@Preview(showBackground = true, widthDp = 375, heightDp = 730)
@Composable
private fun OrderDetailReadyWidgetPreview() {
    BtsTheme {
        OrderDetailReadyWidget(
            order = SampleDataProvider().provide().first(),
            mapEnabled = false,
            routeFailed = false,
            locationStatus = LocationStatus.WaitingForFix,
            onRetryRoute = {},
            onOpenLocationSettings = {},
            map = {},
        )
    }
}
