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

// Tela inicial da doadora e cards principais de acao.
// Inicio da area da doadora.
@Composable
fun HomeScreen(
    goHome: () -> Unit,
    goChat: () -> Unit,
    goDonate: () -> Unit,
    goProfile: () -> Unit,
    goHospitals: () -> Unit,
    goReceive: () -> Unit
) {
    AppBackground {
        LazyColumn(
            Modifier.weight(1f).padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                AppLogoRoxa(center = true)
                Spacer(Modifier.height(14.dp))
                Text("Que bom ter você com a gente!", color = PurpleDark, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
                Text("Vamos salvar vidas juntos?", color = PurpleDark, fontSize = 17.sp)
            }

            item {
                DonationCard(
                    title = "Faça uma doação",
                    subtitle = "Você sabe que seu leite pode salvar a vida de um bebê?",
                    button = "Quero doar",
                    image = R.drawable.mother_baby_card,
                    onClick = goDonate
                )
            }

            item {
                DonationCard(
                    title = "Precisa de leite para o seu bebê?",
                    subtitle = "Encontre Banco de Leite perto de você.",
                    button = "Buscar banco",
                    image = R.drawable.milk_bank_card,
                    onClick = goHospitals
                )
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = White.copy(alpha = 0.90f)),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth().clickable { goDonate() }
                ) {
                    Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.CheckCircle, null, tint = PurpleMid, modifier = Modifier.size(42.dp))
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Triagem rápida", color = PurpleDark, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
                            Text("Responda algumas perguntas antes da doação.", color = PurpleDark, fontSize = 13.sp)
                        }
                        Icon(Icons.Rounded.ChevronRight, null, tint = PurpleDark)
                    }
                }
            }
        }
        BottomMenu("home", goHome, goChat, goDonate, goProfile)
    }
}

@Composable
fun DonationCard(title: String, subtitle: String, button: String, @DrawableRes image: Int, onClick: () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val compact = maxWidth < 360.dp
        val cardHeight = if (compact) 190.dp else 215.dp
        val titleSize = if (compact) 20.sp else 23.sp
        val titleLineHeight = if (compact) 23.sp else 26.sp
        val subtitleWidth = if (compact) 0.86f else 0.74f
        val buttonMinWidth = if (compact) 142.dp else 168.dp

        Box(
            Modifier.fillMaxWidth().height(cardHeight).shadow(8.dp, RoundedCornerShape(24.dp)).clip(RoundedCornerShape(24.dp))
        ) {
            Image(painterResource(image), title, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(Color(0x2235116E), DarkPurple.copy(alpha = 0.86f)))))
            Column(
                Modifier.fillMaxSize().padding(horizontal = 22.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    title,
                    color = White,
                    fontSize = titleSize,
                    lineHeight = titleLineHeight,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Right,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth(0.92f)
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    subtitle,
                    color = White,
                    fontSize = 14.sp,
                    lineHeight = 19.sp,
                    textAlign = TextAlign.Right,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth(subtitleWidth)
                )
                Spacer(Modifier.height(14.dp))
                WhiteButton(button, Modifier.widthIn(min = buttonMinWidth, max = 190.dp), onClick)
            }
        }
    }
}

@Composable
fun SmallChoice(text: String) {
    Box(
        Modifier.width(96.dp).height(42.dp).clip(RoundedCornerShape(22.dp)).background(accessibleSoft()),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = PurpleDark, fontWeight = FontWeight.Bold)
    }
}
