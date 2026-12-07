package com.example.lunar

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.*
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider

private val GOLD = ColorProvider(Color(0xFFFFD54F))
private val CREAM = ColorProvider(Color(0xFFFFF8E1))
private val SOFT = ColorProvider(Color(0xFFFFE082))
private val WHITE = ColorProvider(Color(0xFFFFFFFF))

private fun st(c: ColorProvider, size: Float, bold: Boolean = false) =
    TextStyle(color = c, fontSize = size.sp,
        fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal)

class TetCountdownAppWidget : GlanceAppWidget() {
    override val sizeMode = SizeMode.Responsive(
        setOf(DpSize(50.dp, 50.dp), DpSize(110.dp, 50.dp), DpSize(200.dp, 60.dp))
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val t = tetInfo()
        provideContent {
            val w = LocalSize.current.width.value
            Box(GlanceModifier.fillMaxSize().background(ImageProvider(R.drawable.tet_bg))) {
                when {
                    w < 110f -> Tiny1x1TetLayout(t)
                    w < 200f -> CompactTetLayout(t)
                    else -> WideTetLayout(t)
                }
            }
        }
    }
}

@Composable
private fun Mai(size: Int, align: Alignment, alpha: Boolean = false) {
    Box(GlanceModifier.fillMaxSize().padding(3.dp), contentAlignment = align) {
        Image(ImageProvider(R.drawable.ic_mai), null, GlanceModifier.size(size.dp))
    }
}

@Composable
private fun Tiny1x1TetLayout(t: Tet) {
    Mai(16, Alignment.TopEnd)
    Column(GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically,
        horizontalAlignment = Alignment.CenterHorizontally) {
        Text(if (t.days == 0) "Chúc mừng" else "Còn", style = st(CREAM, 10f, true))
        Text(if (t.days == 0) "Tết" else t.days.toString(), style = st(GOLD, 28f, true))
    }
}

@Composable
private fun CompactTetLayout(t: Tet) {
    Mai(22, Alignment.TopEnd)
    Mai(18, Alignment.BottomStart)
    Column(GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically,
        horizontalAlignment = Alignment.CenterHorizontally) {
        Text(if (t.days == 0) "Chúc mừng năm mới" else "Còn", style = st(CREAM, 12f, true))
        Text(if (t.days == 0) "Tết" else t.days.toString(), style = st(GOLD, 36f, true))
        if (t.days != 0) Text("ngày", style = st(CREAM, 12f))
    }
}

@Composable
private fun WideTetLayout(t: Tet) {
    Mai(34, Alignment.TopEnd)
    Mai(26, Alignment.BottomEnd)
    Mai(20, Alignment.TopStart)
    Row(GlanceModifier.fillMaxSize().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(GlanceModifier.size(64.dp).background(ImageProvider(R.drawable.tile_bg)),
            verticalAlignment = Alignment.CenterVertically,
            horizontalAlignment = Alignment.CenterHorizontally) {
            Text(if (t.days == 0) "Tết" else t.days.toString(), style = st(GOLD, 28f, true))
            Text(if (t.days == 0) "MÙNG 1" else "NGÀY", style = st(CREAM, 9f, true))
        }
        Spacer(GlanceModifier.width(10.dp))
        Column {
            Text(if (t.days == 0) "✦ CHÚC MỪNG NĂM MỚI" else "✦ ĐẾM NGƯỢC TẾT", style = st(SOFT, 11f, true))
            Text("Tết ${t.year}", style = st(WHITE, 18f, true))
            Text("Mùng 1 Tết: ${t.solar}", style = st(CREAM, 12f))
        }
    }
}

class TetCountdownReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = TetCountdownAppWidget()

    override fun onUpdate(
        context: Context,
        appWidgetManager: android.appwidget.AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        Midnight.schedule(context)
        super.onUpdate(context, appWidgetManager, appWidgetIds)
    }
}
