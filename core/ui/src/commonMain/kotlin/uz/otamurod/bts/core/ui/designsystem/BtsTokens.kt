package uz.otamurod.bts.core.ui.designsystem

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** Semantic map and field accents shared by the Compose and native renderers. */
object BtsColors {
    val route = Color(0xFF48AA50)
    val traveledRoute = Color(0xFFF1BC6D)
}

/** Reusable spacing, control sizes, and sheet shape. */
object BtsLayout {
    val extraSmall = 4.dp
    val small = 8.dp
    val medium = 12.dp
    val large = 16.dp
    val extraLarge = 24.dp

    val controlHeight = 48.dp
    val toolbarHeight = 56.dp
    val tabBarHeight = 64.dp
    val iconSize = 22.dp
    val stopMarkerSize = 20.dp
    val sheetShape = RoundedCornerShape(
        topStart = 14.dp,
        topEnd = 14.dp,
    )
}
