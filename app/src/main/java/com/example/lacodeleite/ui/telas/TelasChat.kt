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

// Conversas com hospitais e envio de mensagens.
// Lista de conversas com hospitais.
@Composable
fun ChatScreen(goHome: () -> Unit, goChatDetail: (String) -> Unit, goDonate: () -> Unit, goProfile: () -> Unit) {
    AppBackground {
        LazyColumn(
            Modifier.weight(1f).padding(horizontal = 20.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item { Text("Suas Conversas", color = PurpleDark, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold) }
            item { ChatItem("Hospital da luz", "Sim! Nós temos leite disponível", "11:30") { goChatDetail("Hospital da luz") } }
            item { ChatItem("Hospital Sant'Ana", "Vou te explicar passo a passo...", "10:15") { goChatDetail("Hospital Sant'Ana") } }
            item { ChatItem("Banco de Leite Santa Joana", "Gostaria de saber mais sobre...", "Ontem") { goChatDetail("Banco de Leite Santa Joana") } }
        }
        BottomMenu("chat", goHome, {}, goDonate, goProfile)
    }
}

@Composable
fun ChatItem(title: String, msg: String, time: String, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(24.dp), clip = false)
            .clip(RoundedCornerShape(24.dp))
            .background(if (LocalAccessibilityPrefs.current.highContrast) White else Color(0xFFFFFBFF))
            .border(2.dp, accessiblePurple().copy(alpha = 0.36f), RoundedCornerShape(24.dp))
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(58.dp).clip(CircleShape).background(accessiblePurple()), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.LocalHospital, null, tint = White, modifier = Modifier.size(32.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = accessibleDark(), fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
            Text(msg, color = PurpleDark, fontSize = 13.sp)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(time, color = PurpleDark, fontSize = 11.sp)
            Spacer(Modifier.height(6.dp))
            Box(
                Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(accessiblePurple())
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Abrir", color = White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun ChatDetailScreen(hospitalName: String, goBack: () -> Unit, goHome: () -> Unit, goChat: () -> Unit, goDonate: () -> Unit, goProfile: () -> Unit) {
    var draftMessage by rememberSaveable(hospitalName) { mutableStateOf("") }
    val messages = remember(hospitalName) {
        mutableStateListOf(
            ChatMessage("Sim! Nós temos leite disponível para doações.", true),
            ChatMessage("Que ótimo! Como funciona o processo de doação?", false),
            ChatMessage("É simples! Vamos te orientar passo a passo.", true)
        )
    }
    val scope = rememberCoroutineScope()

    fun sendMessage() {
        val text = draftMessage.trim()
        if (text.isBlank()) return

        messages.add(ChatMessage(text, false))
        draftMessage = ""
        scope.launch {
            ApiClient.enviarColeta(
                tipo = "mensagem_chat_hospital",
                dados = JSONObject().apply {
                    put("hospital", hospitalName)
                    put("mensagem", text)
                }
            )
        }
    }

    AppBackground {
        Column(Modifier.weight(1f).padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = goBack) { Icon(Icons.Rounded.ArrowBack, null, tint = PurpleDark) }
                Box(Modifier.size(58.dp).clip(CircleShape).background(Purple), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.LocalHospital, null, tint = White)
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(hospitalName, color = PurpleDark, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Online", color = Color(0xFF168A38), fontSize = 13.sp)
                }
            }

            Spacer(Modifier.height(46.dp))
            Column(Modifier.weight(1f)) {
                messages.forEach { message ->
                    MessageBubble(message.text, message.fromHospital)
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = draftMessage,
                    onValueChange = { draftMessage = it },
                    placeholder = { Text("Digite sua mensagem...") },
                    modifier = Modifier.weight(1f).background(White, RoundedCornerShape(26.dp)),
                    shape = RoundedCornerShape(26.dp),
                    maxLines = 3
                )
                Spacer(Modifier.width(8.dp))
                FloatingActionButton(
                    onClick = { sendMessage() },
                    containerColor = if (draftMessage.isBlank()) Lilac else PurpleMid,
                    contentColor = White,
                    modifier = Modifier.size(52.dp)
                ) {
                    Icon(Icons.Rounded.Send, null)
                }
            }
        }
        BottomMenu("chat", goHome, goChat, goDonate, goProfile)
    }
}

@Composable
fun MessageBubble(text: String, left: Boolean) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = if (left) Arrangement.Start else Arrangement.End
    ) {
        Box(
            Modifier.widthIn(max = 260.dp).clip(RoundedCornerShape(20.dp)).background(if (left) PurpleSoft else White).padding(14.dp)
        ) {
            Text(text, color = PurpleDark, fontSize = 14.sp)
        }
    }
}
