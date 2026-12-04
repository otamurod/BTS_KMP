package uz.otamurod.bts.orders.ui.screen.main.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import uz.otamurod.bts.core.domain.model.LocationStatus
import uz.otamurod.bts.core.ui.designsystem.BtsTheme
import uz.otamurod.bts.orders.resources.Res
import uz.otamurod.bts.orders.resources.location_denied
import uz.otamurod.bts.orders.resources.location_disabled
import uz.otamurod.bts.orders.resources.settings

@Composable
internal fun LocationNoticeWidget(
    locationStatus: LocationStatus,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline,
                shape = MaterialTheme.shapes.medium,
            )
            .padding(horizontal = 12.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(
                if (locationStatus == LocationStatus.PermissionDenied) {
                    Res.string.location_denied
                } else {
                    Res.string.location_disabled
                },
            ),
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.weight(1f),
        )

        TextButton(onClick = onOpenSettings) {
            Text(
                text = stringResource(Res.string.settings),
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 375)
@Composable
private fun LocationNoticeWidgetPreview() {
    BtsTheme {
        LocationNoticeWidget(
            locationStatus = LocationStatus.PermissionDenied,
            onOpenSettings = {},
        )
    }
}
