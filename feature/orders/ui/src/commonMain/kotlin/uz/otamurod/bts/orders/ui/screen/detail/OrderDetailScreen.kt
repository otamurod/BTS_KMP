package uz.otamurod.bts.orders.ui.screen.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import uz.otamurod.bts.orders.domain.sample.SampleDataProvider
import uz.otamurod.bts.orders.resources.Res
import uz.otamurod.bts.orders.resources.back_to_orders
import uz.otamurod.bts.orders.resources.order_not_found
import uz.otamurod.bts.orders.resources.orders_error
import uz.otamurod.bts.orders.resources.retry
import uz.otamurod.bts.orders.ui.model.OrderDetailState
import uz.otamurod.bts.orders.ui.screen.detail.widgets.OrderDetailMessageWidget
import uz.otamurod.bts.orders.ui.screen.detail.widgets.OrderDetailReadyWidget
import uz.otamurod.bts.orders.ui.screen.detail.widgets.OrderDetailToolbarWidget

@Composable
fun OrderDetailScreen(
    orderId: String,
    onBack: () -> Unit,
    viewModel: OrderDetailViewModel = koinViewModel(),
) {
    LaunchedEffect(orderId) {
        viewModel.observe(orderId)
    }

    OrderDetailView(
        state = viewModel.state,
        actions = OrderDetailActions(
            onBack = onBack,
            onRetry = viewModel::retry,
        ),
    )
}

@Composable
private fun OrderDetailView(
    state: OrderDetailState,
    actions: OrderDetailActions,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
    ) {
        OrderDetailToolbarWidget(
            state = state,
            onBack = actions.onBack,
        )

        when (state) {
            OrderDetailState.Loading -> Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }

            OrderDetailState.Missing -> OrderDetailMessageWidget(
                message = stringResource(Res.string.order_not_found),
                actionLabel = stringResource(Res.string.back_to_orders),
                onAction = actions.onBack,
            )

            OrderDetailState.Failed -> OrderDetailMessageWidget(
                message = stringResource(Res.string.orders_error),
                actionLabel = stringResource(Res.string.retry),
                onAction = actions.onRetry,
            )

            is OrderDetailState.Ready -> OrderDetailReadyWidget(order = state.order)
        }
    }
}

private class OrderDetailActions(
    val onBack: () -> Unit,
    val onRetry: () -> Unit,
)

@Preview(showBackground = true, widthDp = 375, heightDp = 812)
@Composable
private fun OrderDetailViewPreview() {
    MaterialTheme {
        OrderDetailView(
            state = OrderDetailState.Ready(
                SampleDataProvider().provide().first(),
            ),
            actions = OrderDetailActions(
                onBack = {},
                onRetry = {},
            ),
        )
    }
}
