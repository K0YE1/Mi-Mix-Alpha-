package com.example.mimixchargeanimation

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun ChargeScreen(language: String = "EN", onDismiss: () -> Unit = {}) {
    val context = LocalContext.current
    val infiniteTransition = rememberInfiniteTransition(label = "infinite")

    val miuiFontBold = FontFamily(Font(R.font.mitype_bold))
    val miuiFontHeavy = FontFamily(Font(R.font.mitype_heavy))
    val systemThinFont = FontFamily.SansSerif

    var batteryLevel by remember { mutableStateOf(69f) }
    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
                if (level != -1 && scale != -1) {
                    batteryLevel = (level * 100 / scale.toFloat())
                }
            }
        }
        context.registerReceiver(receiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        onDispose {
            context.unregisterReceiver(receiver)
        }
    }

    var visiblePhase by remember { mutableStateOf(0) }

    // Логика показа (теперь не скрываем автоматически, работает как AOD, пока не нажмут или не отключат кабель)
    LaunchedEffect(Unit) {
        visiblePhase = 1 // Жидкость начинает подниматься и остается
    }

    val liquidLevelAnim by animateFloatAsState(
        targetValue = when (visiblePhase) {
            1 -> batteryLevel
            else -> 0f
        },
        animationSpec = tween(2000, easing = FastOutSlowInEasing),
        label = "liquidLevel"
    )

    val textAlphaAnim by animateFloatAsState(
        targetValue = if (visiblePhase == 1 && liquidLevelAnim > batteryLevel - 5f) 1f else 0f,
        animationSpec = tween(800, easing = LinearEasing),
        label = "textAlpha"
    )

    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * Math.PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavePhase"
    )

    // Анимация для точек: 0f -> 1f
    val dotsPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing), // Ускорил движение точек
            repeatMode = RepeatMode.Restart
        ),
        label = "dotsPhase"
    )

    val gradientColors = when {
        batteryLevel < 20f -> listOf(Color(0xFFFF3D00), Color(0xFFFF9800), Color(0xFFFFC107)) // Оранжево-красный (мало заряда)
        batteryLevel < 40f -> listOf(Color(0xFFFF9800), Color(0xFFE91E63), Color(0xFF9C27B0)) // Розово-оранжевый
        batteryLevel < 70f -> listOf(Color(0xFF2979FF), Color(0xFF00B0FF), Color(0xFF00E5FF)) // Синий-голубой
        else -> listOf(Color(0xFF00E676), Color(0xFF1DE9B6), Color(0xFF00B8D4)) // Зеленый-бирюзовый (много заряда)
    }

    val radialMask = Brush.radialGradient(
        colors = listOf(Color.Black.copy(alpha = 0.8f), Color.Transparent),
        radius = 500f
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.2f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            onClick = {
                visiblePhase = 2
                // Чтобы экран мог закрыться, ждем анимацию и вызываем onDismiss
                // Но так как Compose не дает вызвать suspend прямо в onClick, мы сделаем это через onDismiss()
                // Сама анимация займет немного времени
                onDismiss()
            }
            )
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(400.dp)
                .background(radialMask)
                .alpha(textAlphaAnim)
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            val liquidHeight = height * (liquidLevelAnim / 100f)
            val topY = height - liquidHeight

            val path = Path()
            path.moveTo(0f, height)
            path.lineTo(0f, topY)

            val waveAmplitude = 16.dp.toPx()
            val waveFrequency = 0.8f

            for (x in 0..width.toInt() step 5) {
                val progress = x / width
                val y = topY + sin(progress * 2 * Math.PI * waveFrequency + wavePhase).toFloat() * waveAmplitude
                path.lineTo(x.toFloat(), y)
            }

            path.lineTo(width, height)
            path.close()

            drawPath(
                path = path,
                brush = Brush.verticalGradient(
                    colors = gradientColors,
                    startY = topY,
                    endY = height
                )
            )
        }

        // Текст и иконки по центру
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .alpha(textAlphaAnim),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // ИСПРАВЛЕНИЕ 1: Проценты выровнены строго по нижней базовой линии
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = batteryLevel.toInt().toString(),
                    color = Color.White,
                    fontSize = 110.sp,
                    fontFamily = systemThinFont, // Системный ультра-тонкий
                    fontWeight = FontWeight.Thin, // САМЫЙ ТОНКИЙ ВЕС (Hairline 100)
                    modifier = Modifier.alignByBaseline()
                )
                Text(
                    text = "%",
                    color = Color.White,
                    fontSize = 46.sp,
                    fontFamily = miuiFontHeavy,
                    fontWeight = FontWeight.Normal,
                    modifier = Modifier.alignByBaseline()
                )
            }

            // ИСПРАВЛЕНИЕ 2: CHARGE тонкий, TURBO толстый
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 2.dp)
            ) {
                if (language == "RU") {
                    Text("Быстрая ", color = Color.White.copy(alpha = 0.8f), fontSize = 16.sp, fontFamily = miuiFontThin, fontWeight = FontWeight.W100)
                    Text("зарядка", color = Color.White.copy(alpha = 0.8f), fontSize = 16.sp, fontFamily = miuiFontHeavy, fontWeight = FontWeight.Normal)
                } else if (language == "ZH") {
                    Text("快速", color = Color.White.copy(alpha = 0.8f), fontSize = 16.sp, fontFamily = miuiFontThin, fontWeight = FontWeight.W100)
                    Text("充电", color = Color.White.copy(alpha = 0.8f), fontSize = 16.sp, fontFamily = miuiFontHeavy, fontWeight = FontWeight.Normal)
                } else {
                    Text("CHARGE ", color = Color.White.copy(alpha = 0.8f), fontSize = 16.sp, fontFamily = miuiFontThin, fontWeight = FontWeight.W100)
                    Text("TURBO", color = Color.White.copy(alpha = 0.8f), fontSize = 16.sp, fontFamily = miuiFontHeavy, fontWeight = FontWeight.Normal)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ИСПРАВЛЕНИЕ 3: Молния (желтая, 3 угла, крупнее)
            Icon(
                imageVector = Icons.Filled.FlashOn,
                contentDescription = null,
                tint = Color(0xFFFFC107), // Настоящий желтый цвет молнии
                modifier = Modifier.size(28.dp) // Сделали больше!
            )
        }

        // ИСПРАВЛЕНИЕ 2 и 3: Точки летят снизу ВВЕРХ, из самого низа экрана почти до центра
        BoxWithConstraints(
            modifier = Modifier
                .align(Alignment.BottomCenter) // Прижимаем к низу экрана
                .fillMaxWidth()
                .fillMaxHeight(0.40f) // Занимают нижние 40% экрана (как раз от низа до "charger")
                .alpha(textAlphaAnim)
        ) {
            val maxH = maxHeight.value
            val offsetsX = remember { List(4) { Random.nextInt(-16, 16).dp } } // Разброс вправо/влево

            repeat(4) { index ->
                val dropProgress = (dotsPhase + (index * 0.25f)) % 1f

                val dropAlpha = when {
                    dropProgress < 0.1f -> dropProgress / 0.1f // Появляются в самом низу
                    dropProgress > 0.8f -> (1f - dropProgress) / 0.2f // Исчезают вверху
                    else -> 1f
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset(
                            x = offsetsX[index],
                            y = -(dropProgress * maxH).dp // Движение ВВЕРХ (Y уменьшается)
                        )
                        .size(5.dp)
                        .background(Color.White.copy(alpha = dropAlpha), shape = CircleShape)
                )
            }
        }
    }
}