package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ShiftLogThemeTokens
import com.example.ui.theme.SurfaceWhite

/**
 * SHIFTLOG Unified Custom Icon System.
 *
 * Every icon is crafted on a strict 24x24 geometric grid with uniform 1.85dp rounded strokes,
 * StrokeCap.Round, StrokeJoin.Round, and harmonious active/inactive states so no unrelated
 * third-party icon styles are mixed across screens.
 */
object ShiftLogIcons {

    private const val STROKE = 1.85f
    private val ink = SolidColor(Color.Black)

    private fun buildIcon(
        name: String,
        block: ImageVector.Builder.() -> Unit,
    ): ImageVector = ImageVector.Builder(
        name = "ShiftLog.$name",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply(block).build()

    // --- 1. NAVIGATION ICONS (Outlined Inactive + Filled/Accented Active) ---

    val Home: ImageVector by lazy {
        buildIcon("Home") {
            path(stroke = ink, strokeLineWidth = STROKE, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(3.5f, 10.5f)
                lineTo(12f, 3.8f)
                lineTo(20.5f, 10.5f)
                moveTo(5.5f, 9.2f)
                verticalLineTo(19f)
                curveTo(5.5f, 19.8f, 6.2f, 20.5f, 7f, 20.5f)
                horizontalLineTo(17f)
                curveTo(17.8f, 20.5f, 18.5f, 19.8f, 18.5f, 19f)
                verticalLineTo(9.2f)
                moveTo(9.8f, 20.5f)
                verticalLineTo(14.8f)
                curveTo(9.8f, 14.1f, 10.4f, 13.5f, 11.1f, 13.5f)
                horizontalLineTo(12.9f)
                curveTo(13.6f, 13.5f, 14.2f, 14.1f, 14.2f, 14.8f)
                verticalLineTo(20.5f)
            }
        }
    }

    val HomeActive: ImageVector by lazy {
        buildIcon("HomeActive") {
            path(fill = ink, stroke = ink, strokeLineWidth = 1.2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 3.6f)
                lineTo(4.2f, 9.8f)
                verticalLineTo(19f)
                curveTo(4.2f, 19.9f, 4.9f, 20.6f, 5.8f, 20.6f)
                horizontalLineTo(9.6f)
                verticalLineTo(14.8f)
                curveTo(9.6f, 13.9f, 10.3f, 13.2f, 11.2f, 13.2f)
                horizontalLineTo(12.8f)
                curveTo(13.7f, 13.2f, 14.4f, 13.9f, 14.4f, 14.8f)
                verticalLineTo(20.6f)
                horizontalLineTo(18.2f)
                curveTo(19.1f, 20.6f, 19.8f, 19.9f, 19.8f, 19f)
                verticalLineTo(9.8f)
                close()
            }
        }
    }

    val WorkRecords: ImageVector by lazy {
        buildIcon("WorkRecords") {
            path(stroke = ink, strokeLineWidth = STROKE, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(6f, 3.8f)
                horizontalLineTo(18f)
                curveTo(19.1f, 3.8f, 20f, 4.7f, 20f, 5.8f)
                verticalLineTo(18.2f)
                curveTo(20f, 19.3f, 19.1f, 20.2f, 18f, 20.2f)
                horizontalLineTo(6f)
                curveTo(4.9f, 20.2f, 4f, 19.3f, 4f, 18.2f)
                verticalLineTo(5.8f)
                curveTo(4f, 4.7f, 4.9f, 3.8f, 6f, 3.8f)
                close()
                moveTo(8f, 8.6f)
                horizontalLineTo(16f)
                moveTo(8f, 12.2f)
                horizontalLineTo(16f)
                moveTo(8f, 15.8f)
                horizontalLineTo(12.8f)
            }
        }
    }

    val WorkRecordsActive: ImageVector by lazy {
        buildIcon("WorkRecordsActive") {
            path(fill = ink, fillAlpha = 0.22f) {
                moveTo(6f, 3.8f)
                horizontalLineTo(18f)
                curveTo(19.1f, 3.8f, 20f, 4.7f, 20f, 5.8f)
                verticalLineTo(18.2f)
                curveTo(20f, 19.3f, 19.1f, 20.2f, 18f, 20.2f)
                horizontalLineTo(6f)
                curveTo(4.9f, 20.2f, 4f, 19.3f, 4f, 18.2f)
                verticalLineTo(5.8f)
                curveTo(4f, 4.7f, 4.9f, 3.8f, 6f, 3.8f)
                close()
            }
            path(stroke = ink, strokeLineWidth = 2.0f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(6f, 3.8f)
                horizontalLineTo(18f)
                curveTo(19.1f, 3.8f, 20f, 4.7f, 20f, 5.8f)
                verticalLineTo(18.2f)
                curveTo(20f, 19.3f, 19.1f, 20.2f, 18f, 20.2f)
                horizontalLineTo(6f)
                curveTo(4.9f, 20.2f, 4f, 19.3f, 4f, 18.2f)
                verticalLineTo(5.8f)
                curveTo(4f, 4.7f, 4.9f, 3.8f, 6f, 3.8f)
                close()
                moveTo(8f, 8.6f)
                horizontalLineTo(16f)
                moveTo(8f, 12.2f)
                horizontalLineTo(16f)
                moveTo(8f, 15.8f)
                horizontalLineTo(12.8f)
            }
        }
    }

