package uz.otamurod.bts.orders.ui.screen.main.widgets

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import uz.otamurod.bts.core.ui.designsystem.BtsLayout
import uz.otamurod.bts.core.ui.designsystem.BtsTextField
import uz.otamurod.bts.core.ui.designsystem.BtsTheme
import uz.otamurod.bts.core.ui.designsystem.BtsToolbar
import uz.otamurod.bts.orders.resources.Res
import uz.otamurod.bts.orders.resources.close_search
import uz.otamurod.bts.orders.resources.ic_close
import uz.otamurod.bts.orders.resources.ic_search
import uz.otamurod.bts.orders.resources.orders_search_hint
import uz.otamurod.bts.orders.resources.orders_title
import uz.otamurod.bts.orders.resources.search

@Composable
internal fun OrdersToolbarWidget(
    modifier: Modifier = Modifier,
    searchQuery: String,
    isSearchVisible: Boolean,
    onSearchClick: () -> Unit,
    onQueryChange: (String) -> Unit,
) {
    val focusManager = LocalFocusManager.current
    val requester = remember { FocusRequester() }
    var focusSearch by remember { mutableStateOf(false) }
    BtsToolbar(
        modifier = modifier,
        trailing = {
            IconButton(
                onClick = {
                    if (isSearchVisible) focusManager.clearFocus()
                    focusSearch = !isSearchVisible
                    onSearchClick()
                },
            ) {
                Icon(
                    modifier = Modifier.size(BtsLayout.iconSize),
                    painter = painterResource(if (isSearchVisible) Res.drawable.ic_close else Res.drawable.ic_search),
                    contentDescription = stringResource(
                        if (isSearchVisible) Res.string.close_search else Res.string.search,
                    ),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
    ) {
        if (isSearchVisible) {
            BtsTextField(
                modifier = Modifier.padding(vertical = BtsLayout.extraSmall).focusRequester(requester),
                value = searchQuery,
                onValueChange = onQueryChange,
                label = stringResource(Res.string.orders_search_hint),
                showLabel = false,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
            )
            if (focusSearch && !LocalInspectionMode.current) {
                LaunchedEffect(requester) {
                    requester.requestFocus()
                    focusSearch = false
                }
            }
        } else {
            Text(text = stringResource(Res.string.orders_title), style = MaterialTheme.typography.titleLarge)
        }
    }
}

@Preview(showBackground = true, widthDp = 375)
@Composable
private fun OrdersToolbarWidgetPreview() {
    BtsTheme {
        OrdersToolbarWidget(searchQuery = "F15002", isSearchVisible = true, onSearchClick = {}, onQueryChange = {})
    }
}
