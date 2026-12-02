package uz.otamurod.bts.orders.ui.screen.create

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import uz.otamurod.bts.orders.ui.screen.create.widgets.NewOrderPlaceholderWidget
import uz.otamurod.bts.orders.ui.screen.create.widgets.NewOrderToolbarWidget

@Suppress("ModifierRequired")
@Composable
fun NewOrderScreen() {
    NewOrderView()
}

@Composable
private fun NewOrderView() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
    ) {
        NewOrderToolbarWidget()

        NewOrderPlaceholderWidget(
            modifier = Modifier.weight(1f),
        )
    }
}

@Preview(showBackground = true, widthDp = 375, heightDp = 730)
@Composable
private fun NewOrderViewPreview() {
    MaterialTheme {
        NewOrderView()
    }
}
