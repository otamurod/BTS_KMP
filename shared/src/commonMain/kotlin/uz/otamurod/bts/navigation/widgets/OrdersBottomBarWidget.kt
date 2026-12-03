package uz.otamurod.bts.navigation.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import org.jetbrains.compose.resources.stringResource
import uz.otamurod.bts.core.ui.designsystem.BtsTheme
import uz.otamurod.bts.resources.Res
import uz.otamurod.bts.resources.ic_add
import uz.otamurod.bts.resources.ic_home
import uz.otamurod.bts.resources.tab_home
import uz.otamurod.bts.resources.tab_new_order

@Composable
internal fun OrdersBottomBarWidget(
    modifier: Modifier = Modifier,
    homeSelected: Boolean,
    onSelectHome: () -> Unit,
    onSelectNew: () -> Unit,
) {
    Column(
        modifier = modifier.background(MaterialTheme.colorScheme.surface),
    ) {
        HorizontalDivider()

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .selectableGroup(),
        ) {
            TabItemWidget(
                modifier = Modifier.weight(1f),
                title = stringResource(Res.string.tab_home),
                selected = homeSelected,
                onClick = onSelectHome,
                icon = Res.drawable.ic_home,
            )

            TabItemWidget(
                modifier = Modifier.weight(1f),
                title = stringResource(Res.string.tab_new_order),
                selected = !homeSelected,
                onClick = onSelectNew,
                icon = Res.drawable.ic_add,
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 375)
@Composable
private fun OrdersBottomBarWidgetPreview() {
    BtsTheme {
        OrdersBottomBarWidget(
            homeSelected = true,
            onSelectHome = {},
            onSelectNew = {},
        )
    }
}
