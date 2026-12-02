package uz.otamurod.bts.orders.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import uz.otamurod.bts.orders.domain.sample.SampleDataProvider
import uz.otamurod.bts.orders.resources.Res
import uz.otamurod.bts.orders.resources.order_number
import uz.otamurod.bts.orders.resources.orders_error
import uz.otamurod.bts.orders.resources.orders_title
import uz.otamurod.bts.orders.ui.model.OrdersState

@Composable
fun OrdersScreen(
    viewModel: OrdersViewModel = koinViewModel(),
) {
    OrdersView(
        state = viewModel.state,
    )
}

@Composable
private fun OrdersView(
    state: OrdersState,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(resource = Res.string.orders_title),
            style = MaterialTheme.typography.titleLarge,
        )

        when (state) {
            OrdersState.Loading -> CircularProgressIndicator()
            OrdersState.Failed -> Text(
                text = stringResource(resource = Res.string.orders_error),
            )

            is OrdersState.Ready -> LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(state.orders, key = { it.id }) { order ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = stringResource(Res.string.order_number, order.number),
                            )

                            Text(
                                text = order.pickup.street,
                            )

                            Text(
                                text = order.pickup.locality,
                            )

                            HorizontalDivider()

                            Text(
                                text = order.delivery.street,
                            )

                            Text(
                                text = order.delivery.locality,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun OrdersViewPreview() {
    OrdersView(
        state = OrdersState.Ready(
            orders = SampleDataProvider().provide(),
        ),
    )
}
