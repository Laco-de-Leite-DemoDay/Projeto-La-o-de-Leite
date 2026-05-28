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
import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Handler
import android.os.Looper
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import kotlinx.coroutines.launch
import org.json.JSONObject

// Fluxo da mae que precisa receber leite.
// Fluxo da mae receptora.
@Composable
fun ReceiveScreen(goBack: () -> Unit, goHome: () -> Unit, goChat: () -> Unit, goDonate: () -> Unit, goProfile: () -> Unit) {
    AppBackground {
        Column(Modifier.weight(1f).padding(20.dp)) {
            IconButton(onClick = goBack) { Icon(Icons.Rounded.ArrowBack, null, tint = PurpleDark) }
            AppLogo(center = true)
            Spacer(Modifier.height(24.dp))
            Text("Precisa de leite para o seu bebê?", color = PurpleDark, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
            Text("Vamos te ajudar a encontrar um banco de leite próximo.", color = PurpleDark, fontSize = 16.sp)
            Spacer(Modifier.height(22.dp))
            DonationCard(
                title = "Banco de Leite",
                subtitle = "Encontre atendimento e informações com segurança.",
                button = "Buscar agora",
                image = R.drawable.milk_bank_card,
                onClick = goBack
            )
        }
        BottomMenu("home", goHome, goChat, goDonate, goProfile)
    }
}

@Composable
fun ReceiverBottomMenu(selected: String, nav: ReceiverNavActions, modifier: Modifier = Modifier) {
    Row(
        modifier
            .fillMaxWidth()
            .height(82.dp)
            .clip(RoundedCornerShape(topStart = 34.dp, topEnd = 34.dp))
            .background(if (LocalAccessibilityPrefs.current.highContrast) Color.Black else Color.White.copy(alpha = 0.88f))
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        BottomItem("Início", Icons.Rounded.Home, selected == "home", nav.goHome)
        BottomItem("Chat", Icons.Rounded.ChatBubble, selected == "chat", nav.goChat)
        BottomItem("Leite", Icons.Rounded.WaterDrop, selected == "milk", nav.goMilk)
        BottomItem("Perfil", Icons.Rounded.Person, selected == "profile", nav.goProfile)
    }
}
// Area principal da mae receptora.
@Composable
fun ReceiverHomeScreen(
    goRegister: () -> Unit,
    goQuantity: () -> Unit,
    goStatus: () -> Unit,
    goAvailable: () -> Unit,
    goTips: () -> Unit,
    goChat: () -> Unit,
    goAccessibility: () -> Unit,
    goHospitals: (UserLocation?, String) -> Unit,
    goRoleSelect: () -> Unit
) {
    AppBackground {
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            val sidePadding = when {
                maxWidth < 360.dp -> 12.dp
                maxWidth > 600.dp -> 28.dp
                else -> 16.dp
            }
            val verticalPadding = if (maxWidth < 360.dp) 14.dp else 20.dp
            val cardGap = if (maxWidth < 360.dp) 12.dp else 16.dp
            val profilePhotoSize = if (maxWidth < 360.dp) 56.dp else 66.dp
            val greetingSize = if (maxWidth < 360.dp) 24.sp else 27.sp
            val greetingLineHeight = if (maxWidth < 360.dp) 27.sp else 29.sp

            LazyColumn(
                modifier = Modifier
                    .fillMaxHeight()
                    .then(
                        if (maxWidth > 560.dp) {
                            Modifier.widthIn(max = 560.dp).align(Alignment.TopCenter)
                        } else {
                            Modifier.fillMaxWidth()
                        }
                    )
                    .padding(horizontal = sidePadding, vertical = verticalPadding),
                verticalArrangement = Arrangement.spacedBy(cardGap)
            ) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(painterResource(R.drawable.login_bg), null, Modifier.size(profilePhotoSize).clip(CircleShape), contentScale = ContentScale.Crop)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Marcia Lima", color = PurpleDark, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                            Text("Receptora ativa", color = PurpleMid, fontSize = 14.sp)
                        }
                        IconButton(onClick = goRoleSelect) {
                            Icon(Icons.Rounded.SwapHoriz, null, tint = PurpleDark)
                        }
                    }
                    Spacer(Modifier.height(18.dp))
                    Text("Que bom ter você com a gente!", color = PurpleDark, fontSize = greetingSize, lineHeight = greetingLineHeight, fontWeight = FontWeight.ExtraBold)
                    Text("Aqui, você recebe leite que alimenta e transforma vidas.", color = PurpleDark, fontSize = 16.sp, lineHeight = 22.sp, modifier = Modifier.padding(top = 6.dp))
                }
                item { ReceiverImageCard("Preciso de leite", R.drawable.receiver_preciso_leite_novo, goQuantity) }
                item { ReceiverImageCard("Dados do bebê", R.drawable.receiver_dados_bebe_novo, goRegister) }
                item { ReceiverImageCard("Status da solicitação", R.drawable.receiver_status_solicitacao_novo, goStatus) }
                item { ReceiverImageCard("Leite disponível", R.drawable.receiver_leite_disponivel_novo, goAvailable) }
                item { ReceiverLocationHospitalCard(onLocated = goHospitals) }
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Lilac.copy(alpha = 0.50f)),
                        shape = RoundedCornerShape(28.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            Text("Apoio e acessibilidade", color = PurpleDark, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                            BoxWithConstraints(Modifier.fillMaxWidth()) {
                                if (maxWidth < 280.dp) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Button(
                                            onClick = goChat,
                                            modifier = Modifier.fillMaxWidth().height(54.dp),
                                            shape = RoundedCornerShape(24.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = Purple)
                                        ) {
                                            Text("Chat", color = White, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                                        }
                                        OutlinedButton(
                                            onClick = goAccessibility,
                                            modifier = Modifier.fillMaxWidth().height(54.dp),
                                            shape = RoundedCornerShape(24.dp),
                                            border = androidx.compose.foundation.BorderStroke(2.dp, Purple),
                                            colors = ButtonDefaults.outlinedButtonColors(containerColor = White.copy(alpha = 0.82f))
                                        ) {
                                            Text("Acessibilidade", color = PurpleDark, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                                        }
                                    }
                                } else {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Button(
                                            onClick = goChat,
                                            modifier = Modifier.weight(1f).height(58.dp),
                                            shape = RoundedCornerShape(24.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = Purple)
                                        ) {
                                            Text("Chat", color = White, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                                        }
                                        OutlinedButton(
                                            onClick = goAccessibility,
                                            modifier = Modifier.weight(1f).height(58.dp),
                                            shape = RoundedCornerShape(24.dp),
                                            border = androidx.compose.foundation.BorderStroke(2.dp, Purple),
                                            colors = ButtonDefaults.outlinedButtonColors(containerColor = White.copy(alpha = 0.82f))
                                        ) {
                                            Text("Acessibilidade", color = PurpleDark, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        ReceiverBottomMenu("home", ReceiverNavActions(goHome = {}, goChat = goChat, goMilk = goQuantity, goProfile = goRegister))
    }
}

@Composable
fun ReceiverImageCard(
    description: String,
    @DrawableRes image: Int,
    onClick: () -> Unit,
    imageAspectRatio: Float = 584f / 199f
) {
    val cardShape = RoundedCornerShape(28.dp)

    Image(
        painterResource(image),
        contentDescription = description,
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(imageAspectRatio)
            .shadow(10.dp, cardShape, clip = false)
            .clip(cardShape)
            .clickable { onClick() },
        contentScale = ContentScale.Crop
    )
}

@Composable
fun ReceiverActionCard(title: String, button: String, icon: ImageVector, @DrawableRes image: Int, onClick: () -> Unit) {
    val cardShape = RoundedCornerShape(28.dp)
    val titleSize = if (title.length > 16) 19.sp else 20.sp

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(154.dp)
            .shadow(10.dp, cardShape, clip = false)
            .clip(cardShape)
            .clickable { onClick() }
    ) {
        Image(
            painterResource(image),
            null,
            Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            DarkPurple.copy(alpha = 0.28f),
                            Purple.copy(alpha = 0.58f),
                            DarkPurple.copy(alpha = 0.72f)
                        )
                    )
                )
        )
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            DarkPurple.copy(alpha = 0.64f),
                            Purple.copy(alpha = 0.34f),
                            Color.Transparent
                        )
                    )
                )
        )
        Row(
            Modifier
                .fillMaxSize()
                .padding(start = 20.dp, end = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = White, modifier = Modifier.size(38.dp))
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    color = White,
                    fontSize = titleSize,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    button,
                    color = White.copy(alpha = 0.94f),
                    fontSize = 14.sp,
                    lineHeight = 18.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            Box(
                Modifier
                    .width(72.dp)
                    .height(52.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .background(White.copy(alpha = 0.94f)),
                contentAlignment = Alignment.Center
            ) {
                Text("Abrir", color = PurpleDark, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

@Composable
fun ReceiverLocationHospitalCard(onLocated: (UserLocation?, String) -> Unit) {
    val context = LocalContext.current

    fun openHospitalsWithLocation() {
        requestCurrentUserLocation(context) { location ->
            onLocated(
                location,
                if (location != null) {
                    "Localização encontrada. Mostrando o banco de leite mais próximo de você."
                } else {
                    "Não foi possível acessar sua localização agora. Confira as opções abaixo."
                }
            )
        }
    }

    val locationPermissions = arrayOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    )
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        if (result.values.any { it }) {
            openHospitalsWithLocation()
        } else {
            onLocated(null, "Permissão de localização negada. Confira as opções abaixo.")
        }
    }

    ReceiverImageCard(
        description = "Hospitais próximos",
        image = R.drawable.receiver_hospitais_proximos_novo,
        imageAspectRatio = 1142f / 536f,
        onClick = {
            if (context.hasLocationPermission()) {
                openHospitalsWithLocation()
            } else {
                permissionLauncher.launch(locationPermissions)
            }
        }
    )
}

internal fun Context.hasLocationPermission(): Boolean =
    checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
        checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

internal fun requestCurrentUserLocation(context: Context, onResult: (UserLocation?) -> Unit) {
    if (!context.hasLocationPermission()) {
        onResult(null)
        return
    }

    val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
    if (locationManager == null) {
        onResult(null)
        return
    }

    val providers = listOf(
        LocationManager.GPS_PROVIDER,
        LocationManager.NETWORK_PROVIDER,
        LocationManager.PASSIVE_PROVIDER
    )

    val lastLocation = providers
        .mapNotNull { provider ->
            try {
                locationManager.getLastKnownLocation(provider)
            } catch (_: SecurityException) {
                null
            } catch (_: IllegalArgumentException) {
                null
            }
        }
        .maxByOrNull { it.time }

    if (lastLocation != null) {
        onResult(lastLocation.toUserLocation())
        return
    }

    val provider = providers.firstOrNull { provider ->
        try {
            locationManager.isProviderEnabled(provider)
        } catch (_: Exception) {
            false
        }
    }

    if (provider == null) {
        onResult(null)
        return
    }

    var delivered = false
    val listener = object : LocationListener {
        override fun onLocationChanged(location: Location) {
            if (!delivered) {
                delivered = true
                runCatching { locationManager.removeUpdates(this) }
                onResult(location.toUserLocation())
            }
        }
    }

    try {
        locationManager.requestSingleUpdate(provider, listener, Looper.getMainLooper())
        Handler(Looper.getMainLooper()).postDelayed({
            if (!delivered) {
                delivered = true
                runCatching { locationManager.removeUpdates(listener) }
                onResult(null)
            }
        }, 4000)
    } catch (_: SecurityException) {
        onResult(null)
    } catch (_: IllegalArgumentException) {
        onResult(null)
    }
}

internal fun Location.toUserLocation(): UserLocation = UserLocation(latitude, longitude)

@Composable
fun ReceiverPersonalDataScreen(goBack: () -> Unit, goNext: () -> Unit, nav: ReceiverNavActions) {
    var nome by rememberSaveable { mutableStateOf("Marcia Lima") }
    var cpf by rememberSaveable { mutableStateOf("123.456.789-00") }
    var nascimento by rememberSaveable { mutableStateOf("15/03/1992") }
    var telefone by rememberSaveable { mutableStateOf("(11) 98765-4321") }
    DataFlowScaffold("Dados Pessoais", 1, goBack, nav = nav, selectedNav = "profile") {
        Text("Fale um pouco sobre você.", color = PurpleDark, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
        DataInput("Seu nome completo:", nome) { nome = it }
        DataInput("CPF:", cpf) { cpf = it }
        DataInput("Data de nascimento:", nascimento) { nascimento = it }
        DataInput("Telefone:", telefone) { telefone = it }
        PrimaryButton("Próximo", Modifier.align(Alignment.End).width(132.dp), goNext)
    }
}

@Composable
fun ReceiverBabyDataScreen(goBack: () -> Unit, goNext: () -> Unit, nav: ReceiverNavActions) {
    var nome by rememberSaveable { mutableStateOf("Ana Lima") }
    var nascimento by rememberSaveable { mutableStateOf("15/02/2026") }
    var pesoNascer by rememberSaveable { mutableStateOf("1,2 kg") }
    var pesoAtual by rememberSaveable { mutableStateOf("1,4 kg") }
    DataFlowScaffold("Dados do Bebê", 2, goBack, nav = nav, selectedNav = "profile") {
        Text("Fale um pouco sobre seu bebê.", color = PurpleDark, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
        DataInput("Nome completo:", nome) { nome = it }
        DataInput("Peso ao nascer:", pesoNascer) { pesoNascer = it }
        DataInput("Data de nascimento:", nascimento) { nascimento = it }
        DataInput("Peso atual:", pesoAtual) { pesoAtual = it }
        PrimaryButton("Próximo", Modifier.align(Alignment.End).width(132.dp), goNext)
    }
}

@Composable
fun ReceiverQuantityScreen(goBack: () -> Unit, goNext: () -> Unit, nav: ReceiverNavActions) {
    var quantidade by rememberSaveable { mutableStateOf("750 ml") }
    var obs by rememberSaveable { mutableStateOf("") }
    ReceiverPlainScaffold(
        "Solicitar leite",
        goBack,
        nav = nav,
        selectedNav = "milk",
        heroImage = R.drawable.receiver_milk_request_header
    ) {
        Text("Informe a quantidade que você precisa receber", color = PurpleDark, fontSize = 19.sp, lineHeight = 24.sp, fontWeight = FontWeight.ExtraBold)
        DataInput("Quantidade de leite (ml)", quantidade) { quantidade = it }
        OutlinedTextField(
            value = obs,
            onValueChange = { obs = it },
            placeholder = { Text("Ex. alergias, restrições, preferências.") },
            modifier = Modifier.fillMaxWidth().height(120.dp),
            shape = RoundedCornerShape(14.dp)
        )
        Card(colors = CardDefaults.cardColors(containerColor = White), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
            Text("A quantidade pode variar conforme a disponibilidade de doadores.", color = PurpleDark, fontSize = 12.sp, modifier = Modifier.padding(14.dp))
        }
        PrimaryButton("Enviar solicitação", Modifier.fillMaxWidth(), goNext)
    }
}

@Composable
fun ReceiverStatusScreen(goBack: () -> Unit, goNext: () -> Unit, nav: ReceiverNavActions) {
    ReceiverPlainScaffold("Status da solicitação", goBack, nav = nav, selectedNav = "milk") {
        Text("Acompanhe sua solicitação", color = PurpleDark, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
        Text("Fique por dentro do status do seu pedido.", color = PurpleDark, fontSize = 13.sp)
        StatusLine("Solicitação enviada", "12/05/2026 - 10:30", true)
        StatusLine("Em análise", "14/05/2026 - 14:33", true)
        StatusLine("Leite disponível", "Pronto para retirada", false)
        StatusLine("Retirada concluída", "Aguardando confirmação", false)
        PrimaryButton("Entendi", Modifier.fillMaxWidth(), goNext)
    }
}

@Composable
fun StatusLine(title: String, subtitle: String, active: Boolean) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(if (active) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked, null, tint = if (active) Purple else Purple.copy(alpha = 0.45f), modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(10.dp))
        Column {
            Text(title, color = PurpleDark, fontWeight = FontWeight.Bold)
            Text(subtitle, color = PurpleDark, fontSize = 12.sp)
        }
    }
}

@Composable
fun ReceiverAvailableScreen(goHome: () -> Unit, goTips: () -> Unit, nav: ReceiverNavActions) {
    ReceiverPlainScaffold("Leite disponível", goHome, nav = nav, selectedNav = "milk") {
        Text("Seu leite está disponível!", color = PurpleDark, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
        Text("Você pode retirar no local escolhido.", color = PurpleDark, fontSize = 13.sp)
        Card(colors = CardDefaults.cardColors(containerColor = White), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("Informações para retirada", color = Purple, fontWeight = FontWeight.ExtraBold)
                Text("Local\nBanco de Leite\nHospital das Mães", color = PurpleDark, fontSize = 13.sp)
                Text("Endereço\nRua das Flores, 123 - São Paulo, SP", color = PurpleDark, fontSize = 13.sp)
                Text("Horário\nSeg a Sex - 8h às 16h", color = PurpleDark, fontSize = 13.sp)
            }
        }
        PrimaryButton("Já retirei o leite", Modifier.fillMaxWidth(), goHome)
        HospitalSecondaryButton("Ver detalhes", Modifier.fillMaxWidth(), goTips)
    }
}

@Composable
fun ReceiverTipsScreen(goHome: () -> Unit, nav: ReceiverNavActions) {
    ReceiverPlainScaffold("Dicas importantes", goHome, nav = nav, selectedNav = "milk") {
        Text("Dicas importantes", color = PurpleDark, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
        Text("Algumas orientações para o uso e armazenamento do leite.", color = PurpleDark, fontSize = 13.sp)
        Card(colors = CardDefaults.cardColors(containerColor = White), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                Text("Armazene o leite imediatamente após receber.", color = PurpleDark)
                Text("Mantenha em temperatura de -16 °C.", color = PurpleDark)
                Text("Utilize conforme orientação de um profissional de saúde.", color = PurpleDark)
                Text("Em caso de dúvidas, fale conosco.", color = PurpleDark)
            }
        }
        PrimaryButton("Entendi", Modifier.fillMaxWidth(), goHome)
    }
}

@Composable
fun ReceiverChatScreen(goBack: () -> Unit, nav: ReceiverNavActions) {
    var draftMessage by rememberSaveable { mutableStateOf("") }
    val messages = remember {
        mutableStateListOf(
            ChatMessage("Olá! Como podemos te ajudar hoje?", true),
            ChatMessage("Tenho dúvidas sobre o armazenamento", false),
            ChatMessage("Claro! Vamos te orientar com base nas informações necessárias.", true)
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
                tipo = "mensagem_chat_receptora",
                dados = JSONObject().apply {
                    put("mensagem", text)
                }
            )
        }
    }

    ReceiverPlainScaffold("Fale com a gente", goBack, nav = nav, selectedNav = "chat") {
        Text("Fale com a gente", color = PurpleDark, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
        Text("Nossa equipe está aqui para te ajudar.", color = PurpleDark, fontSize = 13.sp)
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
                modifier = Modifier.weight(1f).background(White, RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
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
}

@Composable
fun ReceiverPlainScaffold(
    title: String,
    onBack: () -> Unit,
    nav: ReceiverNavActions,
    selectedNav: String,
    @DrawableRes heroImage: Int? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Lilac, Color(0xFFF8F3FF), Color.White)))) {
        Column(Modifier.fillMaxSize()) {
            if (heroImage != null) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(230.dp)
                ) {
                    Image(
                        painterResource(heroImage),
                        null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        DarkPurple.copy(alpha = 0.64f),
                                        Purple.copy(alpha = 0.38f),
                                        Color(0xFFF8F3FF)
                                    )
                                )
                            )
                    )
                    Column(
                        Modifier
                            .fillMaxSize()
                            .padding(horizontal = 20.dp, vertical = 24.dp),
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Text(title, color = White, fontSize = 16.sp, lineHeight = 20.sp, fontWeight = FontWeight.ExtraBold)
                        Spacer(Modifier.height(14.dp))
                        HeroBackButton(onBack)
                    }
                }
                Column(
                    Modifier
                        .weight(1f)
                        .padding(horizontal = 18.dp)
                        .padding(top = 20.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    content = content
                )
            } else {
                Column(
                    Modifier
                        .weight(1f)
                        .padding(horizontal = 18.dp, vertical = 24.dp)
                ) {
                    Text(title, color = White.copy(alpha = 0.86f), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    BackPillButton(onBack)
                    Spacer(Modifier.height(28.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(16.dp), content = content)
                }
            }
            ReceiverBottomMenu(selectedNav, nav)
        }
    }
}
