package com.accord.carhub

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SettingRow(emoji: String, title: String, sub: String? = null, onClick: (() -> Unit)? = null, trailing: @Composable () -> Unit = {}) {
    GlowCard(Modifier.fillMaxWidth().height(62.dp), corner = 14.dp, onClick = onClick) {
        Row(Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(emoji, fontSize = 22.sp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = Color.White, fontSize = 17.sp)
                sub?.let { Text(it, color = Dim, fontSize = 12.sp) }
            }
            trailing()
        }
    }
}

@Composable
fun SwitchRow(emoji: String, title: String, sub: String? = null, value: Boolean, onChange: (Boolean) -> Unit) {
    SettingRow(emoji, title, sub, onClick = { onChange(!value) }) {
        Switch(value, onChange, colors = SwitchDefaults.colors(checkedTrackColor = Green))
    }
}

@Composable
fun Field(value: String, onChange: (String) -> Unit, label: String, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value, onChange, modifier, singleLine = true,
        label = { Text(label, color = Dim) },
        textStyle = TextStyle(color = Color.White, fontSize = 17.sp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White, unfocusedTextColor = Color.White,
            focusedBorderColor = Cyan, unfocusedBorderColor = Line, cursorColor = Cyan
        )
    )
}

@Composable
fun SettingsScreen() {
    val ctx = LocalContext.current
    val prefs = remember { Prefs(ctx) }
    var name by remember { mutableStateOf(prefs.userName) }
    var autoOpen by remember { mutableStateOf(prefs.autoOpen) }
    var autoConn by remember { mutableStateOf(prefs.autoConnect) }
    var voice by remember { mutableStateOf(prefs.welcomeVoice) }
    var prayer by remember { mutableStateOf(prefs.prayerAlert) }
    var speedOn by remember { mutableStateOf(prefs.speedAlert) }
    var limit by remember { mutableStateOf(prefs.speedLimit.toString()) }
    var demo by remember { mutableStateOf(prefs.demo) }
    var odo by remember { mutableStateOf(prefs.odometer.toString()) }
    var interval by remember { mutableStateOf(prefs.serviceInterval.toString()) }
    var key by remember { mutableStateOf(prefs.apiKey) }
    var carOpen by remember { mutableStateOf(false) }
    var obdPick by remember { mutableStateOf(false) }
    var obdName by remember { mutableStateOf(prefs.obdName) }
    var night by remember { mutableStateOf(Store.nightDim) }

    ScreenFrame("الإعدادات") {
        LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                SettingRow("🔊", "إعدادات الصوت", onClick = {
                    safeStart(ctx, Intent(Settings.ACTION_SOUND_SETTINGS), "تعذر فتح إعدادات الصوت")
                })
            }
            item { SettingRow("🌐", "لغة التطبيق") { Text("العربية", color = Dim, fontSize = 15.sp) } }
            item {
                SwitchRow("🌙", "وضع الليل", value = night) {
                    night = it; Store.nightDim = it; prefs.nightMode = it
                }
            }

            item { Text("التشغيل التلقائي والترحيب", color = Cyan, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp)) }
            item {
                Field(name, { name = it; prefs.userName = it }, "اسمك (يظهر في الترحيب)", Modifier.fillMaxWidth())
            }
            item {
                SwitchRow("🚀", "فتح التطبيق تلقائياً", "عند تشغيل الشاشة أو السيارة", autoOpen) { autoOpen = it; prefs.autoOpen = it }
            }
            item {
                val ok = Build.VERSION.SDK_INT < 23 || Settings.canDrawOverlays(ctx)
                SettingRow(
                    if (ok) "✅" else "⚠️", "إذن العرض فوق التطبيقات",
                    if (ok) "مفعّل — الفتح التلقائي يشتغل" else "مطلوب للفتح التلقائي، اضغط للتفعيل",
                    onClick = {
                        safeStart(ctx, Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + ctx.packageName)), "افتح إعدادات النظام يدوياً")
                    }
                )
            }
            item {
                SwitchRow("📶", "اتصال بلوتوث تلقائي", Prefs(ctx).deviceName.ifEmpty { "اختر الجوال من شاشة البلوتوث" }, autoConn) {
                    autoConn = it; prefs.autoConnect = it
                }
            }
            item { SwitchRow("🗣", "ترحيب صوتي", value = voice) { voice = it; prefs.welcomeVoice = it } }
            item { SwitchRow("🕌", "تنبيه الصلاة صوتياً", value = prayer) { prayer = it; prefs.prayerAlert = it } }

            item { Text("السيارة", color = Cyan, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp)) }
            item {
                SettingRow("🚗", "إعدادات السيارة", "العداد، الصيانة، جهاز OBD2", onClick = { carOpen = !carOpen }) {
                    Text(if (carOpen) "▲" else "▼", color = Dim)
                }
            }
            if (carOpen) {
                item { Field(odo, { odo = it.filter(Char::isDigit); odo.toIntOrNull()?.let { v -> prefs.odometer = v } }, "عداد المسافة (كم)", Modifier.fillMaxWidth()) }
                item { Field(interval, { interval = it.filter(Char::isDigit); interval.toIntOrNull()?.let { v -> prefs.serviceInterval = v } }, "المدة بين صيانة الزيت (كم)", Modifier.fillMaxWidth()) }
                item {
                    SettingRow("🔌", "جهاز OBD2 (ELM327)", obdName.ifEmpty { "غير محدد — اضغط للاختيار" }, onClick = { obdPick = !obdPick })
                }
                if (obdPick) {
                    val devs = Bt.bonded(ctx)
                    if (devs.isEmpty()) item { Text("اقرن جهاز OBD2 من إعدادات البلوتوث أولاً", color = Orange, fontSize = 14.sp) }
                    for (d in devs) item {
                        SettingRow("🔹", Bt.nameOf(d), onClick = {
                            prefs.obdAddr = d.address; prefs.obdName = Bt.nameOf(d); obdName = prefs.obdName
                            obdPick = false
                            Thread { Obd.restart(ctx) }.start()
                        })
                    }
                }
                item { SwitchRow("🧪", "وضع العرض التجريبي", "يعرض أرقام تجريبية لو ما فيه OBD", demo) { demo = it; prefs.demo = it } }
                item { SwitchRow("⚡", "تنبيه السرعة", "تنبيه صوتي عند تجاوز الحد (يحتاج OBD)", speedOn) { speedOn = it; prefs.speedAlert = it } }
                item {
                    Field(limit, { limit = it.filter(Char::isDigit); limit.toIntOrNull()?.let { v -> prefs.speedLimit = v } }, "حد السرعة (كم/س)", Modifier.fillMaxWidth())
                }
            }

            item { Text("المساعد الذكي", color = Cyan, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp)) }
            item { Field(key, { key = it; prefs.apiKey = it }, "مفتاح API (من console.anthropic.com)", Modifier.fillMaxWidth()) }

            item { Spacer(Modifier.height(4.dp)) }
            item {
                SettingRow("🔄", "تحديث التطبيق", "الإصدار الحالي 1.0 — التحديث يدوي", onClick = { toast(ctx, "الإصدار الحالي 1.0") })
            }
            item { SettingRow("ℹ️", "معلومات التطبيق", "هوندا أكورد 2011 — شاشة السيارة") }
            item {
                OutlineButton("↻  إعادة تعيين الإعدادات", Modifier.fillMaxWidth(), Orange) {
                    prefs.clear(); Store.nightDim = false; night = false
                    name = ""; autoOpen = true; autoConn = true; voice = true; prayer = true; speedOn = false
                    demo = true; obdName = ""; key = ""
                    toast(ctx, "تمت إعادة التعيين")
                }
            }
            item { Spacer(Modifier.height(20.dp)) }
        }
    }
}
