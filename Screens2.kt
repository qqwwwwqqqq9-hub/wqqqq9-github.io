package com.accord.carhub

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.net.Uri
import android.provider.MediaStore
import android.provider.Settings
import android.view.KeyEvent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

// ───────────────────────── معلومات السيارة ─────────────────────────
@Composable
fun InfoScreen(go: (Route) -> Unit) {
    val ctx = LocalContext.current
    val prefs = remember { Prefs(ctx) }
    val d = Store.shown(prefs.demo)
    val live = d.live || prefs.demo
    fun v(s: String) = if (live) s else "--"

    ScreenFrame("معلومات السيارة") {
        Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            GlowCard(Modifier.weight(1f).fillMaxHeight()) {
                Image(painterResource(R.drawable.car_info), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                Box(
                    Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC040A18))))
                )
                Column(Modifier.align(Alignment.BottomCenter).padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("هوندا أكورد 2011", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text(
                        if (d.live) "● بيانات مباشرة من السيارة" else if (prefs.demo) "● عرض تجريبي" else "○ لا يوجد اتصال OBD",
                        color = if (d.live) Green else Dim, fontSize = 13.sp
                    )
                }
            }
            Column(Modifier.weight(1.2f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                InfoRow("🏎", "السرعة الحالية", v("${d.speed} كم/س"), modifier = Modifier.weight(1f))
                InfoRow("🌡", "درجة حرارة المحرك", v("${d.coolant}°C"), if (live && d.coolant > 105) Red else Color.White, Modifier.weight(1f))
                InfoRow("🔋", "جهد البطارية", v(fmt("%.1f V", d.volts)), if (live && d.volts in 0.1..11.8) Orange else Color.White, Modifier.weight(1f))
                InfoRow("⛽", "مستوى الوقود", if (live && d.fuel >= 0) "${d.fuel}%" else "--", if (live && d.fuel in 0..15) Orange else Color.White, Modifier.weight(1f))
                InfoRow("🛣", "مسافة السيارة", fmt("%,d كم", prefs.odometer), modifier = Modifier.weight(1f))
                PrimaryButton("تفاصيل أكثر  ‹", Modifier.fillMaxWidth()) { go(Route.DETAILS) }
            }
        }
    }
}

// ───────────────────────── تفاصيل: الصيانة + موقف السيارة ─────────────────────────
@Composable
fun DetailsScreen() {
    val ctx = LocalContext.current
    val prefs = remember { Prefs(ctx) }
    var lastService by remember { mutableIntStateOf(prefs.lastServiceKm) }
    var parkTime by remember { mutableStateOf(prefs.parkTime) }
    val remaining = lastService + prefs.serviceInterval - prefs.odometer
    val fmtTime = SimpleDateFormat("d/M  h:mm a", Locale.US)

    ScreenFrame("تفاصيل السيارة") {
        Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            GlowCard(Modifier.weight(1f).fillMaxHeight()) {
                Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("🛢 صيانة تغيير الزيت", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text(
                        if (remaining >= 0) "باقي ${fmt("%,d", remaining)} كم على الصيانة"
                        else "تأخرت ${fmt("%,d", -remaining)} كم عن الصيانة",
                        color = if (remaining < 500) Orange else Green, fontSize = 18.sp, fontWeight = FontWeight.SemiBold
                    )
                    Text("آخر صيانة عند ${fmt("%,d", lastService)} كم", color = Dim, fontSize = 14.sp)
                    Text("المدة بين الصيانتين: ${fmt("%,d", prefs.serviceInterval)} كم (تعدّلها من الإعدادات)", color = Dim, fontSize = 13.sp)
                    Spacer(Modifier.weight(1f))
                    PrimaryButton("سجّلت تغيير الزيت الآن", Modifier.fillMaxWidth()) {
                        prefs.lastServiceKm = prefs.odometer; lastService = prefs.odometer
                    }
                }
            }
            GlowCard(Modifier.weight(1f).fillMaxHeight()) {
                Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("📍 وين وقّفت سيارتي", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text(
                        if (parkTime > 0) "آخر موقع محفوظ: ${fmtTime.format(Date(parkTime))}" else "ما فيه موقع محفوظ بعد",
                        color = Dim, fontSize = 15.sp
                    )
                    Text("يتحفظ تلقائياً عند إطفاء الشاشة", color = Dim, fontSize = 13.sp)
                    Spacer(Modifier.weight(1f))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlineButton("احفظ موقعي الآن", Modifier.weight(1f)) {
                            val l = Loc.last(ctx)
                            if (l == null) toast(ctx, "تعذر تحديد الموقع، فعّل الـGPS والإذن")
                            else {
                                prefs.parkLat = l.latitude.toFloat(); prefs.parkLon = l.longitude.toFloat()
                                prefs.parkTime = System.currentTimeMillis(); parkTime = prefs.parkTime
                            }
                        }
                        PrimaryButton("خذني للموقف", Modifier.weight(1f)) {
                            if (parkTime == 0L) toast(ctx, "ما فيه موقع محفوظ")
                            else safeStart(
                                ctx,
                                Intent(Intent.ACTION_VIEW, Uri.parse("geo:${prefs.parkLat},${prefs.parkLon}?q=${prefs.parkLat},${prefs.parkLon}(موقف السيارة)")),
                                "ما فيه تطبيق خرائط"
                            )
                        }
                    }
                }
            }
        }
    }
}

