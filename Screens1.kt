package com.accord.carhub

import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import java.util.Locale

enum class Route { HOME, BT, COMMANDS, AC, INFO, DETAILS, FAULTS, MEDIA, PRAYER, SETTINGS, DRIVE }

// ───────────────────────── الرئيسية ─────────────────────────
@Composable
fun HomeScreen(go: (Route) -> Unit) {
    val ctx = LocalContext.current
    val prefs = remember { Prefs(ctx) }
    val faults = Store.faultCodes
    val healthy = faults.isNullOrEmpty()
    val overlayOk = Build.VERSION.SDK_INT < 23 || Settings.canDrawOverlays(ctx)
    val connected = Store.btConnectedName != null

    Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Column(
            Modifier.weight(1f).fillMaxHeight(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                BluetoothGlyph(
                    Modifier.size(34.dp).clickable { go(Route.BT) },
                    if (connected) Cyan else Dim
                )
                Spacer(Modifier.weight(1f))
                Text("⚙️", fontSize = 28.sp, modifier = Modifier.clickable { go(Route.SETTINGS) })
            }
            Text("HONDA", color = Red, fontSize = 34.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 4.sp)
            Text("Accord 2011", color = Color.White, fontSize = 18.sp)
            Image(
                painterResource(R.drawable.car_home), null,
                Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(16.dp)),
                contentScale = ContentScale.Crop
            )
            GlowCard(Modifier.fillMaxWidth().height(64.dp), border = if (healthy) Green.copy(alpha = .6f) else Orange) {
                Row(Modifier.fillMaxSize().padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("حالة السيارة", color = Color.White, fontSize = 16.sp)
                            Spacer(Modifier.width(6.dp))
                            Text(if (healthy) "✅" else "⚠️", fontSize = 16.sp)
                        }
                        Text(
                            if (healthy) "جميع الأنظمة سليمة" else "يوجد ${faults!!.size} عطل",
                            color = if (healthy) Green else Orange, fontSize = 18.sp, fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Column(Modifier.weight(1.5f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            GlowCard(Modifier.fillMaxWidth().height(58.dp)) {
                Row(Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("👋", fontSize = 24.sp)
                    Spacer(Modifier.width(10.dp))
                    Text(Greeting.hello(prefs.userName), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.weight(1f))
                    Text(
                        when {
                            Store.btBusy -> "جاري الاتصال بالجوال..."
                            connected -> "📱 ${Store.btConnectedName}"
                            else -> "📱 غير متصل"
                        },
                        color = if (connected) Cyan else Dim, fontSize = 14.sp
                    )
                }
            }
            if (prefs.autoOpen && !overlayOk) {
                GlowCard(
                    Modifier.fillMaxWidth().height(44.dp), border = Orange,
                    onClick = {
                        safeStart(ctx, Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, android.net.Uri.parse("package:" + ctx.packageName)), "افتح إعدادات النظام يدوياً")
                    }
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("⚠️ فعّل «العرض فوق التطبيقات» ليفتح التطبيق تلقائياً مع تشغيل السيارة", color = Orange, fontSize = 13.sp)
                    }
                }
            }
            TileGrid(
                listOf(
                    TileDef("📊", "بيانات السيارة") { go(Route.INFO) },
                    TileDef("🔧", "الأعطال والحلول") { go(Route.FAULTS) },
                    TileDef("🚗", "التحكم المتقدم") { go(Route.DRIVE) },
                    TileDef("🤖", "المساعد الذكي", "(ذكاء اصطناعي)") { Store.aiPrefill = ""; Store.showAi = true },
                    TileDef("🎵", "الوسائط والصوت") { go(Route.MEDIA) },
                    TileDef("🕌", "مواقيت الصلاة") { go(Route.PRAYER) },
                    TileDef("❄️", "المكيف") { go(Route.AC) },
                    TileDef("🎛", "الأوامر") { go(Route.COMMANDS) }
                ),
                cols = 4,
                modifier = Modifier.weight(1f).fillMaxWidth()
            )
        }
    }
}