    val Calendar: ImageVector by lazy {
        buildIcon("Calendar") {
            path(stroke = ink, strokeLineWidth = STROKE, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(5.5f, 5.2f)
                horizontalLineTo(18.5f)
                curveTo(19.6f, 5.2f, 20.5f, 6.1f, 20.5f, 7.2f)
                verticalLineTo(18.5f)
                curveTo(20.5f, 19.6f, 19.6f, 20.5f, 18.5f, 20.5f)
                horizontalLineTo(5.5f)
                curveTo(4.4f, 20.5f, 3.5f, 19.6f, 3.5f, 18.5f)
                verticalLineTo(7.2f)
                curveTo(3.5f, 6.1f, 4.4f, 5.2f, 5.5f, 5.2f)
                close()
                moveTo(8f, 3.2f)
                verticalLineTo(6.6f)
                moveTo(16f, 3.2f)
                verticalLineTo(6.6f)
                moveTo(3.5f, 10f)
                horizontalLineTo(20.5f)
                moveTo(8.5f, 14.2f)
                horizontalLineTo(9.5f)
                moveTo(12f, 14.2f)
                horizontalLineTo(13f)
                moveTo(15.5f, 14.2f)
                horizontalLineTo(16.5f)
            }
        }
    }

    val CalendarActive: ImageVector by lazy {
        buildIcon("CalendarActive") {
            path(fill = ink, fillAlpha = 0.22f) {
                moveTo(3.5f, 10f)
                horizontalLineTo(20.5f)
                verticalLineTo(18.5f)
                curveTo(20.5f, 19.6f, 19.6f, 20.5f, 18.5f, 20.5f)
                horizontalLineTo(5.5f)
                curveTo(4.4f, 20.5f, 3.5f, 19.6f, 3.5f, 18.5f)
                close()
            }
            path(stroke = ink, strokeLineWidth = 2.0f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(5.5f, 5.2f)
                horizontalLineTo(18.5f)
                curveTo(19.6f, 5.2f, 20.5f, 6.1f, 20.5f, 7.2f)
                verticalLineTo(18.5f)
                curveTo(20.5f, 19.6f, 19.6f, 20.5f, 18.5f, 20.5f)
                horizontalLineTo(5.5f)
                curveTo(4.4f, 20.5f, 3.5f, 19.6f, 3.5f, 18.5f)
                verticalLineTo(7.2f)
                curveTo(3.5f, 6.1f, 4.4f, 5.2f, 5.5f, 5.2f)
                close()
                moveTo(8f, 3.2f)
                verticalLineTo(6.6f)
                moveTo(16f, 3.2f)
                verticalLineTo(6.6f)
                moveTo(3.5f, 10f)
                horizontalLineTo(20.5f)
                moveTo(8.5f, 14.5f)
                horizontalLineTo(11f)
                moveTo(14.5f, 14.5f)
                horizontalLineTo(16f)
            }
        }
    }

    val Reports: ImageVector by lazy {
        buildIcon("Reports") {
            path(stroke = ink, strokeLineWidth = STROKE, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(4f, 19.5f)
                horizontalLineTo(20f)
                moveTo(6.8f, 19.5f)
                verticalLineTo(13.2f)
                moveTo(12f, 19.5f)
                verticalLineTo(7.2f)
                moveTo(17.2f, 19.5f)
                verticalLineTo(10.5f)
                moveTo(6.8f, 9.6f)
                lineTo(12f, 4.8f)
                lineTo(17.2f, 7.6f)
            }
        }
    }

