package uz.otamurod.bts.orders.ui.screen.main.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import uz.otamurod.bts.orders.domain.model.Order
import uz.otamurod.bts.orders.domain.sample.SampleDataProvider
import uz.otamurod.bts.orders.resources.Res
import uz.otamurod.bts.orders.resources.distance_km
import uz.otamurod.bts.orders.resources.ic_more
import uz.otamurod.bts.orders.resources.more_options
import uz.otamurod.bts.orders.resources.order_card_number
import uz.otamurod.bts.orders.ui.utils.OrderDistanceFormatter

@Composable
internal fun OrderCardWidget(
    order: Order,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // TODO: Should be calculated between device and pickup locations as route distance after map integrated
                // Show the saved pickup-to-delivery distance in kilometers with two decimal places.
                Text(
                    text = stringResource(
                        Res.string.distance_km,
                        OrderDistanceFormatter.kilometers(order.distanceMeters),
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF252525),
                )

                Spacer(modifier = Modifier.weight(1f))

                Text(
                    text = stringResource(Res.string.order_card_number, order.number),
                    style = MaterialTheme.typography.bodySmall,
                    color = OrdersPalette.secondaryText,
                )

                Spacer(modifier = Modifier.width(12.dp))

                Icon(
                    painter = painterResource(Res.drawable.ic_more),
                    contentDescription = stringResource(Res.string.more_options),
                    tint = OrdersPalette.secondaryText,
                    modifier = Modifier.size(20.dp),
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            HorizontalDivider(color = Color(0xFFEDEDED))

            Spacer(modifier = Modifier.height(16.dp))

            Row {
                Column(
                    modifier = Modifier.width(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .border(
                                width = 2.dp,
                                color = Color(0xFFB8B8B8),
                                shape = CircleShape,
                            ),
                    )

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(56.dp)
                            .background(Color(0xFFD8D8D8)),
                    )

                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .background(
                                color = OrdersPalette.green,
                                shape = CircleShape,
                            ),
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    OrderStopTextWidget(stop = order.pickup)

                    OrderStopTextWidget(stop = order.delivery)
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 375)
@Composable
private fun OrderCardWidgetPreview() {
    MaterialTheme {
        OrderCardWidget(
            order = SampleDataProvider().provide().first(),
            onClick = {},
        )
    }
}
