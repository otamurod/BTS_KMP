package uz.otamurod.bts.core.ui.map

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.LifecycleStartEffect
import uz.otamurod.bts.core.domain.model.Coordinates

/** Renders order stops, route geometry, and the current position in a native map view. */
@Composable
fun OrderMap(
    state: OrderMapState,
    modifier: Modifier = Modifier,
    onWaypointAdded: (Coordinates) -> Unit,
) {
    var active by remember { mutableStateOf(false) }

    LifecycleStartEffect(Unit) {
        active = true
        onStopOrDispose {
            active = false
        }
    }

    if (active) {
        NativeOrderMap(
            modifier = modifier,
            state = state,
            onWaypointAdded = onWaypointAdded,
        )
    }
}

@Composable
internal expect fun NativeOrderMap(
    state: OrderMapState,
    modifier: Modifier = Modifier,
    onWaypointAdded: (Coordinates) -> Unit,
)
