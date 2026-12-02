package uz.otamurod.bts.orders.ui.screen.create.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import org.jetbrains.compose.resources.stringResource
import uz.otamurod.bts.orders.resources.Res
import uz.otamurod.bts.orders.resources.new_order_pending

@Composable
internal fun NewOrderPlaceholderWidget(
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFE9EDEB)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(Res.string.new_order_pending),
            color = Color(0xFF777777),
        )
    }
}

@Preview(showBackground = true, widthDp = 375, heightDp = 600)
@Composable
private fun NewOrderPlaceholderWidgetPreview() {
    MaterialTheme {
        NewOrderPlaceholderWidget()
    }
}
