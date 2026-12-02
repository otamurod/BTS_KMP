package uz.otamurod.bts.orders.ui.screen.main.widgets

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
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
import uz.otamurod.bts.orders.resources.Res
import uz.otamurod.bts.orders.resources.close_search
import uz.otamurod.bts.orders.resources.ic_close
import uz.otamurod.bts.orders.resources.ic_search
import uz.otamurod.bts.orders.resources.orders_search_hint
import uz.otamurod.bts.orders.resources.orders_title
import uz.otamurod.bts.orders.resources.search

@Composable
internal fun OrdersToolbarWidget(
    searchQuery: String,
    isSearchVisible: Boolean,
    onSearchClick: () -> Unit,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(58.dp)
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (isSearchVisible) {
            BasicTextField(
                value = searchQuery,
                onValueChange = onQueryChange,
                modifier = Modifier.weight(1f),
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color(0xFF252525)),
                decorationBox = { innerTextField ->
                    Box {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = stringResource(Res.string.orders_search_hint),
                                color = OrdersPalette.secondaryText,
                            )
                        }

                        innerTextField()
                    }
                },
            )
        } else {
            Text(
                text = stringResource(Res.string.orders_title),
                style = MaterialTheme.typography.titleLarge,
                color = Color(0xFF222222),
                modifier = Modifier.weight(1f),
            )
        }

        Box(
            modifier = Modifier
                .size(42.dp)
                .clickable(onClick = onSearchClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(
                    if (isSearchVisible) {
                        Res.drawable.ic_close
                    } else {
                        Res.drawable.ic_search
                    },
                ),
                contentDescription = stringResource(
                    if (isSearchVisible) {
                        Res.string.close_search
                    } else {
                        Res.string.search
                    },
                ),
                tint = Color(0xFF222222),
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 375)
@Composable
private fun OrdersToolbarWidgetPreview() {
    MaterialTheme {
        OrdersToolbarWidget(
            searchQuery = "",
            isSearchVisible = false,
            onSearchClick = {},
            onQueryChange = {},
        )
    }
}

@Preview(showBackground = true, widthDp = 375)
@Composable
private fun OrdersToolbarWidgetSearchPreview() {
    MaterialTheme {
        OrdersToolbarWidget(
            searchQuery = "123",
            isSearchVisible = true,
            onSearchClick = {},
            onQueryChange = {},
        )
    }
}
