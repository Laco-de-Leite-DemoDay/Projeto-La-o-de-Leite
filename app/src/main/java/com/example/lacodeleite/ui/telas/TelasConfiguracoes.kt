package com.example.lacodeleite

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import org.json.JSONObject

// Acessibilidade, suporte e configuracoes.
// Ajustes de acessibilidade do app.
@Composable
fun AccessibilityScreen(
    prefs: AccessibilityPrefs,
    onPrefsChange: (AccessibilityPrefs) -> Unit,
    goBack: () -> Unit
) {
    AppBackground {
        LazyColumn(
            Modifier.weight(1f).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = goBack) { Icon(Icons.Rounded.ArrowBack, null, tint = accessibleDark()) }
                    Text("Acessibilidade", color = accessibleDark(), fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                }
            }

            item {
                SettingsSwitch(
                    icon = Icons.Rounded.TextFields,
                    title = "Fonte maior",
                    subtitle = "Aumenta o tamanho dos textos principais.",
                    checked = prefs.largeText,
                    onChange = { onPrefsChange(prefs.copy(largeText = it)) }
                )
            }

            item {
                SettingsSwitch(
                    icon = Icons.Rounded.Contrast,
                    title = "Alto contraste",
                    subtitle = "Deixa botoes e textos mais destacados.",
                    checked = prefs.highContrast,
                    onChange = { onPrefsChange(prefs.copy(highContrast = it)) }
                )
            }

            item {
                SettingsSwitch(
                    icon = Icons.Rounded.RecordVoiceOver,
                    title = "Leitura guiada",
                    subtitle = "Ajuda a navegar pelas etapas do prototipo.",
                    checked = prefs.guidedReading,
                    onChange = { onPrefsChange(prefs.copy(guidedReading = it)) }
                )
            }

            item { PrimaryButton("Salvar acessibilidade", Modifier.fillMaxWidth(), goBack) }
        }
    }
}
// Tela de suporte.
@Composable
fun SupportScreen(goBack: () -> Unit) {
    var mensagem by remember { mutableStateOf("") }
    var enviado by remember { mutableStateOf(false) }

        val scope = rememberCoroutineScope()
AppBackground {
        LazyColumn(
            Modifier.weight(1f).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = goBack) { Icon(Icons.Rounded.ArrowBack, null, tint = PurpleDark) }
                    Text("Suporte", color = PurpleDark, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                }
            }

            item {
                Card(colors = CardDefaults.cardColors(containerColor = White.copy(alpha = 0.90f)), shape = RoundedCornerShape(24.dp)) {
                    Column(Modifier.padding(18.dp)) {
                        Text("Como podemos ajudar?", color = PurpleDark, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                        Text("Envie uma dúvida, problema ou sugestão para a equipe.", color = PurpleDark, fontSize = 13.sp)
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = mensagem,
                    onValueChange = {
                        mensagem = it
                        enviado = false
                    },
                    placeholder = { Text("Digite sua mensagem para o suporte...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .background(White, RoundedCornerShape(24.dp)),
                    shape = RoundedCornerShape(24.dp)
                )
            }

            item {
                PrimaryButton("Enviar mensagem", Modifier.fillMaxWidth()) {
                    enviado = mensagem.isNotBlank()
                    if (enviado) {
                        scope.launch {
                            ApiClient.enviarColeta(
                                tipo = "mensagem_suporte",
                                dados = JSONObject().apply {
                                    put("mensagem", mensagem)
                                }
                            )
                        }
                    }
                }
            }

            if (enviado) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFDDF7E5)), shape = RoundedCornerShape(22.dp)) {
                        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.CheckCircle, null, tint = Color(0xFF168A38))
                            Spacer(Modifier.width(10.dp))
                            Text("Mensagem enviada", color = PurpleDark, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// Configuracoes gerais do prototipo.
@Composable
fun SettingsScreen(goBack: () -> Unit) {
    var notificacoes by remember { mutableStateOf(true) }
    var lembreteColeta by remember { mutableStateOf(true) }

        val scope = rememberCoroutineScope()
AppBackground {
        LazyColumn(
            Modifier.weight(1f).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = goBack) { Icon(Icons.Rounded.ArrowBack, null, tint = PurpleDark) }
                    Text("Configurações", color = PurpleDark, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                }
            }

            item {
                SettingsSwitch(
                    icon = Icons.Rounded.Notifications,
                    title = "Notificações",
                    subtitle = "Receber avisos do aplicativo.",
                    checked = notificacoes,
                    onChange = { notificacoes = it }
                )
            }

            item {
                SettingsSwitch(
                    icon = Icons.Rounded.Alarm,
                    title = "Lembrete de coleta",
                    subtitle = "Receber lembrete antes da coleta.",
                    checked = lembreteColeta,
                    onChange = { lembreteColeta = it }
                )
            }

            item {
                Card(colors = CardDefaults.cardColors(containerColor = White.copy(alpha = 0.90f)), shape = RoundedCornerShape(24.dp)) {
                    Column(Modifier.padding(18.dp)) {
                        Text("Sessão do protótipo", color = PurpleDark, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                        Text("Aqui depois poderá entrar a função real de sair da conta.", color = PurpleDark, fontSize = 13.sp)
                    }
                }
            }

            item {
                PrimaryButton("Voltar para o perfil", Modifier.fillMaxWidth()) {
                    scope.launch {
                        ApiClient.enviarColeta(
                            tipo = "configuracoes_atualizadas",
                            dados = JSONObject().apply {
                                put("notificacoes", notificacoes)
                                put("lembreteColeta", lembreteColeta)
                            }
                        )
                    }
                    goBack()
                }
            }
        }
    }
}

@Composable
fun SettingsSwitch(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit
) {
    val speak = LocalGuidedSpeaker.current
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(accessibleSoft())
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = accessibleDark(), modifier = Modifier.size(32.dp))
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = accessibleDark(), fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
            Text(subtitle, color = accessibleDark(), fontSize = 12.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = {
                onChange(it)
                speak("$title ${if (it) "ativado" else "desativado"}")
            },
            colors = SwitchDefaults.colors(
                checkedThumbColor = accessibleDark(),
                checkedTrackColor = accessiblePurple(),
                uncheckedThumbColor = White,
                uncheckedTrackColor = Color(0xFFCDB7E8)
            )
        )
    }
}
