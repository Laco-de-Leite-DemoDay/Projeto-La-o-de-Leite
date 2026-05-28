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
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

// Busca, ordenacao por localizacao e cards de hospitais.
internal fun HospitalOption.distanceKmTo(location: UserLocation): Double {
    val earthRadiusKm = 6371.0
    val dLat = Math.toRadians(latitude - location.latitude)
    val dLon = Math.toRadians(longitude - location.longitude)
    val originLat = Math.toRadians(location.latitude)
    val destinationLat = Math.toRadians(latitude)
    val a = sin(dLat / 2) * sin(dLat / 2) +
        cos(originLat) * cos(destinationLat) * sin(dLon / 2) * sin(dLon / 2)
    val c = 2 * atan2(sqrt(a), sqrt(1 - a))
    return earthRadiusKm * c
}

internal fun formatDistanceKm(distanceKm: Double): String =
    String.format(Locale("pt", "BR"), "%.1f km da sua localização", distanceKm)

@Composable
fun HospitalsScreen(
    goBack: () -> Unit,
    goHome: () -> Unit,
    goChat: () -> Unit,
    goDonate: () -> Unit,
    goProfile: () -> Unit,
    isDonationSelection: Boolean,
    userLocation: UserLocation?,
    locationMessage: String,
    onSelectHospital: (String) -> Unit,
    receiverNav: ReceiverNavActions?,
    openHospitalContact: (String) -> Unit
) {
    val orderedHospitals = remember(userLocation) {
        if (userLocation == null) {
            HospitalOptions
        } else {
            HospitalOptions.sortedBy { it.distanceKmTo(userLocation) }
        }
    }

    AppBackground {
        LazyColumn(
            Modifier.weight(1f).padding(horizontal = 18.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                AppLogo(center = true)
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = "",
                    onValueChange = {},
                    placeholder = { Text("Pesquisar hospitais ou bancos...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, null) },
                    modifier = Modifier.fillMaxWidth().background(Color(0xFFF0E3FA), RoundedCornerShape(26.dp)),
                    shape = RoundedCornerShape(26.dp)
                )
                Spacer(Modifier.height(12.dp))
                Card(colors = CardDefaults.cardColors(containerColor = White.copy(alpha = 0.90f)), shape = RoundedCornerShape(20.dp)) {
                    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.LocationOn, null, tint = PurpleMid, modifier = Modifier.size(34.dp))
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                when {
                                    isDonationSelection -> "Selecione um banco de leite"
                                    userLocation != null -> "Banco de leite mais próximo"
                                    else -> "Hospitais perto de você"
                                },
                                color = PurpleDark,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                when {
                                    isDonationSelection -> "Escolha onde deseja fazer a doação"
                                    userLocation != null -> "Localizado pela sua posição atual"
                                    else -> "Confira as opções abaixo"
                                },
                                color = PurpleDark,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            if (locationMessage.isNotBlank()) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = White.copy(alpha = 0.92f)), shape = RoundedCornerShape(18.dp)) {
                        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.MyLocation, null, tint = Purple, modifier = Modifier.size(26.dp))
                            Spacer(Modifier.width(10.dp))
                            Text(locationMessage, color = PurpleDark, fontSize = 13.sp, fontWeight = FontWeight.Bold, lineHeight = 18.sp)
                        }
                    }
                }
            }

            orderedHospitals.forEachIndexed { index, hospital ->
                item {
                    val calculatedDistance = userLocation?.let { formatDistanceKm(hospital.distanceKmTo(it)) }
                    HospitalCard(
                        hospital = hospital,
                        isDonationSelection = isDonationSelection,
                        isNearest = userLocation != null && index == 0,
                        distanceOverride = calculatedDistance,
                        onSelect = { onSelectHospital(hospital.name) },
                        onContact = { openHospitalContact(hospital.name) }
                    )
                }
            }
        }
        if (receiverNav != null) {
            ReceiverBottomMenu("home", receiverNav)
        } else {
            BottomMenu(if (isDonationSelection) "donate" else "home", goHome, goChat, goDonate, goProfile)
        }
    }
}

@Composable
internal fun HospitalCard(
    hospital: HospitalOption,
    isDonationSelection: Boolean,
    isNearest: Boolean,
    distanceOverride: String?,
    onSelect: () -> Unit,
    onContact: () -> Unit
) {
    var showInfo by remember { mutableStateOf(false) }

    if (showInfo) {
        AlertDialog(
            onDismissRequest = { showInfo = false },
            icon = { Icon(Icons.Rounded.Info, null, tint = accessiblePurple()) },
            title = {
                Text(
                    hospital.name,
                    color = accessibleDark(),
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = 22.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HospitalInfoRow("Disponibilidade", hospital.milk.removePrefix("Banco de leite:").trim())
                    HospitalInfoRow("Endereço", hospital.address)
                    HospitalInfoRow("Distância", hospital.distance)
                    HospitalInfoRow("Horário", hospital.hours)
                    HospitalInfoRow("Atendimento", hospital.service)
                }
            },
            confirmButton = {
                TextButton(onClick = { showInfo = false }) {
                    Text("Fechar", color = accessibleDark(), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showInfo = false
                        onContact()
                    }
                ) {
                    Text("Contato", color = accessiblePurple(), fontWeight = FontWeight.Bold)
                }
            },
            containerColor = White
        )
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = if (LocalAccessibilityPrefs.current.highContrast) White else Color(0xFFFFFBFF)),
        shape = RoundedCornerShape(22.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, accessiblePurple().copy(alpha = 0.30f), RoundedCornerShape(22.dp))
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Box(Modifier.size(56.dp).clip(RoundedCornerShape(16.dp)).background(Purple), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.LocalHospital, null, tint = White, modifier = Modifier.size(34.dp))
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    if (isNearest) {
                        Box(
                            Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Lilac.copy(alpha = 0.42f))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text("Mais próximo", color = PurpleDark, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        Spacer(Modifier.height(6.dp))
                    }
                    Text(hospital.name, color = PurpleDark, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 21.sp)
                    Text(hospital.milk, color = PurpleDark, fontSize = 14.sp, lineHeight = 18.sp)
                    Spacer(Modifier.height(6.dp))
                    Text(hospital.address, color = PurpleDark, fontSize = 12.sp, lineHeight = 16.sp)
                    Text("Distância: ${distanceOverride ?: hospital.distance}", color = PurpleDark, fontSize = 12.sp)
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (isDonationSelection) {
                    HospitalPrimaryButton("Selecionar", Modifier.weight(1f), onSelect)
                    HospitalSecondaryButton("Contato", Modifier.weight(1f), onContact)
                } else {
                    HospitalPrimaryButton("Contato", Modifier.weight(1f), onContact)
                    HospitalSecondaryButton("Informações", Modifier.weight(1f)) { showInfo = true }
                }
            }
        }
    }
}

@Composable
internal fun HospitalInfoRow(label: String, value: String) {
    Column {
        Text(label, color = accessiblePurple(), fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
        Text(value, color = accessibleDark(), fontSize = 13.sp, lineHeight = 17.sp)
    }
}
