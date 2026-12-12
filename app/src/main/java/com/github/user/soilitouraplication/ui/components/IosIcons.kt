package com.github.user.soilitouraplication.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Ultra-lightweight SF-Symbols-inspired vector icon set (<12 KB total vs ~20 MB for
 * material-icons-extended). Eliminates ~7,000 unused DEX classes for fast cold start
 * and minimal RAM overhead on 2 GB devices.
 *
 * All icons share a uniform 1.8dp stroke weight, optically balanced 24x24 geometry,
 * and lock-free UI-thread lazy initialization (`LazyThreadSafetyMode.NONE`).
 */
object IosIcons {

    private const val DefaultStrokeWidth = 1.8f
    private val IconBrush = SolidColor(Color.Black)

    private fun strokeIcon(
        name: String,
        block: ImageVector.Builder.() -> Unit
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply(block).build()

    private fun ImageVector.Builder.strokePath(
        strokeWidth: Float = DefaultStrokeWidth,
        block: PathBuilder.() -> Unit
    ) {
        path(
            fill = null,
            stroke = IconBrush,
            strokeLineWidth = strokeWidth,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = block
        )
    }

    private fun ImageVector.Builder.fillPath(
        block: PathBuilder.() -> Unit
    ) {
        path(
            fill = IconBrush,
            pathFillType = PathFillType.NonZero,
            pathBuilder = block
        )
    }

    val Home: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        strokeIcon("Home") {
            strokePath {
                moveTo(3.5f, 10.5f)
                lineTo(12f, 3.5f)
                lineTo(20.5f, 10.5f)
                moveTo(5.5f, 9.5f)
                verticalLineTo(19.5f)
                curveTo(5.5f, 20.1f, 6f, 20.5f, 6.5f, 20.5f)
                horizontalLineTo(17.5f)
                curveTo(18f, 20.5f, 18.5f, 20.1f, 18.5f, 19.5f)
                verticalLineTo(9.5f)
                moveTo(10f, 20.5f)
                verticalLineTo(14.5f)
                horizontalLineTo(14f)
                verticalLineTo(20.5f)
            }
        }
    }