    val ReportsActive: ImageVector by lazy {
        buildIcon("ReportsActive") {
            path(fill = ink, fillAlpha = 0.24f) {
                moveTo(5.4f, 13f)
                horizontalLineTo(8.2f)
                verticalLineTo(19.5f)
                horizontalLineTo(5.4f)
                close()
                moveTo(10.6f, 7f)
                horizontalLineTo(13.4f)
                verticalLineTo(19.5f)
                horizontalLineTo(10.6f)
                close()
                moveTo(15.8f, 10.2f)
                horizontalLineTo(18.6f)
                verticalLineTo(19.5f)
                horizontalLineTo(15.8f)
                close()
            }
            path(stroke = ink, strokeLineWidth = 2.0f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(4f, 19.5f)
                horizontalLineTo(20f)
                moveTo(6.8f, 19.5f)
                verticalLineTo(13f)
                moveTo(12f, 19.5f)
                verticalLineTo(7f)
                moveTo(17.2f, 19.5f)
                verticalLineTo(10.2f)
                moveTo(6.8f, 9.5f)
                lineTo(12f, 4.6f)
                lineTo(17.2f, 7.4f)
            }
        }
    }

    val Settings: ImageVector by lazy {
        buildIcon("Settings") {
            path(stroke = ink, strokeLineWidth = STROKE, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 8.8f)
                curveTo(10.2f, 8.8f, 8.8f, 10.2f, 8.8f, 12f)
                curveTo(8.8f, 13.8f, 10.2f, 15.2f, 12f, 15.2f)
                curveTo(13.8f, 15.2f, 15.2f, 13.8f, 15.2f, 12f)
                curveTo(15.2f, 10.2f, 13.8f, 8.8f, 12f, 8.8f)
                close()
                moveTo(12f, 3.6f)
                verticalLineTo(5.8f)
                moveTo(12f, 18.2f)
                verticalLineTo(20.4f)
                moveTo(3.6f, 12f)
                horizontalLineTo(5.8f)
                moveTo(18.2f, 12f)
                horizontalLineTo(20.4f)
                moveTo(6.1f, 6.1f)
                lineTo(7.6f, 7.6f)
                moveTo(16.4f, 16.4f)
                lineTo(17.9f, 17.9f)
                moveTo(17.9f, 6.1f)
                lineTo(16.4f, 7.6f)
                moveTo(7.6f, 16.4f)
                lineTo(6.1f, 17.9f)
            }
        }
    }

    val SettingsActive: ImageVector by lazy {
        buildIcon("SettingsActive") {
            path(fill = ink, fillAlpha = 0.25f) {
                moveTo(12f, 8.6f)
                curveTo(10.1f, 8.6f, 8.6f, 10.1f, 8.6f, 12f)
                curveTo(8.6f, 13.9f, 10.1f, 15.4f, 12f, 15.4f)
                curveTo(13.9f, 15.4f, 15.4f, 13.9f, 15.4f, 12f)
                curveTo(15.4f, 10.1f, 13.9f, 8.6f, 12f, 8.6f)
                close()
            }
            path(stroke = ink, strokeLineWidth = 2.0f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 8.6f)
                curveTo(10.1f, 8.6f, 8.6f, 10.1f, 8.6f, 12f)
                curveTo(8.6f, 13.9f, 10.1f, 15.4f, 12f, 15.4f)
                curveTo(13.9f, 15.4f, 15.4f, 13.9f, 15.4f, 12f)
                curveTo(15.4f, 10.1f, 13.9f, 8.6f, 12f, 8.6f)
                close()
                moveTo(12f, 3.4f)
                verticalLineTo(5.8f)
                moveTo(12f, 18.2f)
                verticalLineTo(20.6f)
                moveTo(3.4f, 12f)
                horizontalLineTo(5.8f)
                moveTo(18.2f, 12f)
                horizontalLineTo(20.6f)
                moveTo(5.9f, 5.9f)
                lineTo(7.6f, 7.6f)
                moveTo(16.4f, 16.4f)
                lineTo(18.1f, 18.1f)
                moveTo(18.1f, 5.9f)
                lineTo(16.4f, 7.6f)
                moveTo(7.6f, 16.4f)
                lineTo(5.9f, 18.1f)
            }
        }
    }

    // --- 2. FINANCE & CATERING METRICS ICONS ---

    val Wallet: ImageVector by lazy {
        buildIcon("Wallet") {
            path(stroke = ink, strokeLineWidth = STROKE, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(4f, 7.5f)
                curveTo(4f, 6.1f, 5.1f, 5f, 6.5f, 5f)
                horizontalLineTo(17.5f)
                curveTo(18.9f, 5f, 20f, 6.1f, 20f, 7.5f)
                verticalLineTo(16.5f)
                curveTo(20f, 17.9f, 18.9f, 19f, 17.5f, 19f)
                horizontalLineTo(6.5f)
                curveTo(5.1f, 19f, 4f, 17.9f, 4f, 16.5f)
                close()
                moveTo(14.8f, 10f)
                horizontalLineTo(20f)
                verticalLineTo(14f)
                horizontalLineTo(14.8f)
                curveTo(13.7f, 14f, 12.8f, 13.1f, 12.8f, 12f)
                curveTo(12.8f, 10.9f, 13.7f, 10f, 14.8f, 10f)
                close()
                moveTo(15.2f, 12f)
                horizontalLineTo(15.6f)
            }
        }
    }

    val TipsSparkle: ImageVector by lazy {
        buildIcon("TipsSparkle") {
            path(stroke = ink, strokeLineWidth = STROKE, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 3.8f)
                lineTo(13.9f, 9.1f)
                lineTo(19.2f, 11f)
                lineTo(13.9f, 12.9f)
                lineTo(12f, 18.2f)
                lineTo(10.1f, 12.9f)
                lineTo(4.8f, 11f)
                lineTo(10.1f, 9.1f)
                close()
                moveTo(18.5f, 16.5f)
                verticalLineTo(19.8f)
                moveTo(16.8f, 18.2f)
                horizontalLineTo(20.2f)
            }
        }
    }

    val TravelRoute: ImageVector by lazy {
        buildIcon("TravelRoute") {
            path(stroke = ink, strokeLineWidth = STROKE, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(5.5f, 6.2f)
                curveTo(5.5f, 4.9f, 6.6f, 3.8f, 7.9f, 3.8f)
                curveTo(9.2f, 3.8f, 10.3f, 4.9f, 10.3f, 6.2f)
                curveTo(10.3f, 7.5f, 9.2f, 8.6f, 7.9f, 8.6f)
                curveTo(6.6f, 8.6f, 5.5f, 7.5f, 5.5f, 6.2f)
                close()
                moveTo(13.7f, 17.8f)
                curveTo(13.7f, 16.5f, 14.8f, 15.4f, 16.1f, 15.4f)
                curveTo(17.4f, 15.4f, 18.5f, 16.5f, 18.5f, 17.8f)
                curveTo(18.5f, 19.1f, 17.4f, 20.2f, 16.1f, 20.2f)
                curveTo(14.8f, 20.2f, 13.7f, 19.1f, 13.7f, 17.8f)
                close()
                moveTo(10.5f, 6.2f)
                horizontalLineTo(15f)
                curveTo(16.8f, 6.2f, 17.8f, 7.3f, 17.8f, 9f)
                curveTo(17.8f, 10.7f, 16.8f, 11.8f, 15f, 11.8f)
                horizontalLineTo(9f)
                curveTo(7.2f, 11.8f, 6.2f, 12.9f, 6.2f, 14.8f)
                curveTo(6.2f, 16.7f, 7.2f, 17.8f, 9f, 17.8f)
                horizontalLineTo(13.5f)
            }
        }
    }

    val PendingClock: ImageVector by lazy {
        buildIcon("PendingClock") {
            path(stroke = ink, strokeLineWidth = STROKE, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 3.8f)
                curveTo(16.5f, 3.8f, 20.2f, 7.5f, 20.2f, 12f)
                curveTo(20.2f, 16.5f, 16.5f, 20.2f, 12f, 20.2f)
                curveTo(7.5f, 20.2f, 3.8f, 16.5f, 3.8f, 12f)
                curveTo(3.8f, 7.5f, 7.5f, 3.8f, 12f, 3.8f)
                close()
                moveTo(12f, 7.8f)
                verticalLineTo(12.2f)
                lineTo(15.2f, 14.2f)
            }
        }
    }

    val Payments: ImageVector by lazy {
        buildIcon("Payments") {
            path(stroke = ink, strokeLineWidth = STROKE, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(3.8f, 7.4f)
                curveTo(3.8f, 6.3f, 4.7f, 5.4f, 5.8f, 5.4f)
                horizontalLineTo(18.2f)
                curveTo(19.3f, 5.4f, 20.2f, 6.3f, 20.2f, 7.4f)
                verticalLineTo(16.6f)
                curveTo(20.2f, 17.7f, 19.3f, 18.6f, 18.2f, 18.6f)
                horizontalLineTo(5.8f)
                curveTo(4.7f, 18.6f, 3.8f, 17.7f, 3.8f, 16.6f)
                close()
                moveTo(3.8f, 9.8f)
                horizontalLineTo(20.2f)
                moveTo(7.4f, 14.6f)
                horizontalLineTo(11f)
            }
        }
    }

    val PaymentsActive: ImageVector by lazy {
        buildIcon("PaymentsActive") {
            path(fill = ink, fillAlpha = 0.22f) {
                moveTo(3.8f, 9.8f)
                horizontalLineTo(20.2f)
                verticalLineTo(16.6f)
                curveTo(20.2f, 17.7f, 19.3f, 18.6f, 18.2f, 18.6f)
                horizontalLineTo(5.8f)
                curveTo(4.7f, 18.6f, 3.8f, 17.7f, 3.8f, 16.6f)
                close()
            }
            path(stroke = ink, strokeLineWidth = 2.0f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(3.8f, 7.4f)
                curveTo(3.8f, 6.3f, 4.7f, 5.4f, 5.8f, 5.4f)
                horizontalLineTo(18.2f)
                curveTo(19.3f, 5.4f, 20.2f, 6.3f, 20.2f, 7.4f)
                verticalLineTo(16.6f)
                curveTo(20.2f, 17.7f, 19.3f, 18.6f, 18.2f, 18.6f)
                horizontalLineTo(5.8f)
                curveTo(4.7f, 18.6f, 3.8f, 17.7f, 3.8f, 16.6f)
                close()
                moveTo(3.8f, 9.8f)
                horizontalLineTo(20.2f)
                moveTo(7.4f, 14.6f)
                horizontalLineTo(11.4f)
            }
        }
    }

    val Trophy: ImageVector by lazy {
        buildIcon("Trophy") {
            path(stroke = ink, strokeLineWidth = STROKE, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(7.5f, 4.5f)
                horizontalLineTo(16.5f)
                verticalLineTo(9.8f)
                curveTo(16.5f, 12.6f, 14.5f, 14.6f, 12f, 14.6f)
                curveTo(9.5f, 14.6f, 7.5f, 12.6f, 7.5f, 9.8f)
                close()
                moveTo(7.5f, 6.5f)
                horizontalLineTo(4.8f)
                curveTo(4.8f, 9.2f, 5.8f, 10.8f, 7.5f, 11.2f)
                moveTo(16.5f, 6.5f)
                horizontalLineTo(19.2f)
                curveTo(19.2f, 9.2f, 18.2f, 10.8f, 16.5f, 11.2f)
                moveTo(12f, 14.6f)
                verticalLineTo(19.2f)
                moveTo(8.5f, 19.5f)
                horizontalLineTo(15.5f)
            }
        }
    }

    // --- 3. ACTION, FORM & DATA ICONS ---

    val Plus: ImageVector by lazy {
        buildIcon("Plus") {
            path(stroke = ink, strokeLineWidth = 2.15f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 5f)
                verticalLineTo(19f)
                moveTo(5f, 12f)
                horizontalLineTo(19f)
            }
        }
    }

    val ChevronLeft: ImageVector by lazy {
        buildIcon("ChevronLeft") {
            path(stroke = ink, strokeLineWidth = 2.0f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(14.5f, 6.5f)
                lineTo(9f, 12f)
                lineTo(14.5f, 17.5f)
            }
        }
    }

    val ChevronRight: ImageVector by lazy {
        buildIcon("ChevronRight") {
            path(stroke = ink, strokeLineWidth = 2.0f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(9.5f, 6.5f)
                lineTo(15f, 12f)
                lineTo(9.5f, 17.5f)
            }
        }
    }

    val ArrowBack: ImageVector by lazy {
        buildIcon("ArrowBack") {
            path(stroke = ink, strokeLineWidth = 2.0f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(19f, 12f)
                horizontalLineTo(5.5f)
                moveTo(11f, 6.5f)
                lineTo(5.5f, 12f)
                lineTo(11f, 17.5f)
            }
        }
    }

    val Close: ImageVector by lazy {
        buildIcon("Close") {
            path(stroke = ink, strokeLineWidth = 2.0f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(6.5f, 6.5f)
                lineTo(17.5f, 17.5f)
                moveTo(17.5f, 6.5f)
                lineTo(6.5f, 17.5f)
            }
        }
    }

    val Search: ImageVector by lazy {
        buildIcon("Search") {
            path(stroke = ink, strokeLineWidth = STROKE, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(10.8f, 4.4f)
                curveTo(14.3f, 4.4f, 17.2f, 7.3f, 17.2f, 10.8f)
                curveTo(17.2f, 14.3f, 14.3f, 17.2f, 10.8f, 17.2f)
                curveTo(7.3f, 17.2f, 4.4f, 14.3f, 4.4f, 10.8f)
                curveTo(4.4f, 7.3f, 7.3f, 4.4f, 10.8f, 4.4f)
                close()
                moveTo(15.6f, 15.6f)
                lineTo(19.8f, 19.8f)
            }
        }
    }

    val Edit: ImageVector by lazy {
        buildIcon("Edit") {
            path(stroke = ink, strokeLineWidth = STROKE, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(15.2f, 4.6f)
                lineTo(19.4f, 8.8f)
                lineTo(9.2f, 19f)
                lineTo(4.8f, 19.6f)
                lineTo(5.4f, 15.2f)
                close()
                moveTo(13.2f, 6.6f)
                lineTo(17.4f, 10.8f)
            }
        }
    }

    val Delete: ImageVector by lazy {
        buildIcon("Delete") {
            path(stroke = ink, strokeLineWidth = STROKE, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(4.8f, 6.6f)
                horizontalLineTo(19.2f)
                moveTo(9.2f, 6.6f)
                verticalLineTo(4.6f)
                curveTo(9.2f, 4.1f, 9.6f, 3.8f, 10.1f, 3.8f)
                horizontalLineTo(13.9f)
                curveTo(14.4f, 3.8f, 14.8f, 4.1f, 14.8f, 4.6f)
                verticalLineTo(6.6f)
                moveTo(6.8f, 6.6f)
                lineTo(7.6f, 18.6f)
                curveTo(7.7f, 19.5f, 8.4f, 20.2f, 9.3f, 20.2f)
                horizontalLineTo(14.7f)
                curveTo(15.6f, 20.2f, 16.3f, 19.5f, 16.4f, 18.6f)
                lineTo(17.2f, 6.6f)
                moveTo(10.2f, 10.8f)
                verticalLineTo(16.2f)
                moveTo(13.8f, 10.8f)
                verticalLineTo(16.2f)
            }
        }
    }

    val CheckCircle: ImageVector by lazy {
        buildIcon("CheckCircle") {
            path(stroke = ink, strokeLineWidth = STROKE, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 3.8f)
                curveTo(16.5f, 3.8f, 20.2f, 7.5f, 20.2f, 12f)
                curveTo(20.2f, 16.5f, 16.5f, 20.2f, 12f, 20.2f)
                curveTo(7.5f, 20.2f, 3.8f, 16.5f, 3.8f, 12f)
                curveTo(3.8f, 7.5f, 7.5f, 3.8f, 12f, 3.8f)
                close()
                moveTo(8.5f, 12.2f)
                lineTo(10.9f, 14.6f)
                lineTo(15.8f, 9.6f)
            }
        }
    }

    val AlertCircle: ImageVector by lazy {
        buildIcon("AlertCircle") {
            path(stroke = ink, strokeLineWidth = STROKE, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 3.8f)
                curveTo(16.5f, 3.8f, 20.2f, 7.5f, 20.2f, 12f)
                curveTo(20.2f, 16.5f, 16.5f, 20.2f, 12f, 20.2f)
                curveTo(7.5f, 20.2f, 3.8f, 16.5f, 3.8f, 12f)
                curveTo(3.8f, 7.5f, 7.5f, 3.8f, 12f, 3.8f)
                close()
                moveTo(12f, 8.2f)
                verticalLineTo(12.6f)
                moveTo(12f, 15.8f)
                verticalLineTo(16.2f)
            }
        }
    }

    val ArrowUp: ImageVector by lazy {
        buildIcon("ArrowUp") {
            path(stroke = ink, strokeLineWidth = 2.0f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 18.5f)
                verticalLineTo(5.5f)
                moveTo(7f, 10.5f)
                lineTo(12f, 5.5f)
                lineTo(17f, 10.5f)
            }
        }
    }

    val ArrowDown: ImageVector by lazy {
        buildIcon("ArrowDown") {
            path(stroke = ink, strokeLineWidth = 2.0f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 5.5f)
                verticalLineTo(18.5f)
                moveTo(7f, 13.5f)
                lineTo(12f, 18.5f)
                lineTo(17f, 13.5f)
            }
        }
    }

    val ExportPdf: ImageVector by lazy {
        buildIcon("ExportPdf") {
            path(stroke = ink, strokeLineWidth = STROKE, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(6.5f, 3.8f)
                horizontalLineTo(13.8f)
                lineTo(18.2f, 8.2f)
                verticalLineTo(18.5f)
                curveTo(18.2f, 19.4f, 17.5f, 20.2f, 16.5f, 20.2f)
                horizontalLineTo(6.5f)
                curveTo(5.6f, 20.2f, 4.8f, 19.4f, 4.8f, 18.5f)
                verticalLineTo(5.5f)
                curveTo(4.8f, 4.6f, 5.6f, 3.8f, 6.5f, 3.8f)
                close()
                moveTo(13.5f, 3.8f)
                verticalLineTo(8.5f)
                horizontalLineTo(18.2f)
                moveTo(8.4f, 13.5f)
                horizontalLineTo(14.6f)
                moveTo(8.4f, 16.5f)
                horizontalLineTo(12.2f)
            }
        }
    }

    val ExportCsv: ImageVector by lazy {
        buildIcon("ExportCsv") {
            path(stroke = ink, strokeLineWidth = STROKE, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(5.5f, 4.4f)
                horizontalLineTo(18.5f)
                curveTo(19.6f, 4.4f, 20.4f, 5.2f, 20.4f, 6.3f)
                verticalLineTo(17.7f)
                curveTo(20.4f, 18.8f, 19.6f, 19.6f, 18.5f, 19.6f)
                horizontalLineTo(5.5f)
                curveTo(4.4f, 19.6f, 3.6f, 18.8f, 3.6f, 17.7f)
                verticalLineTo(6.3f)
                curveTo(3.6f, 5.2f, 4.4f, 4.4f, 5.5f, 4.4f)
                close()
                moveTo(3.6f, 9.6f)
                horizontalLineTo(20.4f)
                moveTo(3.6f, 14.6f)
                horizontalLineTo(20.4f)
                moveTo(10.2f, 9.6f)
                verticalLineTo(19.6f)
            }
        }
    }

    val Share: ImageVector by lazy {
        buildIcon("Share") {
            path(stroke = ink, strokeLineWidth = STROKE, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 15.2f)
                verticalLineTo(4.6f)
                moveTo(8.2f, 8.4f)
                lineTo(12f, 4.6f)
                lineTo(15.8f, 8.4f)
                moveTo(5.2f, 13.4f)
                verticalLineTo(18.2f)
                curveTo(5.2f, 19.1f, 6f, 19.8f, 6.9f, 19.8f)
                horizontalLineTo(17.1f)
                curveTo(18f, 19.8f, 18.8f, 19.1f, 18.8f, 18.2f)
                verticalLineTo(13.4f)
            }
        }
    }

    val Backup: ImageVector by lazy {
        buildIcon("Backup") {
            path(stroke = ink, strokeLineWidth = STROKE, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 15.4f)
                verticalLineTo(8.6f)
                moveTo(9f, 11.4f)
                lineTo(12f, 8.4f)
                lineTo(15f, 11.4f)
                moveTo(6.8f, 18.8f)
                horizontalLineTo(17.2f)
                curveTo(19.2f, 18.8f, 20.6f, 17.3f, 20.6f, 15.4f)
                curveTo(20.6f, 13.6f, 19.3f, 12.2f, 17.5f, 12f)
                curveTo(17.1f, 8.5f, 14.3f, 5.8f, 10.8f, 5.8f)
                curveTo(7.4f, 5.8f, 4.6f, 8.4f, 4.3f, 11.7f)
                curveTo(3.7f, 12.4f, 3.4f, 13.4f, 3.4f, 14.5f)
                curveTo(3.4f, 16.9f, 4.9f, 18.8f, 6.8f, 18.8f)
                close()
            }
        }
    }

    val Restore: ImageVector by lazy {
        buildIcon("Restore") {
            path(stroke = ink, strokeLineWidth = STROKE, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 8.6f)
                verticalLineTo(15.4f)
                moveTo(9f, 12.6f)
                lineTo(12f, 15.6f)
                lineTo(15f, 12.6f)
                moveTo(6.8f, 18.8f)
                horizontalLineTo(17.2f)
                curveTo(19.2f, 18.8f, 20.6f, 17.3f, 20.6f, 15.4f)
                curveTo(20.6f, 13.6f, 19.3f, 12.2f, 17.5f, 12f)
                curveTo(17.1f, 8.5f, 14.3f, 5.8f, 10.8f, 5.8f)
                curveTo(7.4f, 5.8f, 4.6f, 8.4f, 4.3f, 11.7f)
                curveTo(3.7f, 12.4f, 3.4f, 13.4f, 3.4f, 14.5f)
                curveTo(3.4f, 16.9f, 4.9f, 18.8f, 6.8f, 18.8f)
                close()
            }
        }
    }

    val ShieldLock: ImageVector by lazy {
        buildIcon("ShieldLock") {
            path(stroke = ink, strokeLineWidth = STROKE, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 3.6f)
                lineTo(19f, 6.4f)
                verticalLineTo(11.6f)
                curveTo(19f, 16f, 16f, 19.2f, 12f, 20.4f)
                curveTo(8f, 19.2f, 5f, 16f, 5f, 11.6f)
                verticalLineTo(6.4f)
                close()
                moveTo(9.2f, 12f)
                lineTo(11.2f, 14f)
                lineTo(15f, 10f)
            }
        }
    }

    val Undo: ImageVector by lazy {
        buildIcon("Undo") {
            path(stroke = ink, strokeLineWidth = STROKE, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(8.5f, 7.2f)
                lineTo(4.6f, 10.8f)
                lineTo(8.5f, 14.4f)
                moveTo(5.2f, 10.8f)
                horizontalLineTo(14.6f)
                curveTo(17.4f, 10.8f, 19.4f, 12.6f, 19.4f, 15.1f)
                curveTo(19.4f, 17.5f, 17.4f, 19.2f, 14.6f, 19.2f)
                horizontalLineTo(10.5f)
            }
        }
    }

    val EmptyInbox: ImageVector by lazy {
        buildIcon("EmptyInbox") {
            path(stroke = ink, strokeLineWidth = STROKE, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(4.2f, 13.2f)
                lineTo(6.4f, 5.8f)
                curveTo(6.7f, 4.9f, 7.5f, 4.4f, 8.4f, 4.4f)
                horizontalLineTo(15.6f)
                curveTo(16.5f, 4.4f, 17.3f, 4.9f, 17.6f, 5.8f)
                lineTo(19.8f, 13.2f)
                verticalLineTo(17.6f)
                curveTo(19.8f, 18.7f, 18.9f, 19.6f, 17.8f, 19.6f)
                horizontalLineTo(6.2f)
                curveTo(5.1f, 19.6f, 4.2f, 18.7f, 4.2f, 17.6f)
                close()
                moveTo(4.2f, 13.2f)
                horizontalLineTo(8.8f)
                lineTo(10.2f, 15.6f)
                horizontalLineTo(13.8f)
                lineTo(15.2f, 13.2f)
                horizontalLineTo(19.8f)
            }
        }
    }

    val DownloadUpdate: ImageVector by lazy {
        buildIcon("DownloadUpdate") {
            path(stroke = ink, strokeLineWidth = STROKE, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 4.4f)
                verticalLineTo(14.8f)
                moveTo(8.2f, 11.2f)
                lineTo(12f, 15f)
                lineTo(15.8f, 11.2f)
                moveTo(5.2f, 15.8f)
                verticalLineTo(18.2f)
                curveTo(5.2f, 19.1f, 6f, 19.8f, 6.9f, 19.8f)
                horizontalLineTo(17.1f)
                curveTo(18f, 19.8f, 18.8f, 19.1f, 18.8f, 18.2f)
                verticalLineTo(15.8f)
            }
        }
    }

    val Refresh: ImageVector by lazy {
        buildIcon("Refresh") {
            path(stroke = ink, strokeLineWidth = STROKE, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(19.2f, 12f)
                curveTo(19.2f, 16f, 16f, 19.2f, 12f, 19.2f)
                curveTo(8.6f, 19.2f, 5.8f, 16.9f, 5f, 13.8f)
                moveTo(4.8f, 12f)
                curveTo(4.8f, 8f, 8f, 4.8f, 12f, 4.8f)
                curveTo(15.2f, 4.8f, 17.9f, 6.9f, 18.8f, 9.8f)
                moveTo(19.2f, 5.4f)
                verticalLineTo(9.8f)
                horizontalLineTo(14.8f)
            }
        }
    }
}

/**
 * Consistent Liquid Glass tinted icon badge used across metric tiles, section headers,
 * empty states, and settings rows to unify icon geometry, padding, and specular rim depth.
 */
@Composable
fun ShiftLogGlassIconBadge(
    icon: ImageVector,
    tint: Color,
    containerColor: Color,
    modifier: Modifier = Modifier,
    badgeSize: Dp = 36.dp,
    iconSize: Dp = 18.dp,
    cornerRadius: Dp = 12.dp,
    contentDescription: String? = null,
) {
    val c = ShiftLogThemeTokens.colors
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .size(badgeSize)
            .clip(shape)
            .background(containerColor)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        SurfaceWhite.copy(alpha = if (c.isDark) 0.14f else 0.42f),
                        Color.Transparent,
                    ),
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        SurfaceWhite.copy(alpha = if (c.isDark) 0.20f else 0.72f),
                        tint.copy(alpha = 0.20f),
                    ),
                ),
                shape = shape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(iconSize),
        )
    }
}
