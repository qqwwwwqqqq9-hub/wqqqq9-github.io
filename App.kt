package com.accord.carhub

import android.content.ActivityNotFoundException
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun CarHubApp() {
    val ctx = LocalContext.current
    val prefs = remember { Prefs(ctx) }
    var route by remember { mutableStateOf(Route.HOME) }
    val go: (Route) -> Unit = { route = it }

    LaunchedEffect(Unit) {
        Store.nightDim = prefs.nightMode
        while (true) { Bt.refresh(ctx); delay(3000) }
    }
    LaunchedEffect(Store.showWelcome) {
        if (Store.showWelcome) {
            if (prefs.welcomeVoice) Speaker.say(ctx, Greeting.spoken(prefs.userName))
            delay(6000)
            Store.showWelcome = false
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Bg2, Bg1)))) {
            Row(Modifier.fillMaxSize()) {
                NavRail(route, go)
                Box(Modifier.weight(1f).fillMaxHeight().padding(horizontal = 18.dp, vertical = 14.dp)) {
                    when (route) {
                        Route.HOME -> HomeScreen(go)
                        Route.BT -> BluetoothScreen()
                        Route.COMMANDS -> CommandsScreen(go)
                        Route.AC -> AcScreen()
                        Route.INFO -> InfoScreen(go)
                        Route.DETAILS -> DetailsScreen()
                        Route.FAULTS -> FaultsScreen()
                        Route.MEDIA -> MediaScreen(go)
                        Route.PRAYER -> PrayerScreen()
                        Route.SETTINGS -> SettingsScreen()
                        Route.DRIVE -> DriveScreen()
                    }
                }
            }
            if (Store.nightDim) Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.5f)))
            if (Store.showAi) AiDialog()
            if (Store.showWelcome) WelcomeOverlay()
        }
    }
}

@Composable
fun NavRail(route: Route, go: (Route) -> Unit) {
    val items = listOf(
        Triple("🏠", Route.HOME, listOf(Route.HOME, Route.BT, Route.MEDIA)),
        Triple("🌙", Route.COMMANDS, listOf(Route.COMMANDS, Route.PRAYER)),
        Triple("⚙️", Route.SETTINGS, listOf(Route.SETTINGS)),
        Triple("🚗", Route.INFO, listOf(Route.INFO, Route.DETAILS, Route.AC, Route.DRIVE)),
        Triple("🔺", Route.FAULTS, listOf(Route.FAULTS))
    )
    Column(
        Modifier.width(92.dp).fillMaxHeight()
            .background(Brush.horizontalGradient(listOf(Color(0xFF0A1630), Color(0xFF060E20))))
            .padding(vertical = 14.dp),
        verticalArrangement = Arrangement.SpaceEvenly,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        for ((emoji, target, group) in items) {
            val sel = route in group
            Box(
                Modifier.size(68.dp).clip(RoundedCornerShape(18.dp))
                    .background(if (sel) Blue.copy(alpha = 0.3f) else Color.Transparent)
                    .clickable { go(target) },
                contentAlignment = Alignment.Center
            ) { Text(emoji, fontSize = 30.sp) }
        }
    }
}

@Composable
fun WelcomeOverlay() {
    val ctx = LocalContext.current
    val prefs = remember { Prefs(ctx) }
    Box(
        Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(Bg2, Bg1)))
            .clickable(remember { MutableInteractionSource() }, null) { Store.showWelcome = false },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("HONDA", color = Red, fontSize = 52.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 6.sp)
            Text("Accord 2011", color = Color.White, fontSize = 22.sp)
            Image(
                painterResource(R.drawable.car_home), null,
                Modifier.width(420.dp).height(180.dp).clip(RoundedCornerShape(20.dp)),
                contentScale = ContentScale.Crop
            )
            Text(Greeting.hello(prefs.userName), color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Bold)
            Text("أهلاً بك في هوندا أكورد — رحلة سعيدة وسلامة الوصول", color = Dim, fontSize = 17.sp)
            Text(
                when {
                    Store.btBusy -> "📶 جاري الاتصال بالجوال..."
                    Store.btConnectedName != null -> "✅ متصل بـ ${Store.btConnectedName}"
                    else -> ""
                },
                color = Cyan, fontSize = 16.sp
            )
        }
    }
}

@Composable
fun AiDialog() {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var q by remember { mutableStateOf(Store.aiPrefill) }
    var ans by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }

    fun send(text: String) {
        if (text.isBlank() || busy) return
        busy = true; ans = "..."
        scope.launch {
            ans = Ai.ask(ctx, text)
            busy = false
            Speaker.say(ctx, ans)
        }
    }

    val mic = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { r ->
        val t = r.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
        if (t != null) { q = t; send(t) }
    }

    Dialog(onDismissRequest = { Store.showAi = false }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        GlowCard(Modifier.fillMaxWidth(0.82f).fillMaxHeight(0.82f), corner = 24.dp) {
            Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("🤖  المساعد الذكي", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Field(q, { q = it }, "اكتب مشكلتك أو سؤالك", Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PrimaryButton("إرسال", Modifier.weight(1f)) { send(q) }
                    OutlineButton("🎙 تحدّث", Modifier.weight(1f)) {
                        try {
                            mic.launch(
                                Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                                    .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                    .putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ar-AE")
                            )
                        } catch (e: ActivityNotFoundException) {
                            ans = "الإدخال الصوتي غير متوفر على هذه الشاشة، اكتب سؤالك."
                        }
                    }
                    OutlineButton("إغلاق", Modifier.weight(1f), Dim) { Store.showAi = false }
                }
                Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())) {
                    Text(ans, color = Color.White, fontSize = 18.sp, lineHeight = 28.sp, textAlign = TextAlign.Start)
                }
            }
        }
    }
}
