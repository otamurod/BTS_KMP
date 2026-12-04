package uz.otamurod.bts.core.ui.designsystem

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.Font
import uz.otamurod.bts.core.ui.resources.Res
import uz.otamurod.bts.core.ui.resources.montserrat_medium
import uz.otamurod.bts.core.ui.resources.montserrat_regular
import uz.otamurod.bts.core.ui.resources.montserrat_semibold

/** Applies the same palette, type scale, and shapes to Android and iOS. */
@Composable
fun BtsTheme(
    content: @Composable () -> Unit,
) {
    val regular = Font(Res.font.montserrat_regular, FontWeight.Normal)
    val medium = Font(Res.font.montserrat_medium, FontWeight.Medium)
    val semibold = Font(Res.font.montserrat_semibold, FontWeight.SemiBold)

    val typography = remember(regular, medium, semibold) {
        val family = FontFamily(regular, medium, semibold)
        val base = TextStyle(fontFamily = family)

        Typography(
            titleLarge = base.copy(fontSize = 20.sp, lineHeight = 26.sp, fontWeight = FontWeight.Medium),
            titleMedium = base.copy(fontSize = 17.sp, lineHeight = 24.sp, fontWeight = FontWeight.Medium),
            bodyLarge = base.copy(fontSize = 16.sp, lineHeight = 23.sp),
            bodyMedium = base.copy(fontSize = 15.sp, lineHeight = 21.sp),
            bodySmall = base.copy(fontSize = 13.sp, lineHeight = 18.sp),
            labelLarge = base.copy(fontSize = 15.sp, lineHeight = 21.sp, fontWeight = FontWeight.SemiBold),
            labelMedium = base.copy(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium),
            labelSmall = base.copy(fontSize = 11.sp, lineHeight = 15.sp, fontWeight = FontWeight.Medium),
        )
    }

    MaterialTheme(
        colorScheme = palette,
        typography = typography,
        shapes = shapes,
        content = content,
    )
}

private val palette = lightColorScheme(
    primary = Color(0xFF2F7D35),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE7F3E7),
    onPrimaryContainer = Color(0xFF205727),
    secondary = Color(0xFF426542),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF0F4ED),
    onSecondaryContainer = Color(0xFF263D29),
    background = Color(0xFFF5F5F5),
    onBackground = Color(0xFF1C2220),
    surface = Color.White,
    onSurface = Color(0xFF1C2220),
    surfaceVariant = Color(0xFFF0F2EF),
    onSurfaceVariant = Color(0xFF616963),
    surfaceTint = Color.Transparent,
    outline = Color(0xFF66746A),
    outlineVariant = Color(0xFFE4E7E3),
    error = Color(0xFFB3261E),
)

private val shapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
)
