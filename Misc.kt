package com.accord.carhub

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.location.Location
import android.location.LocationManager
import android.media.AudioManager
import android.view.KeyEvent
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke

object Loc {
    @SuppressLint("MissingPermission")
    fun last(ctx: Context): Location? = try {
        val lm = ctx.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        var best: Location? = null
        for (p in lm.getProviders(true)) {
            val l = lm.getLastKnownLocation(p) ?: continue
            if (best == null || l.time > best.time) best = l
        }
        best
    } catch (e: Exception) { null }
}

fun mediaKey(ctx: Context, code: Int) {
    val am = ctx.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    am.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, code))
    am.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, code))
}

/** يفتح أول تطبيق متوفر من القائمة، وإلا يعرض رسالة */
fun launchAny(ctx: Context, packages: List<String>, failMsg: String) {
    for (p in packages) {
        val i = ctx.packageManager.getLaunchIntentForPackage(p)
        if (i != null) { ctx.startActivity(i); return }
    }
    Toast.makeText(ctx, failMsg, Toast.LENGTH_LONG).show()
}

fun toast(ctx: Context, msg: String) = Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show()

fun safeStart(ctx: Context, i: Intent, failMsg: String) {
    try { ctx.startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (e: Exception) { toast(ctx, failMsg) }
}

/** رمز البلوتوث مرسوم */
@Composable
fun BluetoothGlyph(modifier: Modifier, color: Color) {
    Box(modifier) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width; val h = size.height
            fun p(x: Float, y: Float) = Offset(w * x, h * y)
            val path = Path().apply {
                moveTo(p(0.25f, 0.30f).x, p(0.25f, 0.30f).y)
                lineTo(p(0.75f, 0.72f).x, p(0.75f, 0.72f).y)
                lineTo(p(0.50f, 0.95f).x, p(0.50f, 0.95f).y)
                lineTo(p(0.50f, 0.05f).x, p(0.50f, 0.05f).y)
                lineTo(p(0.75f, 0.28f).x, p(0.75f, 0.28f).y)
                lineTo(p(0.25f, 0.70f).x, p(0.25f, 0.70f).y)
            }
            drawPath(path, color, style = Stroke(width = w * 0.08f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}
