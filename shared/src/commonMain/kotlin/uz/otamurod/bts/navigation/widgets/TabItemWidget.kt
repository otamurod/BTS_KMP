package uz.otamurod.bts.navigation.widgets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import uz.otamurod.bts.core.ui.designsystem.BtsLayout
import uz.otamurod.bts.core.ui.designsystem.BtsTheme
import uz.otamurod.bts.resources.Res
import uz.otamurod.bts.resources.ic_home
import uz.otamurod.bts.resources.tab_home

@Composable
internal fun TabItemWidget(
    modifier: Modifier = Modifier,
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    icon: DrawableResource,
) {
    val scheme = MaterialTheme.colorScheme
    val color = if (selected) scheme.primary else scheme.onSurfaceVariant

    Column(
        modifier = modifier
            .heightIn(min = BtsLayout.tabBarHeight)
            .selectable(
                selected = selected,
                role = Role.Tab,
                onClick = onClick,
            )
            .padding(
                horizontal = BtsLayout.small,
                vertical = BtsLayout.small,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(BtsLayout.iconSize),
        )

        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = BtsLayout.extraSmall),
        )
    }
}

@Preview(showBackground = true, widthDp = 180)
@Composable
private fun TabItemWidgetPreview() {
    BtsTheme {
        TabItemWidget(
            title = stringResource(Res.string.tab_home),
            selected = true,
            icon = Res.drawable.ic_home,
            onClick = {},
        )
    }
}
