package uz.otamurod.bts.orders.ui.screen.main.widgets

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import uz.otamurod.bts.orders.domain.model.OrderStop
import uz.otamurod.bts.orders.domain.sample.SampleDataProvider

@Composable
internal fun OrderStopTextWidget(
    stop: OrderStop,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = stop.street,
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF2A2A2A),
            maxLines = 1,
        )

        Text(
            text = stop.locality,
            style = MaterialTheme.typography.bodySmall,
            color = OrdersPalette.secondaryText,
            maxLines = 1,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun OrderStopTextWidgetPreview() {
    MaterialTheme {
        OrderStopTextWidget(
            stop = SampleDataProvider().provide().first().pickup,
        )
    }
}
