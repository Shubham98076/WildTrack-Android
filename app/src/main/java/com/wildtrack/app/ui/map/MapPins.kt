package com.wildtrack.app.ui.map

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.GradientDrawable
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.PathParser
import com.wildtrack.app.data.MapGroup
import com.wildtrack.app.ui.common.fa
import org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.MapTileIndex
import kotlin.math.sqrt

/** The map's teardrop pin, in the group's colour with its white icon (.pin in style.css) */
class Pin(val drawable: BitmapDrawable, val anchorV: Float)

private val pinCache = HashMap<String, Pin>()

fun pinFor(context: Context, group: MapGroup, selected: Boolean): Pin = pinCache.getOrPut("${group.name}-$selected") {
    val d = context.resources.displayMetrics.density
    val side = (if (selected) 30f * 1.25f else 30f) * d     // the website's 30 px square, turned 45°
    val r = side / 2f
    val tip = r * sqrt(2f)                                   // the sharp corner, under the circle
    val pad = 5f * d                                         // room for the white rim and the shadow
    val w = (side + 2 * pad).toInt()
    val h = (r + tip + 2 * pad).toInt()
    val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val cx = w / 2f
    val cy = pad + r
    val c45 = r * 0.70710677f
    val shape = Path().apply {
        moveTo(cx, cy + tip)
        lineTo(cx + c45, cy + c45)
        arcTo(RectF(cx - r, cy - r, cx + r, cy + r), 45f, -270f)
        close()
    }
    val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = group.color.toArgb()
        style = Paint.Style.FILL
        setShadowLayer(3f * d, 0f, 2f * d, 0x59000000)
    }
    canvas.drawPath(shape, fill)
    canvas.drawPath(shape, Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        style = Paint.Style.STROKE
        strokeWidth = 2f * d
    })
    // the group's icon, white and upright in the middle of the circle
    val icon = group.fa
    val iconPath = PathParser.createPathFromPathData(icon.path)
    val iconH = (if (selected) 15f else 12f) * d
    val k = iconH / icon.height
    iconPath.transform(Matrix().apply {
        setScale(k, k)
        postTranslate(cx - icon.width * k / 2f, cy - iconH / 2f)
    })
    canvas.drawPath(iconPath, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.WHITE })
    Pin(BitmapDrawable(context.resources, bitmap), (cy + tip) / h)
}

/** The blue "you are here" dot after Locate Me */
fun liveDot(context: Context): GradientDrawable {
    val d = context.resources.displayMetrics.density
    return GradientDrawable().apply {
        shape = GradientDrawable.OVAL
        setColor(0xFF2563EB.toInt())
        setStroke((3 * d).toInt(), android.graphics.Color.WHITE)
        setSize((18 * d).toInt(), (18 * d).toInt())
    }
}

/** The website's three map styles: Street (OpenStreetMap), Satellite and Topographic (Esri) */
enum class BaseMap(val label: String, val credit: String) {
    Street("Street", "© OpenStreetMap contributors"),
    Satellite("Satellite", "© Esri"),
    Topographic("Topographic", "© Esri");

    val tiles get() = when (this) {
        Street -> TileSourceFactory.MAPNIK
        Satellite -> esriSatellite
        Topographic -> esriTopo
    }
}

private fun esri(name: String, service: String) = object : OnlineTileSourceBase(
    name, 0, 19, 256, ".jpg", arrayOf("https://server.arcgisonline.com/ArcGIS/rest/services/$service/MapServer/tile/"),
) {
    override fun getTileURLString(pMapTileIndex: Long): String =
        baseUrl + "${MapTileIndex.getZoom(pMapTileIndex)}/${MapTileIndex.getY(pMapTileIndex)}/${MapTileIndex.getX(pMapTileIndex)}"
}

private val esriSatellite = esri("EsriWorldImagery", "World_Imagery")
private val esriTopo = esri("EsriWorldTopo", "World_Topo_Map")
