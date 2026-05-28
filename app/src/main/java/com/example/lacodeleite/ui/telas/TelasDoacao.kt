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

// Detalhes da doacao e acompanhamento da coleta.
// Informacoes da doacao escolhida.
@Composable
fun DonationDetailsScreen(
    hospitalName: String,
    goBack: () -> Unit,
    goHome: () -> Unit,
    goChat: () -> Unit,
    goDonate: () -> Unit,
    goProfile: () -> Unit,
    onSubmit: (String) -> Unit
) {
    val hospital = remember(hospitalName) {
        HospitalOptions.firstOrNull { it.name == hospitalName } ?: HospitalOptions.first()
    }
    var quantidade by rememberSaveable { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    AppBackground {
        LazyColumn(
            Modifier.weight(1f).padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = goBack) { Icon(Icons.Rounded.ArrowBack, null, tint = PurpleDark) }
                    Text("Informações da doação", color = PurpleDark, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 29.sp)
                }
            }

            item {
                Card(colors = CardDefaults.cardColors(containerColor = White.copy(alpha = 0.92f)), shape = RoundedCornerShape(22.dp)) {
                    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(52.dp).clip(RoundedCornerShape(16.dp)).background(Purple), contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.LocalHospital, null, tint = White, modifier = Modifier.size(31.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Banco de leite selecionado", color = Purple, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                            Text(hospital.name, color = PurpleDark, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 21.sp)
                            Text(hospital.address, color = PurpleDark, fontSize = 12.sp, lineHeight = 16.sp)
                        }
                    }
                }
            }

            item {
                Card(colors = CardDefaults.cardColors(containerColor = White.copy(alpha = 0.94f)), shape = RoundedCornerShape(22.dp)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Quantidade de leite", color = PurpleDark, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                        Text("Informe quanto leite você pretende doar para esse banco.", color = PurpleDark, fontSize = 13.sp, lineHeight = 18.sp)
                        OutlinedTextField(
                            value = quantidade,
                            onValueChange = { quantidade = it },
                            label = { Text("Quantidade em ml ou litros") },
                            placeholder = { Text("Ex.: 300 ml") },
                            singleLine = true,
                            shape = RoundedCornerShape(22.dp),
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Purple,
                                unfocusedBorderColor = Purple.copy(alpha = 0.36f),
                                focusedTextColor = PurpleDark,
                                unfocusedTextColor = PurpleDark,
                                cursorColor = PurpleDark
                            )
                        )
                    }
                }
            }

            item {
                Card(colors = CardDefaults.cardColors(containerColor = Lilac.copy(alpha = 0.34f)), shape = RoundedCornerShape(22.dp)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Como coletar com segurança", color = PurpleDark, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                        DonationInstruction("Lave bem as mãos e os antebraços antes de iniciar.")
                        DonationInstruction("Use máscara, touca e luvas durante a coleta.")
                        DonationInstruction("Use frasco esterilizado, seco e com tampa.")
                        DonationInstruction("Identifique o frasco com data e horário da coleta.")
                        DonationInstruction("Mantenha o leite refrigerado e combine a entrega com o banco selecionado.")
                    }
                }
            }

            item {
                PrimaryButton("Enviar informações", Modifier.fillMaxWidth()) {
                    val quantidadeInformada = quantidade.trim()
                    if (quantidadeInformada.isNotBlank()) {
                        scope.launch {
                            ApiClient.enviarColeta(
                                tipo = "informacoes_doacao_leite",
                                dados = JSONObject().apply {
                                    put("hospital", hospital.name)
                                    put("quantidadeLeite", quantidadeInformada)
                                    put("instrucoes", "luva, mascara, touca, frasco esterilizado e refrigeracao")
                                }
                            )
                        }
                        onSubmit(quantidadeInformada)
                    }
                }
            }
        }

        BottomMenu("donate", goHome, goChat, goDonate, goProfile)
    }
}

@Composable
fun DonationCollectionStatusScreen(
    hospitalName: String,
    quantity: String,
    goHome: () -> Unit,
    goChat: () -> Unit,
    goDonate: () -> Unit,
    goProfile: () -> Unit
) {
    AppBackground {
        LazyColumn(
            Modifier.weight(1f).padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(52.dp).clip(RoundedCornerShape(16.dp)).background(Purple), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.CheckCircle, null, tint = White, modifier = Modifier.size(31.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Sua coleta foi registrada", color = PurpleDark, fontSize = 24.sp, lineHeight = 27.sp, fontWeight = FontWeight.ExtraBold)
                        Text("Acompanhe a rota da equipe de coleta.", color = PurpleDark, fontSize = 13.sp, lineHeight = 18.sp)
                    }
                }
            }

            item {
                Card(colors = CardDefaults.cardColors(containerColor = White.copy(alpha = 0.94f)), shape = RoundedCornerShape(22.dp)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Banco selecionado", color = Purple, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                        Text(hospitalName, color = PurpleDark, fontSize = 19.sp, lineHeight = 23.sp, fontWeight = FontWeight.ExtraBold)
                        DonationInfoChip(Icons.Rounded.WaterDrop, "Quantidade informada: $quantity")
                        DonationInfoChip(Icons.Rounded.Schedule, "Coleta prevista: 06/04, às 14h")
                    }
                }
            }

            item {
                Card(colors = CardDefaults.cardColors(containerColor = Lilac.copy(alpha = 0.36f)), shape = RoundedCornerShape(22.dp)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.LocalShipping, null, tint = Purple, modifier = Modifier.size(32.dp))
                            Spacer(Modifier.width(10.dp))
                            Text("Coletador em rota para sua casa", color = PurpleDark, fontSize = 20.sp, lineHeight = 24.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        Text(
                            "Permaneça no endereço cadastrado no horário combinado para não perder a rota de coleta.",
                            color = PurpleDark,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            item {
                Card(colors = CardDefaults.cardColors(containerColor = White.copy(alpha = 0.94f)), shape = RoundedCornerShape(22.dp)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Próximas etapas", color = PurpleDark, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                        DonationRouteStep("Coleta registrada", "Seu pedido já foi enviado ao banco de leite.", true)
                        DonationRouteStep("Coletador em rota", "A equipe irá até sua casa na data prevista.", true)
                        DonationRouteStep("Retirada no endereço", "Entregue os frascos identificados à equipe.", false)
                    }
                }
            }

            item {
                PrimaryButton("Entendi", Modifier.fillMaxWidth(), goHome)
            }

            item {
                HospitalSecondaryButton("Falar no chat", Modifier.fillMaxWidth(), goChat)
            }
        }

        BottomMenu("donate", goHome, goChat, goDonate, goProfile)
    }
}

@Composable
internal fun DonationInfoChip(icon: ImageVector, text: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Lilac.copy(alpha = 0.30f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = Purple, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(text, color = PurpleDark, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
internal fun DonationRouteStep(title: String, subtitle: String, active: Boolean) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(
            if (active) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
            null,
            tint = if (active) Purple else Purple.copy(alpha = 0.44f),
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(10.dp))
        Column {
            Text(title, color = PurpleDark, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
            Text(subtitle, color = PurpleDark, fontSize = 12.sp, lineHeight = 16.sp)
        }
    }
}

@Composable
internal fun DonationInstruction(text: String) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(Icons.Rounded.CheckCircle, null, tint = accessiblePurple(), modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(text, color = PurpleDark, fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Bold)
    }
}
