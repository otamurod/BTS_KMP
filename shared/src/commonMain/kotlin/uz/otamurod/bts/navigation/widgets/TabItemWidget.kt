package uz.otamurod.bts.navigation.widgets

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import uz.otamurod.bts.resources.Res
import uz.otamurod.bts.resources.ic_home
import uz.otamurod.bts.resources.tab_home

@Composable
internal fun TabItemWidget(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    icon: DrawableResource,
    modifier: Modifier = Modifier,
) {
    val color = if (selected) Color(0xFF149D73) else Color(0xFF9A9A9A)

    Column(
        modifier = modifier
            .height(74.dp)
            .clickable(onClick = onClick)
            .padding(top = 11.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = title,
            tint = color,
            modifier = Modifier.size(24.dp),
        )

        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Preview(showBackground = true, widthDp = 180)
@Composable
private fun TabItemWidgetPreview() {
    MaterialTheme {
        TabItemWidget(
            title = stringResource(Res.string.tab_home),
            selected = true,
            icon = Res.drawable.ic_home,
            onClick = {},
        )
    }
}