// ───────────────────────── الأعطال والحلول ─────────────────────────
@Composable
fun FaultsScreen() {
    val ctx = LocalContext.current
    val prefs = remember { Prefs(ctx) }
    val codes = Store.faultCodes
    val noFaults = codes != null && codes.isEmpty() || (codes == null && prefs.demo && !Store.obd.live)

    ScreenFrame("الأعطال والحلول") {
        Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Column(Modifier.weight(1f).fillMaxHeight(), Arrangement.Center, Alignment.CenterHorizontally) {
                Text("🛠", fontSize = 64.sp)
                Spacer(Modifier.height(8.dp))
                when {
                    noFaults -> Text("✅ لا توجد أعطال حالياً", color = Green, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    codes == null -> Text("اضغط «فحص الأعطال»", color = Dim, fontSize = 20.sp)
                    else -> {
                        Text("⚠️ يوجد ${codes.size} عطل", color = Orange, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Text(codes.joinToString("  ·  "), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                }
                if (Store.faultMsg.isNotEmpty()) Text(Store.faultMsg, color = Orange, fontSize = 14.sp, textAlign = TextAlign.Center)
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    PrimaryButton("فحص الأعطال", Modifier.weight(1f)) {
                        if (Store.obd.live) { Store.faultMsg = ""; Obd.wantScan = true }
                        else Store.faultMsg = "وصّل جهاز OBD2 (ELM327) واختره من الإعدادات"
                    }
                    OutlineButton("مسح الأعطال", Modifier.weight(1f), Orange) {
                        if (Store.obd.live) Obd.wantClear = true
                        else Store.faultMsg = "وصّل جهاز OBD2 (ELM327) واختره من الإعدادات"
                    }
                }
            }
            Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("في حال وجود عطل:", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                GlowCard(Modifier.fillMaxWidth().weight(1f)) {
                    Row(Modifier.fillMaxSize().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("🤖", fontSize = 56.sp)
                        Spacer(Modifier.width(12.dp))
                        Text(
                            "مرحباً، أنا مساعدك الذكي. يمكنك وصف المشكلة وسأعطيك الحل بالتفصيل.",
                            color = Color.White, fontSize = 16.sp
                        )
                    }
                }
                PrimaryButton("🎙  اسأل الذكاء الاصطناعي", Modifier.fillMaxWidth()) {
                    Store.aiPrefill =
                        if (!codes.isNullOrEmpty()) "سيارتي هوندا أكورد 2011 وطلعت فيها الأكواد: ${codes.joinToString(", ")}. اشرح لي المشكلة والحل." else ""
                    Store.showAi = true
                }
            }
        }
    }
}

// ───────────────────────── الوسائط والصوت ─────────────────────────
@Composable
fun MediaScreen(go: (Route) -> Unit) {
    val ctx = LocalContext.current
    var playing by remember { mutableStateOf(true) }
    val am = remember { ctx.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    val maxV = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
    var vol by remember { mutableFloatStateOf(am.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat()) }

    ScreenFrame("صوتيات ووسائط") {
        Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            GlowCard(Modifier.weight(1f).fillMaxHeight()) {
                Column(Modifier.fillMaxSize().padding(14.dp), Arrangement.Center, Alignment.CenterHorizontally) {
                    Text("🎵", fontSize = 70.sp)
                    Text("الموسيقى عبر البلوتوث", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text(Store.btConnectedName ?: "لا يوجد جوال متصل", color = Dim, fontSize = 14.sp)
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        RoundBtn("⏮") { mediaKey(ctx, KeyEvent.KEYCODE_MEDIA_PREVIOUS) }
                        RoundBtn(if (playing) "⏸" else "▶") {
                            playing = !playing; mediaKey(ctx, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
                        }
                        RoundBtn("⏭") { mediaKey(ctx, KeyEvent.KEYCODE_MEDIA_NEXT) }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("🔊", fontSize = 20.sp)
                        Slider(
                            vol, { vol = it; am.setStreamVolume(AudioManager.STREAM_MUSIC, it.toInt(), 0) },
                            valueRange = 0f..maxV.toFloat(),
                            colors = SliderDefaults.colors(thumbColor = Cyan, activeTrackColor = Cyan),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
            TileGrid(
                listOf(
                    TileDef("📻", "راديو") {
                        launchAny(ctx, listOf("com.microntek.radio", "com.syu.radio", "com.android.fmradio", "com.mediatek.fmradio", "com.qualcomm.fmradio", "com.hct.radio"), "ما لقيت تطبيق راديو على الشاشة")
                    },
                    TileDef("🎶", "موسيقى الهاتف") {
                        safeStart(ctx, Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_MUSIC), "ما فيه مشغل موسيقى")
                    },
                    TileDef("🔌", "USB") {
                        safeStart(ctx, Intent(Intent.ACTION_GET_CONTENT).setType("audio/*"), "ما فيه مدير ملفات")
                    },
                    TileDef("📶", "بلوتوث") { go(Route.BT) }
                ),
                cols = 2, modifier = Modifier.weight(1f).fillMaxHeight()
            )
        }
    }
}

// ───────────────────────── مواقيت الصلاة ─────────────────────────
@Composable
fun PrayerScreen() {
    val ctx = LocalContext.current
    val prefs = remember { Prefs(ctx) }
    var now by remember { mutableStateOf(Calendar.getInstance()) }
    var alert by remember { mutableStateOf(prefs.prayerAlert) }
    var place by remember { mutableStateOf(prefs.placeName) }

    LaunchedEffect(Unit) {
        Loc.last(ctx)?.let {
            prefs.lat = it.latitude.toFloat(); prefs.lon = it.longitude.toFloat()
            prefs.placeName = "موقعك الحالي"; place = prefs.placeName
        }
        while (true) { delay(15000); now = Calendar.getInstance() }
    }

    val lat = prefs.lat.toDouble(); val lon = prefs.lon.toDouble()
    val times = Prayer.times(now, lat, lon)
    val next = Prayer.next(lat, lon, now)
    val mins = ((next.time.timeInMillis - now.timeInMillis) / 60000).toInt().coerceAtLeast(0)
    val f = SimpleDateFormat("h:mm a", Locale.US)

    ScreenFrame("مواقيت الصلاة") {
        Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            GlowCard(Modifier.weight(1f).fillMaxHeight()) {
                Image(painterResource(R.drawable.mosque), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xDD040A18)))))
                Column(Modifier.align(Alignment.BottomCenter).padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(next.name, color = Orange, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    Text(f.format(next.time.time), color = Color.White, fontSize = 40.sp, fontWeight = FontWeight.Bold)
                    Text(
                        if (mins >= 60) "بعد ${mins / 60} ساعة و ${mins % 60} دقيقة" else "بعد $mins دقيقة",
                        color = Dim, fontSize = 15.sp
                    )
                    Text("📍 $place", color = Dim, fontSize = 12.sp)
                }
            }
            Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                for (p in times.reversed()) {
                    val isNext = p.name == next.name
                    GlowCard(Modifier.fillMaxWidth().weight(1f), selected = isNext, corner = 14.dp) {
                        Row(Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(p.name, color = if (isNext) Cyan else Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.weight(1f))
                            Text(f.format(p.time.time), color = if (isNext) Cyan else Color.White, fontSize = 18.sp)
                        }
                    }
                }
                OutlineButton(if (alert) "🔔  تنبيه الصلاة: مفعّل" else "🔕  تنبيه الصلاة: متوقف", Modifier.fillMaxWidth()) {
                    alert = !alert; prefs.prayerAlert = alert
                }
            }
        }
    }
}

// ───────────────────────── شاشة القيادة المتقدمة ─────────────────────────
@Composable
fun GaugeArc(frac: Float, color: Color, modifier: Modifier, redFrom: Float = 2f, content: @Composable () -> Unit) {
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val pad = 16f
            val sz = Size(size.width - pad * 2, size.height - pad * 2)
            drawArc(Color(0xFF16305F), 135f, 270f, false, Offset(pad, pad), sz, style = Stroke(16f, cap = StrokeCap.Round))
            val f = frac.coerceIn(0f, 1f)
            drawArc(if (f >= redFrom) Red else color, 135f, 270f * f, false, Offset(pad, pad), sz, style = Stroke(16f, cap = StrokeCap.Round))
            // علامات
            val r1 = size.minDimension / 2 - pad - 22f
            val r2 = r1 - 12f
            for (k in 0..8) {
                val a = Math.toRadians((135 + 270.0 * k / 8))
                drawLine(
                    if (k / 8f >= redFrom) Red else Color(0xFF6C8FD1),
                    Offset(center.x + (r1 * cos(a)).toFloat(), center.y + (r1 * sin(a)).toFloat()),
                    Offset(center.x + (r2 * cos(a)).toFloat(), center.y + (r2 * sin(a)).toFloat()),
                    strokeWidth = 4f
                )
            }
        }
        content()
    }
}

