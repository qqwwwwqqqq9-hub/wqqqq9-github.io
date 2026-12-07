package com.accord.carhub

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

data class ObdData(
    val speed: Int = 0,
    val rpm: Int = 0,
    val coolant: Int = 0,
    val volts: Double = 0.0,
    val fuel: Int = -1,
    val live: Boolean = false
)

/** حالة مشتركة بين الشاشة والخدمة */
object Store {
    var obd by mutableStateOf(ObdData())
    var obdStatus by mutableStateOf("غير متصل")

    var btConnectedName by mutableStateOf<String?>(null)
    var btConnectedAddr by mutableStateOf<String?>(null)
    var btBusy by mutableStateOf(false)
    var manualDisconnect = false

    var faultCodes by mutableStateOf<List<String>?>(null)
    var faultMsg by mutableStateOf("")

    var nightDim by mutableStateOf(false)
    var showWelcome by mutableStateOf(false)

    var showAi by mutableStateOf(false)
    var aiPrefill by mutableStateOf("")

    /** القيم اللي تنعرض: من جهاز OBD لو متصل، وإلا قيم العرض التجريبي إذا مفعّل */
    fun shown(demo: Boolean): ObdData =
        if (obd.live || !demo) obd else ObdData(0, 800, 89, 14.2, 70, false)
}
