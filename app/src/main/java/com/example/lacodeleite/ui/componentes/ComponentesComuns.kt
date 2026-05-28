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

// Componentes reutilizaveis: fundo, botoes, logo e menus inferiores.
@Composable
fun AppBackground(content: @Composable ColumnScope.() -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    if (LocalAccessibilityPrefs.current.highContrast) {
                        listOf(Color.White, Color(0xFFF6F1FF), Color(0xFFE8DDFF))
                    } else {
                        listOf(
                            Color(0xFFF8F3FF),
                            Color(0xFFEDE3FF),
                            Color(0xFFDCCDF8)
                        )
                    }
                )
            )
    ) {
        Box(
            modifier = Modifier
                .size(230.dp)
                .offset(x = (-80).dp, y = (-70).dp)
                .clip(CircleShape)
                .background(Purple.copy(alpha = 0.16f))
        )

        Box(
            modifier = Modifier
                .size(210.dp)
                .align(Alignment.BottomEnd)
                .offset(x = 75.dp, y = 75.dp)
                .clip(CircleShape)
                .background(DarkPurple.copy(alpha = 0.12f))
        )

        Column(modifier = Modifier.fillMaxSize()) {
            if (LocalAccessibilityPrefs.current.guidedReading) {
                GuidedReadingHint()
            }
            content()
        }
    }
}

@Composable
fun GuidedReadingHint() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (LocalAccessibilityPrefs.current.highContrast) Color.Black else accessibleDark())
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Rounded.RecordVoiceOver, null, tint = White, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(
            "Leitura guiada ativa: siga os blocos de cima para baixo.",
            color = White,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
@Composable
fun AppLogo(center: Boolean = true) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (center) Arrangement.Center else Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painterResource(R.drawable.logo_purple),
            contentDescription = "Logo roxa clean",
            modifier = Modifier.height(40.dp)
        )
    }
}

@Composable
fun PrimaryButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit = {}) {
    Button(
        onClick = onClick,
        modifier = modifier.height(54.dp),
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(containerColor = accessibleDark())
    ) {
        Text(text, color = White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
}

@Composable
fun WhiteButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit = {}) {
    Button(
        onClick = onClick,
        modifier = modifier.height(50.dp),
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(containerColor = White.copy(alpha = 0.94f))
    ) {
        Text(text, color = accessibleDark(), fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}

@Composable
fun HospitalPrimaryButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit = {}) {
    Button(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = accessiblePurple())
    ) {
        Text(text, color = White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}

@Composable
fun HospitalSecondaryButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit = {}) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(2.dp, accessiblePurple()),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = Color(0xFFF7F0FF))
    ) {
        Text(text, color = accessibleDark(), fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}
@Composable
fun DecisionButton(
    text: String,
    color: Color,
    textColor: Color = White,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(52.dp),
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color)
    ) {
        Text(
            text = text,
            color = textColor,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp
        )
    }
}

@Composable
fun BottomMenu(
    selected: String,
    goHome: () -> Unit,
    goChat: () -> Unit,
    goDonate: () -> Unit,
    goProfile: () -> Unit,
    modifier: Modifier = Modifier,
    donateLabel: String = "Doar"
) {
    Row(
        modifier
            .fillMaxWidth()
            .height(82.dp)
            .clip(RoundedCornerShape(topStart = 34.dp, topEnd = 34.dp))
            .background(if (LocalAccessibilityPrefs.current.highContrast) Color.Black else Color.White.copy(alpha = 0.86f))
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        BottomItem("Início", Icons.Rounded.Home, selected == "home", goHome)
        BottomItem("Chat", Icons.Rounded.ChatBubble, selected == "chat", goChat)
        BottomItem(donateLabel, Icons.Rounded.Favorite, selected == "donate", goDonate)
        BottomItem("Perfil", Icons.Rounded.Person, selected == "profile", goProfile)
    }
}

@Composable
fun RowScope.BottomItem(text: String, icon: ImageVector, active: Boolean, onClick: () -> Unit) {
    Column(
        Modifier
            .weight(1f)
            .clickable { onClick() }
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val selectedColor = if (LocalAccessibilityPrefs.current.highContrast) Color.White else accessibleMid()
        val idleColor = if (LocalAccessibilityPrefs.current.highContrast) Color(0xFFE7D7FF) else accessiblePurple()
        Icon(icon, null, tint = if (active) selectedColor else idleColor, modifier = Modifier.size(26.dp))
        Spacer(Modifier.height(4.dp))
        Text(
            text,
            color = if (active) selectedColor else idleColor,
            fontSize = 12.sp,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun BackPillButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier
            .clip(RoundedCornerShape(18.dp))
            .background(White.copy(alpha = 0.18f))
            .border(1.dp, White.copy(alpha = 0.42f), RoundedCornerShape(18.dp))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Rounded.ArrowBack, null, tint = White, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text("Voltar", color = White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun HeroBackButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier
            .shadow(8.dp, RoundedCornerShape(22.dp), clip = false)
            .clip(RoundedCornerShape(22.dp))
            .background(White.copy(alpha = 0.96f))
            .border(1.dp, Lilac.copy(alpha = 0.52f), RoundedCornerShape(22.dp))
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Rounded.ArrowBack, null, tint = PurpleDark, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text("Voltar", color = PurpleDark, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
fun InputField(label: String, value: String, password: Boolean = false, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        placeholder = { Text(label, color = DeepPurple.copy(alpha = 0.72f)) },
        modifier = Modifier
            .fillMaxWidth()
            .background(White.copy(alpha = 0.94f), RoundedCornerShape(18.dp)),
        shape = RoundedCornerShape(18.dp),
        singleLine = true,
        visualTransformation = if (password) PasswordVisualTransformation() else VisualTransformation.None,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Purple,
            unfocusedBorderColor = Lilac,
            focusedTextColor = DarkPurple,
            unfocusedTextColor = DarkPurple,
            cursorColor = DarkPurple
        )
    )
}


@Composable
fun AppLogoRoxa(center: Boolean = true) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (center) Arrangement.Center else Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painterResource(R.drawable.logo_purple),
            contentDescription = "Logo roxa Laço de Leite",
            modifier = Modifier.height(38.dp)
        )
    }
}
