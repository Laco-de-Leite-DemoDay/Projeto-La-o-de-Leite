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

// Escolha de perfil e login.
// Escolha entre perfil de doadora e receptora.
@Composable
fun RoleSelectionScreen(onDonor: () -> Unit, onReceiver: () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFF8F3FF), Color(0xFFDCCDF8), Lilac)))
    ) {
        LazyColumn(
            Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 34.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Image(painterResource(R.drawable.logo_purple), contentDescription = "Laço de Leite", modifier = Modifier.height(86.dp))
            }
            item {
                RoleCard(
                    title = "Quero doar leite",
                    subtitle = "Cadastro, triagem, exames e coletas para ajudar outras famílias.",
                    icon = Icons.Rounded.Favorite,
                    image = R.drawable.mother_baby_card,
                    onClick = onDonor
                )
            }
            item {
                RoleCard(
                    title = "Preciso receber leite",
                    subtitle = "Solicite leite, cadastre o bebê, acompanhe status e veja orientações.",
                    icon = Icons.Rounded.Person,
                    image = R.drawable.milk_bank_card,
                    onClick = onReceiver
                )
            }
        }
    }
}

@Composable
fun RoleCard(title: String, subtitle: String, icon: ImageVector, @DrawableRes image: Int, onClick: () -> Unit) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = White.copy(alpha = 0.95f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 7.dp),
        modifier = Modifier.fillMaxWidth().clickable { onClick() }
    ) {
        Box(Modifier.height(170.dp)) {
            Image(painterResource(image), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            Box(Modifier.fillMaxSize().background(DarkPurple.copy(alpha = 0.42f)))
            Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.Bottom) {
                Icon(icon, null, tint = White, modifier = Modifier.size(34.dp))
                Text(title, color = White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                Text(subtitle, color = White, fontSize = 13.sp, lineHeight = 18.sp)
            }
        }
    }
}
// Entrada simples do prototipo.
@Composable
fun LoginScreen(onEnter: () -> Unit, onRegister: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }

        val scope = rememberCoroutineScope()
Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFFF8F3FF),
                        Color(0xFFEDE3FF),
                        Color(0xFFDCCDF8),
                        Color(0xFFB58CF0)
                    )
                )
            )
    ) {
        Box(
            modifier = Modifier
                .size(280.dp)
                .offset(x = (-95).dp, y = (-80).dp)
                .clip(CircleShape)
                .background(Purple.copy(alpha = 0.20f))
        )

        Box(
            modifier = Modifier
                .size(240.dp)
                .align(Alignment.BottomEnd)
                .offset(x = 85.dp, y = 85.dp)
                .clip(CircleShape)
                .background(DarkPurple.copy(alpha = 0.16f))
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 26.dp, vertical = 34.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Spacer(Modifier.height(18.dp))

                Image(
                    painterResource(R.drawable.logo_purple),
                    contentDescription = "Logo Laço de Leite",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                    contentScale = ContentScale.Fit
                )

                Spacer(Modifier.height(18.dp))

                Text(
                    text = "Cuidar também é\num gesto de amor.",
                    color = DarkPurple,
                    fontWeight = FontWeight.Bold,
                    fontSize = 30.sp,
                    lineHeight = 36.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(12.dp))

                Text(
                    text = "Acompanhe doações, bancos de leite e orientações com segurança, carinho e responsabilidade.",
                    color = DeepPurple,
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                Spacer(Modifier.height(22.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    MiniInfoMae("Doação", "segura", Modifier.weight(1f))
                    MiniInfoMae("Apoio", "hospital", Modifier.weight(1f))
                    MiniInfoMae("Cuidado", "materno", Modifier.weight(1f))
                }

                Spacer(Modifier.height(22.dp))

                Card(
                    shape = RoundedCornerShape(34.dp),
                    colors = CardDefaults.cardColors(containerColor = White.copy(alpha = 0.92f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(24.dp)) {
                        Text(
                            "Acesso da mamãe",
                            color = DarkPurple,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            "Entre para acompanhar seu cadastro e suas orientações.",
                            color = Purple,
                            fontSize = 14.sp,
                            lineHeight = 20.sp
                        )

                        Spacer(Modifier.height(22.dp))

                        InputField("Digite seu e-mail", email) { email = it }

                        Spacer(Modifier.height(12.dp))

                        InputField("Digite sua senha", senha, true) { senha = it }

                        Spacer(Modifier.height(18.dp))

                        PrimaryButton("Entrar no app", Modifier.fillMaxWidth()) {
                            scope.launch {
                                ApiClient.enviarColeta(
                                    tipo = "login",
                                    usuarioId = email.ifBlank { null },
                                    dados = JSONObject().apply {
                                        put("email", email)
                                        put("senhaPreenchida", senha.isNotBlank())
                                    }
                                )
                            }
                            onEnter()
                        }

                        Spacer(Modifier.height(10.dp))

                        Text(
                            text = "Ambiente seguro e humanizado",
                            color = Success,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(Modifier.height(8.dp))

                        TextButton(
                            onClick = onRegister,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Criar cadastro", color = PurpleDark, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))

                Text(
                    text = "Laço de Leite Materno",
                    color = DarkPurple.copy(alpha = 0.82f),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun MiniInfoMae(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(Purple)
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = title,
            color = DarkPurple,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )

        Text(
            text = subtitle,
            color = DeepPurple,
            fontSize = 11.sp,
            textAlign = TextAlign.Center
        )
    }
}