// ───────────────────────── البلوتوث ─────────────────────────
@Composable
fun BtPulse(active: Boolean, modifier: Modifier) {
    val t = rememberInfiniteTransition(label = "pulse")
    val s by t.animateFloat(0f, 1f, infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Restart), label = "s")
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            if (active) {
                val base = size.minDimension / 4
                for (k in 0..1) {
                    val f = (s + k * 0.5f) % 1f
                    drawCircle(Blue.copy(alpha = (1 - f) * 0.55f), base + f * base * 1.5f, center, style = Stroke(5f))
                }
            }
        }
        BluetoothGlyph(Modifier.fillMaxSize(0.45f), if (active) Cyan else Dim)
    }
}

@Composable
fun BluetoothScreen() {
    val ctx = LocalContext.current
    val prefs = remember { Prefs(ctx) }
    var auto by remember { mutableStateOf(prefs.autoConnect) }
    val devs = Bt.bonded(ctx)
    val connected = Store.btConnectedName != null

    ScreenFrame("البلوتوث") {
        Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            Column(Modifier.weight(1f).fillMaxHeight(), Arrangement.Center, Alignment.CenterHorizontally) {
                BtPulse(Store.btBusy || connected, Modifier.size(210.dp))
                Spacer(Modifier.height(10.dp))
                Text(
                    when {
                        Store.btBusy -> "جاري الاتصال بالجهاز..."
                        connected -> "متصل ✓"
                        else -> "غير متصل"
                    },
                    color = if (connected) Green else Color.White, fontSize = 20.sp, fontWeight = FontWeight.SemiBold
                )
            }
            Column(Modifier.weight(1.2f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (!Bt.hasPerm(ctx)) {
                    PrimaryButton("السماح باستخدام البلوتوث", Modifier.fillMaxWidth()) { (ctx as? MainActivity)?.requestPerms() }
                }
                LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(devs) { d ->
                        val isThis = d.address == Store.btConnectedAddr
                        val saved = d.address == prefs.deviceAddr
                        GlowCard(
                            Modifier.fillMaxWidth().height(76.dp), selected = saved, corner = 20.dp,
                            onClick = {
                                prefs.deviceAddr = d.address; prefs.deviceName = Bt.nameOf(d)
                                Store.manualDisconnect = false
                                Store.btBusy = true
                                Bt.connect(ctx, d)
                            }
                        ) {
                            Row(Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("📱", fontSize = 30.sp)
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(Bt.nameOf(d), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                    Text(
                                        when {
                                            isThis -> "✓ متصل"
                                            saved -> "الجهاز المفضّل للاتصال التلقائي"
                                            else -> "اضغط للاتصال وحفظه"
                                        },
                                        color = if (isThis) Green else Dim, fontSize = 13.sp
                                    )
                                }
                            }
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("اتصال تلقائي عند تشغيل السيارة", color = Color.White, fontSize = 15.sp, modifier = Modifier.weight(1f))
                    Switch(
                        auto, { auto = it; prefs.autoConnect = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = Green)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlineButton("🔗  قطع الاتصال", Modifier.weight(1f)) { Bt.disconnect(ctx) }
                    PrimaryButton("اتصال", Modifier.weight(1f)) {
                        val dev = devs.firstOrNull { it.address == prefs.deviceAddr }
                        if (dev != null) { Store.manualDisconnect = false; Store.btBusy = true; Bt.connect(ctx, dev) }
                        else toast(ctx, "اختر جهازاً من القائمة أولاً")
                    }
                }
                OutlineButton("إضافة جهاز جديد (إعدادات البلوتوث)", Modifier.fillMaxWidth(), Dim) {
                    safeStart(ctx, Intent(Settings.ACTION_BLUETOOTH_SETTINGS), "تعذر فتح إعدادات البلوتوث")
                }
            }
        }
    }
}

// ───────────────────────── الأوامر ─────────────────────────
@Composable
fun CommandsScreen(go: (Route) -> Unit) {
    val ctx = LocalContext.current
    val prefs = remember { Prefs(ctx) }
    var sport by remember { mutableStateOf(false) }
    var eco by remember { mutableStateOf(false) }
    var inLight by remember { mutableStateOf(false) }
    var exLight by remember { mutableStateOf(false) }

    ScreenFrame("الأوامر") {
        TileGrid(
            listOf(
                TileDef("🕌", "الصلاة") { go(Route.PRAYER) },
                TileDef("🌙", "القمر", "وضع الليل", Store.nightDim) {
                    Store.nightDim = !Store.nightDim; prefs.nightMode = Store.nightDim
                },
                TileDef("⏱", "العزم") { go(Route.DRIVE) },
                TileDef("❄️", "البرود") { go(Route.AC) },
                TileDef("🏁", "وضع القيادة الرياضية", null, sport) { sport = !sport; if (sport) eco = false },
                TileDef("🍃", "اقتصادي", "(وفير الوقود)", eco) { eco = !eco; if (eco) sport = false },
                TileDef("💡", "إضاءة داخلية", null, inLight) { inLight = !inLight },
                TileDef("🔦", "إضاءة خارجية", null, exLight) { exLight = !exLight }
            ),
            cols = 4, modifier = Modifier.fillMaxSize(), emojiSize = 38
        )
    }
}

// ───────────────────────── المكيف ─────────────────────────
@Composable
fun AcScreen() {
    var temp by remember { mutableIntStateOf(24) }
    var fan by remember { mutableIntStateOf(4) }
    var mode by remember { mutableIntStateOf(0) }
    var defrost by remember { mutableIntStateOf(-1) }

    ScreenFrame("المكيف") {
        Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            Column(Modifier.weight(1f).fillMaxHeight(), Arrangement.Center, Alignment.CenterHorizontally) {
                Box(Modifier.size(230.dp), contentAlignment = Alignment.Center) {
                    Canvas(Modifier.fillMaxSize()) {
                        val pad = 14f
                        val sz = Size(size.width - pad * 2, size.height - pad * 2)
                        drawArc(Color(0xFF16305F), 135f, 270f, false, Offset(pad, pad), sz, style = Stroke(22f, cap = StrokeCap.Round))
                        val frac = (temp - 16) / 14f
                        drawArc(Cyan, 135f, 270f * frac, false, Offset(pad, pad), sz, style = Stroke(22f, cap = StrokeCap.Round))
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("$temp°C", color = Color.White, fontSize = 46.sp, fontWeight = FontWeight.Bold)
                        Text("درجة الحرارة", color = Dim, fontSize = 14.sp)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(30.dp)) {
                    RoundBtn("−") { if (temp > 16) temp-- }
                    RoundBtn("+") { if (temp < 30) temp++ }
                }
            }
            Column(Modifier.weight(1.2f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                GlowCard(Modifier.fillMaxWidth().height(70.dp)) {
                    Row(Modifier.fillMaxSize().padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("🌀", fontSize = 28.sp)
                        Spacer(Modifier.width(12.dp))
                        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            for (i in 1..10) {
                                Box(
                                    Modifier.weight(1f).height(if (i <= fan) 30.dp else 22.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(if (i <= fan) Cyan else Color(0xFF223A66))
                                        .clickable { fan = i }
                                )
                            }
                        }
                    }
                }
                Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    val modes = listOf("🅰️" to "أوتوماتيك", "❄️" to "تبريد", "☀️" to "تدفئة")
                    modes.forEachIndexed { i, m ->
                        Tile(TileDef(m.first, m.second, null, mode == i) { mode = i }, Modifier.weight(1f).fillMaxHeight())
                    }
                }
                Row(Modifier.weight(0.8f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    val ds = listOf("🪟", "💨", "🌬", "🔆")
                    ds.forEachIndexed { i, e ->
                        Tile(TileDef(e, "", null, defrost == i) { defrost = if (defrost == i) -1 else i }, Modifier.weight(1f).fillMaxHeight())
                    }
                }
            }
        }
    }
}

@Composable
fun RoundBtn(text: String, onClick: () -> Unit) {
    GlowCard(Modifier.size(64.dp), corner = 32.dp, border = Cyan, onClick = onClick) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(text, color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        }
    }
}

fun fmt(pattern: String, vararg a: Any): String = String.format(Locale.US, pattern, *a)