@Composable
fun DriveScreen() {
    val ctx = LocalContext.current
    val prefs = remember { Prefs(ctx) }
    val d = Store.shown(prefs.demo)
    val live = d.live || prefs.demo
    val warm = d.coolant >= 60

    ScreenFrame("شاشة القيادة المتقدمة") {
        Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            GaugeArc(d.rpm / 8000f, Cyan, Modifier.weight(1.3f).fillMaxHeight(), redFrom = 0.75f) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(if (live) "${d.speed}" else "--", color = Color.White, fontSize = 64.sp, fontWeight = FontWeight.Bold)
                    Text("km/h", color = Color.White, fontSize = 20.sp)
                    Text("× 1000 RPM", color = Dim, fontSize = 11.sp)
                    Text("P", color = Red, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                }
            }
            Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GaugeArc(d.rpm / 8000f, Blue, Modifier.weight(1f).fillMaxHeight(), redFrom = 0.75f) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("RPM", color = Dim, fontSize = 12.sp)
                            Text(if (live) "${d.rpm}" else "--", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    GaugeArc(((d.coolant - 40) / 100f), Cyan, Modifier.weight(1f).fillMaxHeight(), redFrom = 0.65f) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Temp", color = Dim, fontSize = 12.sp)
                            Text(if (live) "${d.coolant}°C" else "--", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                OutlineButton(
                    if (!live) "بانتظار الاتصال بالسيارة" else if (warm) "🚀  جاهز للانطلاق" else "🔥  المحرك يسخن...",
                    Modifier.fillMaxWidth(), if (live && warm) Orange else Dim
                ) {}
            }
        }
    }
}
