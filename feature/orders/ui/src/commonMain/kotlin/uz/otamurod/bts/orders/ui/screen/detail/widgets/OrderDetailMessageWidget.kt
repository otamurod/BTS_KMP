package uz.otamurod.bts.orders.ui.screen.detail.widgets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import uz.otamurod.bts.orders.resources.Res
import uz.otamurod.bts.orders.resources.back_to_orders
import uz.otamurod.bts.orders.resources.order_not_found

@Composable
internal fun OrderDetailMessageWidget(
    message: String,
    actionLabel: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(text = message)

        Spacer(modifier = Modifier.height(12.dp))

        Button(onClick = onAction) {
            Text(text = actionLabel)
        }
    }
}

@Preview(showBackground = true, widthDp = 375, heightDp = 730)
@Composable
private fun OrderDetailMessageWidgetPreview() {
    MaterialTheme {
        OrderDetailMessageWidget(
            message = stringResource(Res.string.order_not_found),
            actionLabel = stringResource(Res.string.back_to_orders),
            onAction = {},
        )
    }
}
