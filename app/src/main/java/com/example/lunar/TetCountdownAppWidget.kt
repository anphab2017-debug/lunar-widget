package com.example.lunar

import android.appwidget.AppWidgetManager
import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.ActionParameters
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.*
import androidx.glance.state.GlanceStateDefinition
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import kotlinx.coroutines.delay

private val GOLD = ColorProvider(Color(0xFFFFD54F))
private val CREAM = ColorProvider(Color(0xFFFFF8E1))
private val SOFT = ColorProvider(Color(0xFFFFE082))
private val WHITE = ColorProvider(Color(0xFFFFFFFF))

private val KEY_STAGE = intPreferencesKey("bloom_stage")
private val KEY_START = longPreferencesKey("bloom_start")
private const val MAX_STAGE = 8
private const val FRAME_MS = 150L
private val FACTOR = floatArrayOf(0.5f, 0.8f, 0.7f, 1.0f, 0.85f, 1.2f, 1.0f)

private fun st(c: ColorProvider, size: Float, bold: Boolean = false) =
    TextStyle(color = c, fontSize = size.sp,
        fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal)

class TetCountdownAppWidget : GlanceAppWidget() {
    override val stateDefinition: GlanceStateDefinition<*> = PreferencesGlanceStateDefinition

    override val sizeMode = SizeMode.Responsive(
        setOf(DpSize(50.dp, 50.dp), DpSize(110.dp, 50.dp), DpSize(200.dp, 60.dp))
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val t = tetInfo()
        provideContent {
            val prefs = currentState<Preferences>()
            val running = System.currentTimeMillis() - (prefs[KEY_START] ?: 0L) < 3000L
            val stage = if (running) (prefs[KEY_STAGE] ?: MAX_STAGE) else MAX_STAGE
            val w = LocalSize.current.width.value
            Box(
                GlanceModifier.fillMaxSize()
                    .background(ImageProvider(R.drawable.tet_bg))
                    .clickable(actionRunCallback<BloomAction>())
            ) {
                when {
                    w < 110f -> Tiny1x1TetLayout(t, stage)
                    w < 200f -> CompactTetLayout(t, stage)
                    else -> WideTetLayout(t, stage)
                }
            }
        }
    }
}

class BloomAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val widget = TetCountdownAppWidget()
        var skip = false
        updateAppWidgetState(context, glanceId) { p ->
            val now = System.currentTimeMillis()
            if (now - (p[KEY_START] ?: 0L) < 2500L) {
                skip = true
            } else {
                p[KEY_START] = now
                p[KEY_STAGE] = 0
            }
        }
        if (skip) return
        widget.update(context, glanceId)
        for (s in 1..MAX_STAGE) {
            delay(FRAME_MS)
            updateAppWidgetState(context, glanceId) { it[KEY_STAGE] = s }
            widget.update(context, glanceId)
        }
    }
}

// order: bông nào nở sau (lệch khung) để nở lần lượt
@Composable
private fun Mai(base: Int, align: Alignment, stage: Int, order: Int) {
    val s = (stage - order).coerceIn(0, 6)
    val res = when {
        s <= 1 -> R.drawable.ic_mai_bud
        s <= 3 -> R.drawable.ic_mai_half
        else -> R.drawable.ic_mai
    }
    Box(GlanceModifier.fillMaxSize().padding(3.dp), contentAlignment = align) {
        Image(ImageProvider(res), null, GlanceModifier.size((base * FACTOR[s]).dp))
    }
}

@Composable
private fun Tiny1x1TetLayout(t: Tet, stage: Int) {
    Mai(16, Alignment.TopEnd, stage, 0)
    Column(GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically,
        horizontalAlignment = Alignment.CenterHorizontally) {
        Text(if (t.days == 0) "Chúc mừng" else "Còn", style = st(CREAM, 10f, true))
        Text(if (t.days == 0) "Tết" else t.days.toString(), style = st(GOLD, 28f, true))
    }
}

@Composable
private fun CompactTetLayout(t: Tet, stage: Int) {
    Mai(22, Alignment.TopEnd, stage, 0)
    Mai(18, Alignment.BottomStart, stage, 2)
    Column(GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically,
        horizontalAlignment = Alignment.CenterHorizontally) {
        Text(if (t.days == 0) "Chúc mừng năm mới" else "Còn", style = st(CREAM, 12f, true))
        Text(if (t.days == 0) "Tết" else t.days.toString(), style = st(GOLD, 36f, true))
        if (t.days != 0) Text("ngày", style = st(CREAM, 12f))
    }
}

@Composable
private fun WideTetLayout(t: Tet, stage: Int) {
    Mai(34, Alignment.TopEnd, stage, 0)
    Mai(26, Alignment.BottomEnd, stage, 1)
    Mai(20, Alignment.TopStart, stage, 2)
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
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        Midnight.schedule(context)
        super.onUpdate(context, appWidgetManager, appWidgetIds)
    }
}
