package uz.otamurod.bts.core.ui.map

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import uz.otamurod.bts.core.domain.model.Coordinates

@Composable
internal actual fun NativeOrderMap(
    state: OrderMapState,
    icons: OrderMapIcons,
    modifier: Modifier,
    onStopMoved: ((OrderMapStop, Coordinates) -> Unit)?,
    onWaypointAdded: (Coordinates) -> Unit,
) {
    AndroidView(
        factory = { context ->
            AndroidOrderMapView(context, icons).apply {
                onStart()
            }
        },
        modifier = modifier,
        onRelease = { view ->
            view.releaseInput()
            view.onStop()
            view.destroy()
        },
        update = { view ->
            view.onWaypointAdded = onWaypointAdded
            view.onStopMoved = onStopMoved
            view.render(state)
        },
    )
}
