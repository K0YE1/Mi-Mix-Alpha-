package com.example.mimixchargeanimation

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mimixchargeanimation.ui.theme.MixChargeTheme
import android.widget.Toast
import java.io.DataOutputStream

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MixChargeTheme {
                MainAppScreen()
            }
        }
    }
}

@Composable
fun MainAppScreen() {
    var selectedLanguage by remember { mutableStateOf("EN") }
    val context = LocalContext.current

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color(0xFFF5F5F5) // Светлый фон как в MIUI
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(24.dp)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Mi Mix Charge",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF333333),
                modifier = Modifier.padding(top = 32.dp, bottom = 48.dp)
            )

            // Карточка настроек
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Установка анимации",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.Black,
                        modifier = Modifier.padding(bottom = 24.dp)
                    )

                    // Блок выбора языка
                    Text(
                        text = "Language / Язык / 语言",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Row(
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                    ) {
                        LanguageButton("EN", selectedLanguage) { selectedLanguage = "EN" }
                        LanguageButton("RU", selectedLanguage) { selectedLanguage = "RU" }
                        LanguageButton("ZH", selectedLanguage) { selectedLanguage = "ZH" }
                    }

                    HorizontalDivider(modifier = Modifier.padding(bottom = 12.dp))

                    // Кнопка 1: Test
                    Button(
                        onClick = { 
                            val intent = Intent(context, ChargingAnimationActivity::class.java)
                            intent.putExtra("LANGUAGE", selectedLanguage)
                            context.startActivity(intent)
                        },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF42A5F5)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Test", fontSize = 16.sp, modifier = Modifier.padding(8.dp))
                    }

                    // Кнопка 2: Install (No root)
                    Button(
                        onClick = {
                            if (!Settings.canDrawOverlays(context)) {
                                val intent = Intent(
                                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                    Uri.parse("package:${context.packageName}")
                                )
                                context.startActivity(intent)
                            } else {
                                val intent = Intent(context, ChargingService::class.java)
                                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                                    context.startForegroundService(intent)
                                } else {
                                    context.startService(intent)
                                }
                                Toast.makeText(context, "No-Root Overlay Activated!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF66BB6A)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Install (No root)", fontSize = 16.sp, modifier = Modifier.padding(8.dp))
                    }
                    
                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                    // Кнопка 3: Install (root)
                    Button(
                        onClick = {
                            try {
                                val process = Runtime.getRuntime().exec("su")
                                val os = DataOutputStream(process.outputStream)
                                os.writeBytes("settings put system miui_charge_animation 0\n")
                                os.writeBytes("pm grant ${context.packageName} android.permission.SYSTEM_ALERT_WINDOW\n")
                                os.writeBytes("exit\n")
                                os.flush()
                                val exitVal = process.waitFor()
                                if (exitVal == 0) {
                                    val intent = Intent(context, ChargingService::class.java)
                                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                                        context.startForegroundService(intent)
                                    } else {
                                        context.startService(intent)
                                    }
                                    Toast.makeText(context, "Root Install Success!", Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(context, "Root Access Denied!", Toast.LENGTH_SHORT).show()
                                }
                            } catch (e: Exception) {
                                Toast.makeText(context, "SU Binary not found!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF5350)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Install (root)", fontSize = 16.sp, modifier = Modifier.padding(8.dp))
                    }
                }
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            Text(
                text = "Root IS - KernelSU, Magisk, SuperSU",
                fontSize = 14.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }
    }
}

@Composable
fun LanguageButton(lang: String, selected: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (lang == selected) Color(0xFF42A5F5) else Color.LightGray
        ),
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(lang, color = if (lang == selected) Color.White else Color.Black)
    }
}

