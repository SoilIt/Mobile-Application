package com.github.user.soilitouraplication.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Ultra-lightweight SF-Symbols-inspired vector icon set (<12 KB total vs ~20 MB for
 * material-icons-extended). Eliminates ~7,000 unused DEX classes for fast cold start
 * and minimal RAM overhead on 2 GB devices.
 */
object IosIcons {

    private fun strokeIcon(
        name: String,
        strokeWidth: Float = 1.85f,
        block: ImageVector.Builder.() -> Unit
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply(block).build()

    private fun ImageVector.Builder.strokePath(
        strokeWidth: Float = 1.85f,
        block: androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit
    ) {
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = strokeWidth,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = block
        )
    }

    private fun ImageVector.Builder.fillPath(
        block: androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit
    ) {
        path(
            fill = SolidColor(Color.Black),
            pathFillType = PathFillType.NonZero,
            pathBuilder = block
        )
    }

    val Home: ImageVector by lazy {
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

    val Leaf: ImageVector by lazy {
        strokeIcon("Leaf") {
            strokePath {
                moveTo(19.5f, 4.5f)
                curveTo(11.5f, 4.5f, 5.5f, 8.5f, 5.5f, 16.5f)
                curveTo(5.5f, 18f, 6f, 19f, 6.5f, 19.5f)
                curveTo(14.5f, 19.5f, 19.5f, 14.5f, 19.5f, 4.5f)
                close()
                moveTo(4.5f, 20.5f)
                lineTo(13.5f, 11.5f)
            }
        }
    }

    val Camera: ImageVector by lazy {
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
                moveTo(12f, 9.5f)
                arcTo(3.5f, 3.5f, 0f, true, false, 12f, 16.5f)
                arcTo(3.5f, 3.5f, 0f, true, false, 12f, 9.5f)
            }
        }
    }

    val Calculator: ImageVector by lazy {
        strokeIcon("Calculator") {
            strokePath {
                moveTo(6f, 3.5f)
                horizontalLineTo(18f)
                curveTo(19.1f, 3.5f, 20f, 4.4f, 20f, 5.5f)
                verticalLineTo(18.5f)
                curveTo(20f, 19.6f, 19.1f, 20.5f, 18f, 20.5f)
                horizontalLineTo(6f)
                curveTo(4.9f, 20.5f, 4f, 19.6f, 4f, 18.5f)
                verticalLineTo(5.5f)
                curveTo(4f, 4.4f, 4.9f, 3.5f, 6f, 3.5f)
                close()
                moveTo(7.5f, 7.5f)
                horizontalLineTo(16.5f)
                moveTo(8f, 12f)
                horizontalLineTo(10f)
                moveTo(14f, 12f)
                horizontalLineTo(16f)
                moveTo(8f, 16f)
                horizontalLineTo(10f)
                moveTo(14f, 16f)
                horizontalLineTo(16f)
            }
        }
    }

    val Gear: ImageVector by lazy {
        strokeIcon("Gear") {
            strokePath {
                moveTo(12f, 8.7f)
                arcTo(3.3f, 3.3f, 0f, true, false, 12f, 15.3f)
                arcTo(3.3f, 3.3f, 0f, true, false, 12f, 8.7f)
                moveTo(12f, 3.5f)
                verticalLineTo(5.5f)
                moveTo(12f, 18.5f)
                verticalLineTo(20.5f)
                moveTo(3.5f, 12f)
                horizontalLineTo(5.5f)
                moveTo(18.5f, 12f)
                horizontalLineTo(20.5f)
                moveTo(5.9f, 5.9f)
                lineTo(7.3f, 7.3f)
                moveTo(16.7f, 16.7f)
                lineTo(18.1f, 18.1f)
                moveTo(18.1f, 5.9f)
                lineTo(16.7f, 7.3f)
                moveTo(7.3f, 16.7f)
                lineTo(5.9f, 18.1f)
            }
        }
    }

    val ChevronLeft: ImageVector by lazy {
        strokeIcon("ChevronLeft") {
            strokePath(strokeWidth = 2.1f) {
                moveTo(15f, 5.5f)
                lineTo(8.5f, 12f)
                lineTo(15f, 18.5f)
            }
        }
    }

    val ChevronRight: ImageVector by lazy {
        strokeIcon("ChevronRight") {
            strokePath(strokeWidth = 2.0f) {
                moveTo(9.5f, 6.5f)
                lineTo(15f, 12f)
                lineTo(9.5f, 17.5f)
            }
        }
    }

    val ChevronDown: ImageVector by lazy {
        strokeIcon("ChevronDown") {
            strokePath(strokeWidth = 2.0f) {
                moveTo(6.5f, 9.5f)
                lineTo(12f, 15f)
                lineTo(17.5f, 9.5f)
            }
        }
    }

    val ChevronUp: ImageVector by lazy {
        strokeIcon("ChevronUp") {
            strokePath(strokeWidth = 2.0f) {
                moveTo(6.5f, 14.5f)
                lineTo(12f, 9f)
                lineTo(17.5f, 14.5f)
            }
        }
    }

    val Search: ImageVector by lazy {
        strokeIcon("Search") {
            strokePath {
                moveTo(10.5f, 4.5f)
                arcTo(6f, 6f, 0f, true, false, 10.5f, 16.5f)
                arcTo(6f, 6f, 0f, true, false, 10.5f, 4.5f)
                moveTo(15.2f, 15.2f)
                lineTo(19.5f, 19.5f)
            }
        }
    }

    val Sparkles: ImageVector by lazy {
        strokeIcon("Sparkles") {
            strokePath {
                moveTo(12f, 3.5f)
                lineTo(13.8f, 9.2f)
                lineTo(19.5f, 11f)
                lineTo(13.8f, 12.8f)
                lineTo(12f, 18.5f)
                lineTo(10.2f, 12.8f)
                lineTo(4.5f, 11f)
                lineTo(10.2f, 9.2f)
                close()
                moveTo(18.5f, 4.5f)
                verticalLineTo(7f)
                moveTo(17.2f, 5.7f)
                horizontalLineTo(19.8f)
            }
        }
    }

    val Cpu: ImageVector by lazy {
        strokeIcon("Cpu") {
            strokePath {
                moveTo(7.5f, 7.5f)
                horizontalLineTo(16.5f)
                verticalLineTo(16.5f)
                horizontalLineTo(7.5f)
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

    val Sensor: ImageVector by lazy {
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

    val Clock: ImageVector by lazy {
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

    val Document: ImageVector by lazy {
        strokeIcon("Document") {
            strokePath {
                moveTo(7f, 3.5f)
                horizontalLineTo(14f)
                lineTo(18.5f, 8f)
                verticalLineTo(19.5f)
                curveTo(18.5f, 20.1f, 18.1f, 20.5f, 17.5f, 20.5f)
                horizontalLineTo(7f)
                curveTo(6.4f, 20.5f, 6f, 20.1f, 6f, 19.5f)
                verticalLineTo(4.5f)
                curveTo(6f, 3.9f, 6.4f, 3.5f, 7f, 3.5f)
                close()
                moveTo(13.5f, 3.8f)
                verticalLineTo(8.5f)
                horizontalLineTo(18.2f)
                moveTo(9f, 13f)
                horizontalLineTo(15f)
                moveTo(9f, 16.5f)
                horizontalLineTo(13.5f)
            }
        }
    }

    val Cloud: ImageVector by lazy {
        strokeIcon("Cloud") {
            strokePath {
                moveTo(7.5f, 18f)
                horizontalLineTo(17f)
                curveTo(19.2f, 18f, 20.8f, 16.4f, 20.8f, 14.4f)
                curveTo(20.8f, 12.6f, 19.5f, 11.1f, 17.7f, 10.9f)
                curveTo(17.2f, 7.8f, 14.5f, 5.5f, 11.4f, 5.5f)
                curveTo(8.1f, 5.5f, 5.5f, 8.1f, 5.4f, 11.3f)
                curveTo(3.9f, 11.9f, 3.2f, 13.3f, 3.2f, 14.8f)
                curveTo(3.2f, 16.6f, 5.1f, 18f, 7.5f, 18f)
                close()
            }
        }
    }

    val Trash: ImageVector by lazy {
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

    val Bolt: ImageVector by lazy {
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

    val Photo: ImageVector by lazy {
        strokeIcon("Photo") {
            strokePath {
                moveTo(4.5f, 5.5f)
                horizontalLineTo(19.5f)
                verticalLineTo(18.5f)
                horizontalLineTo(4.5f)
                close()
                moveTo(4.5f, 15.5f)
                lineTo(9.2f, 11f)
                lineTo(13.5f, 15f)
                lineTo(16f, 12.5f)
                lineTo(19.5f, 16f)
                moveTo(9f, 9f)
                arcTo(1.2f, 1.2f, 0f, true, false, 9f, 11.4f)
                arcTo(1.2f, 1.2f, 0f, true, false, 9f, 9f)
            }
        }
    }

    val Thermometer: ImageVector by lazy {
        strokeIcon("Thermometer") {
            strokePath {
                moveTo(14f, 14.3f)
                verticalLineTo(6f)
                curveTo(14f, 4.9f, 13.1f, 4f, 12f, 4f)
                curveTo(10.9f, 4f, 10f, 4.9f, 10f, 6f)
                verticalLineTo(14.3f)
                curveTo(8.8f, 15f, 8.2f, 16.5f, 8.7f, 17.9f)
                curveTo(9.3f, 19.3f, 10.6f, 20.2f, 12f, 20.2f)
                curveTo(13.4f, 20.2f, 14.7f, 19.3f, 15.3f, 17.9f)
                curveTo(15.8f, 16.5f, 15.2f, 15f, 14f, 14.3f)
                close()
            }
        }
    }

    val Droplet: ImageVector by lazy {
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

    val Sun: ImageVector by lazy {
        strokeIcon("Sun") {
            strokePath {
                moveTo(12f, 8f)
                arcTo(4f, 4f, 0f, true, false, 12f, 16f)
                arcTo(4f, 4f, 0f, true, false, 12f, 8f)
                moveTo(12f, 3f)
                verticalLineTo(5f)
                moveTo(12f, 19f)
                verticalLineTo(21f)
                moveTo(3f, 12f)
                horizontalLineTo(5f)
                moveTo(19f, 12f)
                horizontalLineTo(21f)
                moveTo(5.6f, 5.6f)
                lineTo(7.1f, 7.1f)
                moveTo(16.9f, 16.9f)
                lineTo(18.4f, 18.4f)
                moveTo(18.4f, 5.6f)
                lineTo(16.9f, 7.1f)
                moveTo(7.1f, 16.9f)
                lineTo(5.6f, 18.4f)
            }
        }
    }

    val Moon: ImageVector by lazy {
        strokeIcon("Moon") {
            strokePath {
                moveTo(19.2f, 14.6f)
                curveTo(17.9f, 15.1f, 16.4f, 15.1f, 15f, 14.5f)
                curveTo(11.9f, 13.2f, 10.4f, 9.7f, 11.7f, 6.6f)
                curveTo(12f, 5.7f, 12.6f, 5f, 13.2f, 4.4f)
                curveTo(9.2f, 4.3f, 5.7f, 7.1f, 5f, 11.2f)
                curveTo(4.3f, 15.5f, 7.2f, 19.5f, 11.5f, 20.1f)
                curveTo(15f, 20.6f, 18.3f, 18.4f, 19.2f, 14.6f)
                close()
            }
        }
    }

    val Help: ImageVector by lazy {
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

    val Star: ImageVector by lazy {
        strokeIcon("Star") {
            fillPath {
                moveTo(12f, 3.2f)
                lineTo(14.7f, 8.7f)
                lineTo(20.8f, 9.6f)
                lineTo(16.4f, 13.9f)
                lineTo(17.4f, 19.9f)
                lineTo(12f, 17.1f)
                lineTo(6.6f, 19.9f)
                lineTo(7.6f, 13.9f)
                lineTo(3.2f, 9.6f)
                lineTo(9.3f, 8.7f)
                close()
            }
        }
    }

    val Refresh: ImageVector by lazy {
        strokeIcon("Refresh") {
            strokePath {
                moveTo(19f, 12f)
                arcTo(7f, 7f, 0f, true, true, 16.6f, 6.7f)
                moveTo(17f, 3.8f)
                verticalLineTo(7.2f)
                horizontalLineTo(13.6f)
            }
        }
    }

    val Folder: ImageVector by lazy {
        strokeIcon("Folder") {
            strokePath {
                moveTo(3.5f, 7f)
                curveTo(3.5f, 5.9f, 4.4f, 5f, 5.5f, 5f)
                horizontalLineTo(9.5f)
                lineTo(11.3f, 7f)
                horizontalLineTo(18.5f)
                curveTo(19.6f, 7f, 20.5f, 7.9f, 20.5f, 9f)
                verticalLineTo(17.5f)
                curveTo(20.5f, 18.6f, 19.6f, 19.5f, 18.5f, 19.5f)
                horizontalLineTo(5.5f)
                curveTo(4.4f, 19.5f, 3.5f, 18.6f, 3.5f, 17.5f)
                close()
            }
        }
    }

    val Check: ImageVector by lazy {
        strokeIcon("Check") {
            strokePath(strokeWidth = 2.2f) {
                moveTo(5.5f, 12.5f)
                lineTo(10f, 17f)
                lineTo(18.5f, 7.5f)
            }
        }
    }

    val Person: ImageVector by lazy {
        strokeIcon("Person") {
            strokePath {
                moveTo(12f, 5f)
                arcTo(3.5f, 3.5f, 0f, true, false, 12f, 12f)
                arcTo(3.5f, 3.5f, 0f, true, false, 12f, 5f)
                moveTo(5.5f, 19.5f)
                curveTo(5.8f, 16.1f, 8.6f, 14f, 12f, 14f)
                curveTo(15.4f, 14f, 18.2f, 16.1f, 18.5f, 19.5f)
            }
        }
    }

    val Download: ImageVector by lazy {
        strokeIcon("Download") {
            strokePath {
                moveTo(12f, 4f)
                verticalLineTo(15f)
                moveTo(7.5f, 11f)
                lineTo(12f, 15.5f)
                lineTo(16.5f, 11f)
                moveTo(5f, 19f)
                horizontalLineTo(19f)
            }
        }
    }

    val ShieldCheck: ImageVector by lazy {
        strokeIcon("ShieldCheck") {
            strokePath {
                moveTo(12f, 3.5f)
                lineTo(19f, 6.2f)
                verticalLineTo(11.8f)
                curveTo(19f, 16.2f, 15.9f, 19.4f, 12f, 20.7f)
                curveTo(8.1f, 19.4f, 5f, 16.2f, 5f, 11.8f)
                verticalLineTo(6.2f)
                close()
                moveTo(9f, 12f)
                lineTo(11.2f, 14.2f)
                lineTo(15.2f, 10f)
            }
        }
    }
}
