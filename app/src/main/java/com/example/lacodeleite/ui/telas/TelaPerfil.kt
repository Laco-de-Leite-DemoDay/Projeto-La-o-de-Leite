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

// Perfil da usuaria e opcoes de configuracao.
// Perfil e atalhos da usuaria.
@Composable
fun ProfileScreen(goHome: () -> Unit, goChat: () -> Unit, goDonate: () -> Unit, goProfile: () -> Unit, goEditProfile: () -> Unit, goAccessibility: () -> Unit, goSupport: () -> Unit, goSettings: () -> Unit) {
    AppBackground {
        LazyColumn(
            Modifier.weight(1f).padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painterResource(R.drawable.login_bg),
                        null,
                        Modifier.size(92.dp).clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Marta Andrade", color = PurpleDark, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                        Text("Doadora ativa", color = PurpleMid, fontSize = 15.sp)
                    }
                    PrimaryButton("Editar", Modifier.width(105.dp), goEditProfile)
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = White.copy(alpha = 0.90f)),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.WaterDrop, null, tint = Purple, modifier = Modifier.size(44.dp))
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Resumo de doação", color = PurpleMid, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("4 Litros", color = PurpleDark, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                            Text("doados este mês. Seu gesto salva vidas!", color = PurpleDark, fontSize = 13.sp)
                        }
                    }
                }
            }

            item { Text("Configurações", color = PurpleDark, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold) }
            item { ProfileOption(Icons.Rounded.Edit, "Editar dados", "Atualize suas informações pessoais", onClick = goEditProfile) }
            item { ProfileOption(Icons.Rounded.Accessibility, "Acessibilidade", "Ajustes de acessibilidade do app", onClick = goAccessibility) }
            item { ProfileOption(Icons.Rounded.QuestionMark, "Suporte", "Fale com nossa equipe de suporte", onClick = goSupport) }
            item { ProfileOption(Icons.Rounded.Logout, "Sair", "Voltar para as configurações do protótipo", onClick = goSettings) }

            item {
                Card(colors = CardDefaults.cardColors(containerColor = White.copy(alpha = 0.90f)), shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painterResource(R.drawable.logo_profile_card),
                            contentDescription = "Laço de Leite",
                            modifier = Modifier.width(132.dp).height(28.dp),
                            contentScale = ContentScale.Fit
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Você é muito importante!", color = PurpleDark, fontWeight = FontWeight.ExtraBold)
                            Text("Continue ajudando outras famílias.", color = PurpleDark, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
        BottomMenu("profile", goHome, goChat, goDonate, goProfile)
    }
}

@Composable
fun ProfileOption(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit = {}) {
    Row(
        Modifier
            .fillMaxWidth()
            .shadow(5.dp, RoundedCornerShape(20.dp), clip = false)
            .clip(RoundedCornerShape(20.dp))
            .background(if (LocalAccessibilityPrefs.current.highContrast) White else Color(0xFFFFFBFF))
            .border(1.dp, accessiblePurple().copy(alpha = 0.42f), RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .padding(18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(accessiblePurple().copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = accessibleDark(), modifier = Modifier.size(28.dp))
        }
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = accessibleDark(), fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
            Text(subtitle, color = accessibleDark(), fontSize = 12.sp)
        }
        Box(
            Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(accessiblePurple()),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.ChevronRight, null, tint = White, modifier = Modifier.size(22.dp))
        }
    }
}
