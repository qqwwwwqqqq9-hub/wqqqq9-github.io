package com.accord.carhub

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val Bg1 = Color(0xFF040A18)
val Bg2 = Color(0xFF0B1A38)
val CardBg = Color(0xFF0D1A33)
val Line = Color(0xFF1F4A8F)
val Blue = Color(0xFF2F80FF)
val Cyan = Color(0xFF35C2FF)
val Green = Color(0xFF39D98A)
val Orange = Color(0xFFFF9F1C)
val Red = Color(0xFFFF453A)
val Dim = Color(0xFF9DB2D6)

@Composable
fun GlowCard(
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    corner: Dp = 18.dp,
    border: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(corner)
    val m = modifier
        .clip(shape)
        .background(Brush.verticalGradient(listOf(Color(0xFF13274D), CardBg)))
        .border(1.5.dp, border ?: if (selected) Cyan else Line.copy(alpha = 0.6f), shape)
    Box(if (onClick != null) m.clickable(onClick = onClick) else m, content = content)
}

data class TileDef(
    val emoji: String,
    val label: String,
    val sub: String? = null,
    val selected: Boolean = false,
    val onClick: () -> Unit
)

@Composable
fun Tile(def: TileDef, modifier: Modifier = Modifier, emojiSize: Int = 30) {
    GlowCard(modifier, def.selected, onClick = def.onClick) {
        Column(
            Modifier.fillMaxSize().padding(6.dp),
            Arrangement.Center,
            Alignment.CenterHorizontally
        ) {
            Text(def.emoji, fontSize = emojiSize.sp)
            Spacer(Modifier.height(4.dp))
            Text(def.label, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
            def.sub?.let { Text(it, color = Dim, fontSize = 11.sp, textAlign = TextAlign.Center) }
        }
    }
}

@Composable
fun TileGrid(defs: List<TileDef>, cols: Int, modifier: Modifier = Modifier, emojiSize: Int = 30) {
    val rows = defs.chunked(cols)
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        for (r in rows) {
            Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                for (d in r) Tile(d, Modifier.weight(1f).fillMaxHeight(), emojiSize)
                repeat(cols - r.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
fun ScreenFrame(title: String, content: @Composable () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        Text(
            title, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(6.dp))
        Box(
            Modifier.fillMaxWidth().height(2.dp)
                .background(Brush.horizontalGradient(listOf(Color.Transparent, Blue, Color.Transparent)))
        )
        Spacer(Modifier.height(12.dp))
        Box(Modifier.weight(1f).fillMaxWidth()) { content() }
    }
}

@Composable
fun PrimaryButton(text: String, modifier: Modifier = Modifier, color: Color = Blue, onClick: () -> Unit) {
    val shape = RoundedCornerShape(26.dp)
    Box(
        modifier
            .height(52.dp)
            .clip(shape)
            .background(Brush.horizontalGradient(listOf(color, color.copy(alpha = 0.7f))))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Text(text, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold) }
}

@Composable
fun OutlineButton(text: String, modifier: Modifier = Modifier, color: Color = Cyan, onClick: () -> Unit) {
    val shape = RoundedCornerShape(26.dp)
    Box(
        modifier
            .height(52.dp)
            .clip(shape)
            .background(CardBg)
            .border(1.5.dp, color, shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Text(text, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold) }
}

@Composable
fun InfoRow(emoji: String, label: String, value: String, valueColor: Color = Color.White, modifier: Modifier = Modifier) {
    GlowCard(modifier.fillMaxWidth(), corner = 14.dp) {
        Row(
            Modifier.fillMaxSize().padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(emoji, fontSize = 22.sp)
            Spacer(Modifier.width(10.dp))
            Text(label, color = Dim, fontSize = 16.sp)
            Spacer(Modifier.weight(1f))
            Text(value, color = valueColor, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
    }
}
