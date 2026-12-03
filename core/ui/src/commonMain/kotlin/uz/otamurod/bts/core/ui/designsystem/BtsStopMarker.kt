package uz.otamurod.bts.core.ui.designsystem

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import org.jetbrains.compose.resources.painterResource
import uz.otamurod.bts.core.ui.map.OrderMapStop
import uz.otamurod.bts.core.ui.resources.Res
import uz.otamurod.bts.core.ui.resources.map_marker_delivery
import uz.otamurod.bts.core.ui.resources.map_marker_pickup

/** Renders the same stop icon used on the native map. */
@Composable
fun BtsStopMarker(
    modifier: Modifier = Modifier,
    stop: OrderMapStop,
    contentDescription: String? = null,
) {
    val icon = when (stop) {
        OrderMapStop.PICKUP -> Res.drawable.map_marker_pickup
        OrderMapStop.DELIVERY -> Res.drawable.map_marker_delivery
    }

    Icon(
        modifier = modifier.size(BtsLayout.stopMarkerSize),
        painter = painterResource(icon),
        tint = Color.Unspecified,
        contentDescription = contentDescription,
    )
}

@Preview(showBackground = true)
@Composable
private fun BtsStopMarkerPreview() {
    BtsTheme {
        Row {
            BtsStopMarker(stop = OrderMapStop.PICKUP)

            BtsStopMarker(stop = OrderMapStop.DELIVERY)
        }
    }
}
