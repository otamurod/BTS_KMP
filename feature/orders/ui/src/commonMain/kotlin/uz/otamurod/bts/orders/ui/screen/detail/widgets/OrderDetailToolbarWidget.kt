package uz.otamurod.bts.orders.ui.screen.detail.widgets

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import uz.otamurod.bts.orders.domain.sample.SampleDataProvider
import uz.otamurod.bts.orders.resources.Res
import uz.otamurod.bts.orders.resources.back_to_orders
import uz.otamurod.bts.orders.resources.ic_back
import uz.otamurod.bts.orders.resources.order_number
import uz.otamurod.bts.orders.ui.model.OrderDetailState

@Composable
internal fun OrderDetailToolbarWidget(
    state: OrderDetailState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(58.dp)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            Icon(
                painter = painterResource(Res.drawable.ic_back),
                contentDescription = stringResource(Res.string.back_to_orders),
                tint = Color(0xFF222222),
            )
        }

        if (state is OrderDetailState.Ready) {
            Text(
                text = stringResource(Res.string.order_number, state.order.number),
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 375)
@Composable
private fun OrderDetailToolbarWidgetPreview() {
    MaterialTheme {
        OrderDetailToolbarWidget(
            state = OrderDetailState.Ready(
                order = SampleDataProvider().provide().first(),
            ),
            onBack = {},
        )
    }
}
