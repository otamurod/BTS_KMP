package uz.otamurod.bts.orders.ui.screen.widgets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import uz.otamurod.bts.core.ui.designsystem.BtsLayout
import uz.otamurod.bts.core.ui.designsystem.BtsStopMarker
import uz.otamurod.bts.core.ui.designsystem.BtsTheme
import uz.otamurod.bts.core.ui.map.OrderMapStop
import uz.otamurod.bts.orders.domain.model.OrderStop
import uz.otamurod.bts.orders.domain.sample.SampleDataProvider
import uz.otamurod.bts.orders.resources.Res
import uz.otamurod.bts.orders.resources.delivery_address
import uz.otamurod.bts.orders.resources.pickup_address

@Composable
internal fun OrderStopsWidget(
    modifier: Modifier = Modifier,
    pickup: OrderStop,
    delivery: OrderStop,
) {
    val connector = MaterialTheme.colorScheme.outline

    Column(
        modifier = modifier.fillMaxWidth(),
    ) {
        OrderStopRow(
            modifier = Modifier
                .drawBehind {
                    val center = BtsLayout.stopMarkerSize.toPx() / 2
                    val x = if (layoutDirection == LayoutDirection.Ltr) center else size.width - center

                    // The measured row height includes wrapped text and the gap to the next marker.
                    drawLine(
                        color = connector,
                        start = Offset(x, BtsLayout.stopMarkerSize.toPx() - 1.dp.toPx()),
                        end = Offset(x, size.height + 3.dp.toPx()),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(2.dp.toPx(), 3.dp.toPx())),
                    )
                }
                .padding(bottom = BtsLayout.medium),
            stop = pickup,
            marker = OrderMapStop.PICKUP,
        )

        OrderStopRow(
            modifier = Modifier,
            stop = delivery,
            marker = OrderMapStop.DELIVERY,
        )
    }
}

@Composable
private fun OrderStopRow(
    modifier: Modifier,
    stop: OrderStop,
    marker: OrderMapStop,
) {
    val label = when (marker) {
        OrderMapStop.PICKUP -> Res.string.pickup_address
        OrderMapStop.DELIVERY -> Res.string.delivery_address
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(BtsLayout.medium),
    ) {
        BtsStopMarker(
            stop = marker,
            contentDescription = stringResource(label),
        )

        Column(
            modifier = Modifier.weight(1f),
        ) {
            Text(
                text = stop.street,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            if (stop.locality.isNotBlank()) {
                Text(
                    text = stop.locality,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 375)
@Composable
private fun OrderStopsWidgetPreview() {
    val order = SampleDataProvider().provide().first()

    BtsTheme {
        OrderStopsWidget(
            pickup = order.pickup,
            delivery = order.delivery,
        )
    }
}
