package uz.otamurod.bts.orders.ui.screen.detail.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import uz.otamurod.bts.orders.domain.model.Order
import uz.otamurod.bts.orders.domain.sample.SampleDataProvider
import uz.otamurod.bts.orders.resources.Res
import uz.otamurod.bts.orders.resources.distance_km
import uz.otamurod.bts.orders.resources.map_pending
import uz.otamurod.bts.orders.ui.utils.OrderDistanceFormatter

@Composable
internal fun OrderDetailReadyWidget(
    order: Order,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color(0xFFE9EDEB)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(Res.string.map_pending),
                color = Color(0xFF777777),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(
                    Res.string.distance_km,
                    OrderDistanceFormatter.kilometers(order.distanceMeters),
                ),
                style = MaterialTheme.typography.titleMedium,
            )

            Text(
                text = order.pickup.street,
                style = MaterialTheme.typography.bodyLarge,
            )

            Text(
                text = order.pickup.locality,
                color = Color.Gray,
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = order.delivery.street,
                style = MaterialTheme.typography.bodyLarge,
            )

            Text(
                text = order.delivery.locality,
                color = Color.Gray,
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
        )
    }
}
