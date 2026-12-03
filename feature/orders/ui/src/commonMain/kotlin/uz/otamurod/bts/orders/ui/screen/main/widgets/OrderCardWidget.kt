package uz.otamurod.bts.orders.ui.screen.main.widgets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import uz.otamurod.bts.core.ui.designsystem.BtsLayout
import uz.otamurod.bts.core.ui.designsystem.BtsTheme
import uz.otamurod.bts.orders.domain.model.Order
import uz.otamurod.bts.orders.domain.sample.SampleDataProvider
import uz.otamurod.bts.orders.resources.Res
import uz.otamurod.bts.orders.resources.distance_km
import uz.otamurod.bts.orders.resources.ic_more
import uz.otamurod.bts.orders.resources.order_card_number
import uz.otamurod.bts.orders.ui.screen.widgets.OrderStopsWidget
import uz.otamurod.bts.orders.ui.utils.OrderDistanceFormatter

@Composable
internal fun OrderCardWidget(modifier: Modifier = Modifier, order: Order, onClick: () -> Unit) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Card(
        modifier = modifier.fillMaxWidth(),
        onClick = onClick,
        shape = MaterialTheme.shapes.small,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 88.dp)
                .padding(horizontal = BtsLayout.large),
            horizontalArrangement = Arrangement.spacedBy(BtsLayout.small),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(Res.string.distance_km, OrderDistanceFormatter.kilometers(order.distanceMeters)),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(Res.string.order_card_number, order.number),
                style = MaterialTheme.typography.bodySmall,
                color = muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Icon(
                modifier = Modifier.size(16.dp),
                painter = painterResource(Res.drawable.ic_more),
                contentDescription = null,
                tint = muted,
            )
        }
        HorizontalDivider(modifier = Modifier.padding(horizontal = BtsLayout.large))
        OrderStopsWidget(
            modifier = Modifier.padding(BtsLayout.large),
            pickup = order.pickup,
            delivery = order.delivery,
        )
    }
}

@Preview(showBackground = true, widthDp = 375)
@Composable
private fun OrderCardWidgetPreview() {
    BtsTheme {
        OrderCardWidget(order = SampleDataProvider().provide().first(), onClick = {})
    }
}
