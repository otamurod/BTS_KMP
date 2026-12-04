package uz.otamurod.bts.orders.ui.screen.main.widgets

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import uz.otamurod.bts.core.ui.designsystem.BtsTheme
import uz.otamurod.bts.orders.resources.Res
import uz.otamurod.bts.orders.resources.orders_empty

@Composable
internal fun CenterMessageWidget(
    message: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = message,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CenterMessageWidgetPreview() {
    BtsTheme {
        CenterMessageWidget(
            message = stringResource(Res.string.orders_empty),
        )
    }
}