    val Leaf: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        strokeIcon("Leaf") {
            strokePath {
                moveTo(19.5f, 4f)
                curveTo(11.5f, 4f, 5.5f, 8f, 5.5f, 16f)
                curveTo(5.5f, 17.5f, 6f, 18.5f, 6.5f, 19f)
                curveTo(14.5f, 19f, 19.5f, 14f, 19.5f, 4f)
                close()
                moveTo(4.5f, 20f)
                lineTo(13.5f, 11f)
            }
        }
    }

    val Camera: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        strokeIcon("Camera") {
            strokePath {
                moveTo(4f, 8.5f)
                curveTo(4f, 7.4f, 4.9f, 6.5f, 6f, 6.5f)
                horizontalLineTo(8.2f)
                lineTo(9.5f, 4.5f)
                horizontalLineTo(14.5f)
                lineTo(15.8f, 6.5f)
                horizontalLineTo(18f)
                curveTo(19.1f, 6.5f, 20f, 7.4f, 20f, 8.5f)
                verticalLineTo(17.5f)
                curveTo(20f, 18.6f, 19.1f, 19.5f, 18f, 19.5f)
                horizontalLineTo(6f)
                curveTo(4.9f, 19.5f, 4f, 18.6f, 4f, 17.5f)
                close()
                moveTo(12f, 9.6f)
                arcTo(3.4f, 3.4f, 0f, true, false, 12f, 16.4f)
                arcTo(3.4f, 3.4f, 0f, true, false, 12f, 9.6f)
            }
        }
    }

    val Calculator: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        strokeIcon("Calculator") {
            strokePath {
                moveTo(6.5f, 3.5f)
                horizontalLineTo(17.5f)
                curveTo(18.6f, 3.5f, 19.5f, 4.4f, 19.5f, 5.5f)
                verticalLineTo(18.5f)
                curveTo(19.5f, 19.6f, 18.6f, 20.5f, 17.5f, 20.5f)
                horizontalLineTo(6.5f)
                curveTo(5.4f, 20.5f, 4.5f, 19.6f, 4.5f, 18.5f)
                verticalLineTo(5.5f)
                curveTo(4.5f, 4.4f, 5.4f, 3.5f, 6.5f, 3.5f)
                close()
                moveTo(7.8f, 7.5f)
                horizontalLineTo(16.2f)
                moveTo(8.2f, 12f)
                horizontalLineTo(10.2f)
                moveTo(13.8f, 12f)
                horizontalLineTo(15.8f)
                moveTo(8.2f, 16f)
                horizontalLineTo(10.2f)
                moveTo(13.8f, 16f)
                horizontalLineTo(15.8f)
            }
        }
    }

    val Gear: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        strokeIcon("Gear") {
            strokePath {
                // Inner hub
                moveTo(12f, 9.4f)
                arcTo(2.6f, 2.6f, 0f, true, false, 12f, 14.6f)
                arcTo(2.6f, 2.6f, 0f, true, false, 12f, 9.4f)
                // Gear body ring
                moveTo(12f, 5.8f)
                arcTo(6.2f, 6.2f, 0f, true, false, 12f, 18.2f)
                arcTo(6.2f, 6.2f, 0f, true, false, 12f, 5.8f)
                // 8 radial teeth attached cleanly to the gear ring
                moveTo(12f, 3.6f)
                verticalLineTo(5.8f)
                moveTo(12f, 18.2f)
                verticalLineTo(20.4f)
                moveTo(3.6f, 12f)
                horizontalLineTo(5.8f)
                moveTo(18.2f, 12f)
                horizontalLineTo(20.4f)
                moveTo(6.06f, 6.06f)
                lineTo(7.62f, 7.62f)
                moveTo(16.38f, 16.38f)
                lineTo(17.94f, 17.94f)
                moveTo(17.94f, 6.06f)
                lineTo(16.38f, 7.62f)
                moveTo(7.62f, 16.38f)
                lineTo(6.06f, 17.94f)
            }
        }
    }

    val ChevronLeft: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        strokeIcon("ChevronLeft") {
            strokePath {
                moveTo(15f, 5.5f)
                lineTo(8.5f, 12f)
                lineTo(15f, 18.5f)
            }
        }
    }

    val ChevronRight: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        strokeIcon("ChevronRight") {
            strokePath {
                moveTo(9.25f, 6.5f)
                lineTo(14.75f, 12f)
                lineTo(9.25f, 17.5f)
            }
        }
    }

    val ChevronDown: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        strokeIcon("ChevronDown") {
            strokePath {
                moveTo(6.5f, 9.25f)
                lineTo(12f, 14.75f)
                lineTo(17.5f, 9.25f)
            }
        }
    }

    val ChevronUp: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        strokeIcon("ChevronUp") {
            strokePath {
                moveTo(6.5f, 14.75f)
                lineTo(12f, 9.25f)
                lineTo(17.5f, 14.75f)
            }
        }
    }

    val Close: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        strokeIcon("Close") {
            strokePath {
                moveTo(7f, 7f)
                lineTo(17f, 17f)
                moveTo(17f, 7f)
                lineTo(7f, 17f)
            }
        }
    }

    val Search: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        strokeIcon("Search") {
            strokePath {
                moveTo(10.75f, 4.75f)
                arcTo(6f, 6f, 0f, true, false, 10.75f, 16.75f)
                arcTo(6f, 6f, 0f, true, false, 10.75f, 4.75f)
                moveTo(15f, 15f)
                lineTo(19.5f, 19.5f)
            }
        }
    }

    val Sparkles: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        strokeIcon("Sparkles") {
            strokePath {
                moveTo(11f, 5.5f)
                lineTo(12.65f, 10.85f)
                lineTo(18f, 12.5f)
                lineTo(12.65f, 14.15f)
                lineTo(11f, 19.5f)
                lineTo(9.35f, 14.15f)
                lineTo(4f, 12.5f)
                lineTo(9.35f, 10.85f)
                close()
                moveTo(18.25f, 4f)
                verticalLineTo(7.5f)
                moveTo(16.5f, 5.75f)
                horizontalLineTo(20f)
            }
        }
    }

    val Cpu: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        strokeIcon("Cpu") {
            strokePath {
                moveTo(8.2f, 7f)
                horizontalLineTo(15.8f)
                curveTo(16.46f, 7f, 17f, 7.54f, 17f, 8.2f)
                verticalLineTo(15.8f)
                curveTo(17f, 16.46f, 16.46f, 17f, 15.8f, 17f)
                horizontalLineTo(8.2f)
                curveTo(7.54f, 17f, 7f, 16.46f, 7f, 15.8f)
                verticalLineTo(8.2f)
                curveTo(7f, 7.54f, 7.54f, 7f, 8.2f, 7f)
                close()
                moveTo(10f, 4f)
                verticalLineTo(7f)
                moveTo(14f, 4f)
                verticalLineTo(7f)
                moveTo(10f, 17f)
                verticalLineTo(20f)
                moveTo(14f, 17f)
                verticalLineTo(20f)
                moveTo(4f, 10f)
                horizontalLineTo(7f)
                moveTo(4f, 14f)
                horizontalLineTo(7f)
                moveTo(17f, 10f)
                horizontalLineTo(20f)
                moveTo(17f, 14f)
                horizontalLineTo(20f)
            }
        }
    }

    val Sensor: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        strokeIcon("Sensor") {
            strokePath {
                moveTo(12f, 10.8f)
                arcTo(1.2f, 1.2f, 0f, true, false, 12f, 13.2f)
                arcTo(1.2f, 1.2f, 0f, true, false, 12f, 10.8f)
                moveTo(8.5f, 8.5f)
                curveTo(6.8f, 10.4f, 6.8f, 13.6f, 8.5f, 15.5f)
                moveTo(15.5f, 8.5f)
                curveTo(17.2f, 10.4f, 17.2f, 13.6f, 15.5f, 15.5f)
                moveTo(5.7f, 5.7f)
                curveTo(2.8f, 9.2f, 2.8f, 14.8f, 5.7f, 18.3f)
                moveTo(18.3f, 5.7f)
                curveTo(21.2f, 9.2f, 21.2f, 14.8f, 18.3f, 18.3f)
            }
        }
    }

    val Clock: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        strokeIcon("Clock") {
            strokePath {
                moveTo(12f, 4f)
                arcTo(8f, 8f, 0f, true, false, 12f, 20f)
                arcTo(8f, 8f, 0f, true, false, 12f, 4f)
                moveTo(12f, 7.5f)
                verticalLineTo(12f)
                lineTo(15f, 14f)
            }
        }
    }

    val Document: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        strokeIcon("Document") {
            strokePath {
                moveTo(6.75f, 3.5f)
                horizontalLineTo(13.75f)
                lineTo(18.25f, 8f)
                verticalLineTo(19.5f)
                curveTo(18.25f, 20.05f, 17.8f, 20.5f, 17.25f, 20.5f)
                horizontalLineTo(6.75f)
                curveTo(6.2f, 20.5f, 5.75f, 20.05f, 5.75f, 19.5f)
                verticalLineTo(4.5f)
                curveTo(5.75f, 3.95f, 6.2f, 3.5f, 6.75f, 3.5f)
                close()
                moveTo(13.75f, 3.5f)
                verticalLineTo(8f)
                horizontalLineTo(18.25f)
                moveTo(8.75f, 13f)
                horizontalLineTo(15.25f)
                moveTo(8.75f, 16.5f)
                horizontalLineTo(13.25f)
            }
        }
    }

    val Cloud: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        strokeIcon("Cloud") {
            strokePath {
                moveTo(7.5f, 18.25f)
                horizontalLineTo(17f)
                curveTo(19.2f, 18.25f, 20.8f, 16.65f, 20.8f, 14.65f)
                curveTo(20.8f, 12.85f, 19.5f, 11.35f, 17.7f, 11.15f)
                curveTo(17.2f, 8.05f, 14.5f, 5.75f, 11.4f, 5.75f)
                curveTo(8.1f, 5.75f, 5.5f, 8.35f, 5.4f, 11.55f)
                curveTo(3.9f, 12.15f, 3.2f, 13.55f, 3.2f, 15.05f)
                curveTo(3.2f, 16.85f, 5.1f, 18.25f, 7.5f, 18.25f)
                close()
            }
        }
    }

    val Trash: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        strokeIcon("Trash") {
            strokePath {
                moveTo(4.5f, 6.5f)
                horizontalLineTo(19.5f)
                moveTo(9f, 6.5f)
                verticalLineTo(4.5f)
                horizontalLineTo(15f)
                verticalLineTo(6.5f)
                moveTo(6.5f, 6.5f)
                lineTo(7.5f, 19.5f)
                horizontalLineTo(16.5f)
                lineTo(17.5f, 6.5f)
                moveTo(10f, 10.5f)
                verticalLineTo(16f)
                moveTo(14f, 10.5f)
                verticalLineTo(16f)
            }
        }
    }

    val Bolt: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        strokeIcon("Bolt") {
            strokePath {
                moveTo(13.5f, 3.5f)
                lineTo(6f, 13.5f)
                horizontalLineTo(12f)
                lineTo(10.5f, 20.5f)
                lineTo(18f, 10.5f)
                horizontalLineTo(12f)
                close()
            }
        }
    }

    val Photo: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        strokeIcon("Photo") {
            strokePath {
                moveTo(6f, 5f)
                horizontalLineTo(18f)
                curveTo(19.1f, 5f, 20f, 5.9f, 20f, 7f)
                verticalLineTo(17f)
                curveTo(20f, 18.1f, 19.1f, 19f, 18f, 19f)
                horizontalLineTo(6f)
                curveTo(4.9f, 19f, 4f, 18.1f, 4f, 17f)
                verticalLineTo(7f)
                curveTo(4f, 5.9f, 4.9f, 5f, 6f, 5f)
                close()
                moveTo(4.3f, 16.5f)
                lineTo(9.5f, 12.2f)
                lineTo(13.2f, 15.5f)
                lineTo(15.8f, 13f)
                lineTo(19.7f, 16.5f)
                moveTo(8.75f, 8f)
                arcTo(1.25f, 1.25f, 0f, true, false, 8.75f, 10.5f)
                arcTo(1.25f, 1.25f, 0f, true, false, 8.75f, 8f)
            }
        }
    }

    val Thermometer: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        strokeIcon("Thermometer") {
            strokePath {
                moveTo(14f, 14.2f)
                verticalLineTo(5.8f)
                curveTo(14f, 4.7f, 13.1f, 3.8f, 12f, 3.8f)
                curveTo(10.9f, 3.8f, 10f, 4.7f, 10f, 5.8f)
                verticalLineTo(14.2f)
                curveTo(8.8f, 14.9f, 8.2f, 16.4f, 8.7f, 17.8f)
                curveTo(9.3f, 19.2f, 10.6f, 20.2f, 12f, 20.2f)
                curveTo(13.4f, 20.2f, 14.7f, 19.2f, 15.3f, 17.8f)
                curveTo(15.8f, 16.4f, 15.2f, 14.9f, 14f, 14.2f)
                close()
            }
        }
    }

    val Droplet: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        strokeIcon("Droplet") {
            strokePath {
                moveTo(12f, 3.8f)
                curveTo(12f, 3.8f, 6f, 10.6f, 6f, 14.6f)
                curveTo(6f, 17.9f, 8.7f, 20.2f, 12f, 20.2f)
                curveTo(15.3f, 20.2f, 18f, 17.9f, 18f, 14.6f)
                curveTo(18f, 10.6f, 12f, 3.8f, 12f, 3.8f)
                close()
            }
        }
    }

    val Sun: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        strokeIcon("Sun") {
            strokePath {
                moveTo(12f, 8f)
                arcTo(4f, 4f, 0f, true, false, 12f, 16f)
                arcTo(4f, 4f, 0f, true, false, 12f, 8f)
                moveTo(12f, 3.2f)
                verticalLineTo(5f)
                moveTo(12f, 19f)
                verticalLineTo(20.8f)
                moveTo(3.2f, 12f)
                horizontalLineTo(5f)
                moveTo(19f, 12f)
                horizontalLineTo(20.8f)
                moveTo(5.78f, 5.78f)
                lineTo(7.05f, 7.05f)
                moveTo(16.95f, 16.95f)
                lineTo(18.22f, 18.22f)
                moveTo(18.22f, 5.78f)
                lineTo(16.95f, 7.05f)
                moveTo(7.05f, 16.95f)
                lineTo(5.78f, 18.22f)
            }
        }
    }

    val Moon: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        strokeIcon("Moon") {
            strokePath {
                moveTo(19.15f, 14.35f)
                curveTo(17.85f, 14.85f, 16.35f, 14.85f, 14.95f, 14.25f)
                curveTo(11.85f, 12.95f, 10.35f, 9.45f, 11.65f, 6.35f)
                curveTo(11.95f, 5.45f, 12.55f, 4.75f, 13.15f, 4.15f)
                curveTo(9.15f, 4.05f, 5.65f, 6.85f, 4.95f, 10.95f)
                curveTo(4.25f, 15.25f, 7.15f, 19.25f, 11.45f, 19.85f)
                curveTo(14.95f, 20.35f, 18.25f, 18.15f, 19.15f, 14.35f)
                close()
            }
        }
    }

    val Help: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        strokeIcon("Help") {
            strokePath {
                moveTo(12f, 4f)
                arcTo(8f, 8f, 0f, true, false, 12f, 20f)
                arcTo(8f, 8f, 0f, true, false, 12f, 4f)
                moveTo(9.6f, 9.5f)
                curveTo(9.9f, 8.2f, 11f, 7.5f, 12.2f, 7.6f)
                curveTo(13.5f, 7.7f, 14.5f, 8.7f, 14.4f, 9.9f)
                curveTo(14.3f, 11f, 13.2f, 11.6f, 12.3f, 12.2f)
                curveTo(12f, 12.4f, 12f, 12.9f, 12f, 13.4f)
                moveTo(12f, 16.3f)
                verticalLineTo(16.6f)
            }
        }
    }

    val Star: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        strokeIcon("Star") {
            fillPath {
                moveTo(12f, 3.4f)
                lineTo(14.7f, 8.9f)
                lineTo(20.8f, 9.8f)
                lineTo(16.4f, 14.1f)
                lineTo(17.4f, 20.1f)
                lineTo(12f, 17.3f)
                lineTo(6.6f, 20.1f)
                lineTo(7.6f, 14.1f)
                lineTo(3.2f, 9.8f)
                lineTo(9.3f, 8.9f)
                close()
            }
        }
    }

    val Refresh: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        strokeIcon("Refresh") {
            strokePath {
                moveTo(19f, 12f)
                arcTo(7f, 7f, 0f, true, true, 16.95f, 7.05f)
                moveTo(16.95f, 3.7f)
                verticalLineTo(7.05f)
                horizontalLineTo(13.6f)
            }
        }
    }

    val Folder: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        strokeIcon("Folder") {
            strokePath {
                moveTo(3.5f, 6.75f)
                curveTo(3.5f, 5.65f, 4.4f, 4.75f, 5.5f, 4.75f)
                horizontalLineTo(9.5f)
                lineTo(11.3f, 6.75f)
                horizontalLineTo(18.5f)
                curveTo(19.6f, 6.75f, 20.5f, 7.65f, 20.5f, 8.75f)
                verticalLineTo(17.25f)
                curveTo(20.5f, 18.35f, 19.6f, 19.25f, 18.5f, 19.25f)
                horizontalLineTo(5.5f)
                curveTo(4.4f, 19.25f, 3.5f, 18.35f, 3.5f, 17.25f)
                close()
            }
        }
    }

    val Check: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        strokeIcon("Check") {
            strokePath {
                moveTo(5.5f, 12.25f)
                lineTo(10f, 16.75f)
                lineTo(18.5f, 7.25f)
            }
        }
    }

    val Person: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        strokeIcon("Person") {
            strokePath {
                moveTo(12f, 4.75f)
                arcTo(3.4f, 3.4f, 0f, true, false, 12f, 11.55f)
                arcTo(3.4f, 3.4f, 0f, true, false, 12f, 4.75f)
                moveTo(5.5f, 19.25f)
                curveTo(5.8f, 15.85f, 8.6f, 13.75f, 12f, 13.75f)
                curveTo(15.4f, 13.75f, 18.2f, 15.85f, 18.5f, 19.25f)
            }
        }
    }

    val Download: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        strokeIcon("Download") {
            strokePath {
                moveTo(12f, 4.5f)
                verticalLineTo(15.2f)
                moveTo(7.75f, 11f)
                lineTo(12f, 15.25f)
                lineTo(16.25f, 11f)
                moveTo(5f, 19.5f)
                horizontalLineTo(19f)
            }
        }
    }

    val ShieldCheck: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        strokeIcon("ShieldCheck") {
            strokePath {
                moveTo(12f, 3.5f)
                lineTo(19f, 6.2f)
                verticalLineTo(11.8f)
                curveTo(19f, 16.2f, 15.9f, 19.3f, 12f, 20.5f)
                curveTo(8.1f, 19.3f, 5f, 16.2f, 5f, 11.8f)
                verticalLineTo(6.2f)
                close()
                moveTo(9f, 12f)
                lineTo(11.1f, 14.1f)
                lineTo(15.2f, 9.8f)
            }
        }
    }
}
