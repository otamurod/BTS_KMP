package uz.otamurod.bts.orders.ui.screen.create.widgets

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import uz.otamurod.bts.orders.resources.Res
import uz.otamurod.bts.orders.resources.new_order_title

@Composable
internal fun NewOrderToolbarWidget(
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(58.dp)
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = stringResource(Res.string.new_order_title),
            style = MaterialTheme.typography.titleLarge,
        )
    }
}

@Preview(showBackground = true, widthDp = 375)
@Composable
private fun NewOrderToolbarWidgetPreview() {
    MaterialTheme {
        NewOrderToolbarWidget()
    }
}
