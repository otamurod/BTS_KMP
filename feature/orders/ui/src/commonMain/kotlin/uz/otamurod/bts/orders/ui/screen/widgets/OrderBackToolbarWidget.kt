package uz.otamurod.bts.orders.ui.screen.widgets

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import uz.otamurod.bts.core.ui.designsystem.BtsLayout
import uz.otamurod.bts.core.ui.designsystem.BtsTheme
import uz.otamurod.bts.core.ui.designsystem.BtsToolbar
import uz.otamurod.bts.orders.resources.Res
import uz.otamurod.bts.orders.resources.back_to_orders
import uz.otamurod.bts.orders.resources.create_order_title
import uz.otamurod.bts.orders.resources.ic_back

@Composable
internal fun OrderBackToolbarWidget(
    modifier: Modifier = Modifier,
    title: String,
    onBack: () -> Unit,
) {
    BtsToolbar(
        modifier = modifier,
        leading = {
            IconButton(onClick = onBack) {
                Icon(
                    modifier = Modifier.size(BtsLayout.iconSize),
                    painter = painterResource(Res.drawable.ic_back),
                    contentDescription = stringResource(Res.string.back_to_orders),
                )
            }
        },
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Preview(showBackground = true, widthDp = 375)
@Composable
private fun OrderBackToolbarWidgetPreview() {
    BtsTheme {
        OrderBackToolbarWidget(
            title = stringResource(Res.string.create_order_title),
            onBack = {},
        )
    }
}
