package uz.otamurod.bts.orders.ui.screen.create.widgets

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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import uz.otamurod.bts.orders.resources.Res
import uz.otamurod.bts.orders.resources.back_to_orders
import uz.otamurod.bts.orders.resources.create_order_title
import uz.otamurod.bts.orders.resources.ic_back

@Composable
internal fun NewOrderToolbarWidget(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(58.dp)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            Icon(
                painter = painterResource(resource = Res.drawable.ic_back),
                contentDescription = stringResource(Res.string.back_to_orders),
            )
        }

        Text(
            text = stringResource(Res.string.create_order_title),
            style = MaterialTheme.typography.titleLarge,
        )
    }
}

@Preview(showBackground = true, widthDp = 375)
@Composable
private fun NewOrderToolbarWidgetPreview() {
    MaterialTheme {
        NewOrderToolbarWidget(
            onBack = {},
        )
    }
}
