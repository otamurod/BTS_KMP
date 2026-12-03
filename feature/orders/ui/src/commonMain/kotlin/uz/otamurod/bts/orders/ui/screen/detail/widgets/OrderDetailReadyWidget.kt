package uz.otamurod.bts.orders.ui.screen.detail.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import uz.otamurod.bts.core.domain.model.LocationStatus
import uz.otamurod.bts.orders.domain.model.Order
import uz.otamurod.bts.orders.domain.model.OrderStop
import uz.otamurod.bts.orders.domain.sample.SampleDataProvider
import uz.otamurod.bts.orders.resources.Res
import uz.otamurod.bts.orders.resources.delivery_address
import uz.otamurod.bts.orders.resources.distance_km
import uz.otamurod.bts.orders.resources.map_key_missing
import uz.otamurod.bts.orders.resources.pickup_address
import uz.otamurod.bts.orders.resources.retry
import uz.otamurod.bts.orders.resources.route_error
import uz.otamurod.bts.orders.ui.screen.main.widgets.LocationNoticeWidget
import uz.otamurod.bts.orders.ui.screen.main.widgets.OrdersPalette
import uz.otamurod.bts.orders.ui.utils.OrderDistanceFormatter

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
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(OrdersPalette.contentBackground),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center,
        ) {
            if (mapEnabled) {
                map(Modifier.fillMaxSize())

                if (routeFailed) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 12.dp),
                        color = Color.White,
                        shape = RoundedCornerShape(12.dp),
                        shadowElevation = 2.dp,
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(Res.string.route_error),
                                style = MaterialTheme.typography.bodySmall,
                            )

                            TextButton(onClick = onRetryRoute) {
                                Text(
                                    text = stringResource(Res.string.retry),
                                    color = OrdersPalette.green,
                                )
                            }
                        }
                    }
                }
            } else {
                Text(
                    text = stringResource(Res.string.map_key_missing),
                    color = OrdersPalette.secondaryText,
                )
            }
        }

        if (locationStatus == LocationStatus.PermissionDenied ||
            locationStatus == LocationStatus.ServicesDisabled
        ) {
            LocationNoticeWidget(
                locationStatus = locationStatus,
                onOpenSettings = onOpenLocationSettings,
            )
        }

        Surface(
            shape = RoundedCornerShape(
                topStart = 14.dp,
                topEnd = 14.dp,
            ),
            color = Color.White,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = stringResource(
                        Res.string.distance_km,
                        OrderDistanceFormatter.kilometers(order.distanceMeters),
                    ),
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    style = MaterialTheme.typography.titleMedium,
                )

                HorizontalDivider(color = Color(0xFFEDEDED))

                DetailStopRow(stop = order.pickup, isPickup = true)

                DetailStopRow(stop = order.delivery, isPickup = false)
            }
        }
    }
}

@Composable
private fun DetailStopRow(
    stop: OrderStop,
    isPickup: Boolean,
    modifier: Modifier = Modifier,
) {
    val labelRes = if (isPickup) {
        Res.string.pickup_address
    } else {
        Res.string.delivery_address
    }
    val label = stringResource(resource = labelRes)

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        val markerColor = if (isPickup) {
            OrdersPalette.secondaryText
        } else {
            OrdersPalette.green
        }

        Box(
            modifier = Modifier
                .padding(top = 3.dp)
                .size(14.dp)
                .border(2.dp, markerColor, CircleShape)
                .semantics {
                    contentDescription = label
                },
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(4.dp)
                    .background(
                        color = OrdersPalette.green,
                        shape = CircleShape,
                    ),
            )
        }

        Column {
            Text(
                text = stop.street,
                style = MaterialTheme.typography.bodyMedium,
            )

            Text(
                text = stop.locality,
                style = MaterialTheme.typography.bodySmall,
                color = OrdersPalette.secondaryText,
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 375, heightDp = 730)
@Composable
private fun OrderDetailReadyWidgetPreview() {
    MaterialTheme {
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
