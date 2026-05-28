package com.example.lacodeleite

import android.speech.tts.TextToSpeech
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

// Controla estado global, leitura guiada e troca de telas.
@Composable
fun AppRoot() {
    val context = LocalContext.current

    // Leitura guiada: quando a tela muda, o app fala uma frase curta.
    var ttsReady by remember { mutableStateOf(false) }
    val tts = remember {
        TextToSpeech(context) { status ->
            ttsReady = status == TextToSpeech.SUCCESS
        }
    }

    DisposableEffect(tts) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    LaunchedEffect(ttsReady) {
        if (ttsReady) {
            tts.language = Locale("pt", "BR")
        }
    }

    // Navegacao simples por enum, suficiente para este prototipo.
    var screen by remember { mutableStateOf(Screen.WELCOME) }
    var appRole by rememberSaveable { mutableStateOf("donor") }
    var largeText by rememberSaveable { mutableStateOf(false) }
    var highContrast by rememberSaveable { mutableStateOf(false) }
    var guidedReading by rememberSaveable { mutableStateOf(true) }
    var selectedHospitalName by rememberSaveable { mutableStateOf("Hospital da luz") }
    var chatBackToHospitals by rememberSaveable { mutableStateOf(false) }
    var selectingDonationHospital by rememberSaveable { mutableStateOf(false) }
    var registeredDonationQuantity by rememberSaveable { mutableStateOf("") }
    var userLocationLatitude by rememberSaveable { mutableStateOf<Double?>(null) }
    var userLocationLongitude by rememberSaveable { mutableStateOf<Double?>(null) }
    var hospitalLocationMessage by rememberSaveable { mutableStateOf("") }
    val userLocation = userLocationLatitude?.let { latitude ->
        userLocationLongitude?.let { longitude -> UserLocation(latitude, longitude) }
    }
    val accessibilityPrefs = AccessibilityPrefs(largeText, highContrast, guidedReading)
    val speakGuided: (String) -> Unit = { message ->
        if (guidedReading && ttsReady) {
            tts.stop()
            tts.speak(message, TextToSpeech.QUEUE_FLUSH, null, "guided-reading")
        }
    }

    LaunchedEffect(screen, guidedReading, ttsReady) {
        if (guidedReading && ttsReady) {
            speakGuided(screen.guidedMessage())
        }
    }

    AccessibilityAppTheme(accessibilityPrefs) {
        CompositionLocalProvider(LocalGuidedSpeaker provides speakGuided) {
            when (screen) {
        Screen.WELCOME -> WelcomeScreen(
            onEnter = { screen = Screen.MOTHER_ONBOARDING }
        )

        Screen.MOTHER_ONBOARDING -> MotherOnboardingScreen(
            onComplete = { screen = Screen.ROLE_SELECT }
        )

        Screen.ROLE_SELECT -> RoleSelectionScreen(
            onDonor = {
                appRole = "donor"
                screen = Screen.LOGIN
            },
            onReceiver = {
                appRole = "receiver"
                screen = Screen.RECEIVER_HOME
            }
        )

        Screen.LOGIN -> LoginScreen(onEnter = { screen = if (appRole == "receiver") Screen.RECEIVER_HOME else Screen.HOME }, onRegister = { screen = if (appRole == "receiver") Screen.RECEIVER_REGISTER else Screen.REGISTER })

        Screen.REGISTER -> EditProfileScreen(
            goBack = { screen = Screen.LOGIN },
            goSave = { screen = Screen.HOME },
            flowTitle = "Dados Pessoais"
        )

        Screen.RECEIVER_REGISTER -> ReceiverPersonalDataScreen(
            goBack = { screen = Screen.RECEIVER_HOME },
            goNext = { screen = Screen.RECEIVER_BABY },
            nav = ReceiverNavActions(
                goHome = { screen = Screen.RECEIVER_HOME },
                goChat = { screen = Screen.RECEIVER_CHAT },
                goMilk = { screen = Screen.RECEIVER_QUANTITY },
                goProfile = { screen = Screen.RECEIVER_REGISTER }
            )
        )

        Screen.RECEIVER_BABY -> ReceiverBabyDataScreen(
            goBack = { screen = Screen.RECEIVER_REGISTER },
            goNext = { screen = Screen.RECEIVER_QUANTITY },
            nav = ReceiverNavActions(
                goHome = { screen = Screen.RECEIVER_HOME },
                goChat = { screen = Screen.RECEIVER_CHAT },
                goMilk = { screen = Screen.RECEIVER_QUANTITY },
                goProfile = { screen = Screen.RECEIVER_REGISTER }
            )
        )

        Screen.RECEIVER_QUANTITY -> ReceiverQuantityScreen(
            goBack = { screen = Screen.RECEIVER_BABY },
            goNext = { screen = Screen.RECEIVER_STATUS },
            nav = ReceiverNavActions(
                goHome = { screen = Screen.RECEIVER_HOME },
                goChat = { screen = Screen.RECEIVER_CHAT },
                goMilk = { screen = Screen.RECEIVER_QUANTITY },
                goProfile = { screen = Screen.RECEIVER_REGISTER }
            )
        )

        Screen.RECEIVER_STATUS -> ReceiverStatusScreen(
            goBack = { screen = Screen.RECEIVER_HOME },
            goNext = { screen = Screen.RECEIVER_AVAILABLE },
            nav = ReceiverNavActions(
                goHome = { screen = Screen.RECEIVER_HOME },
                goChat = { screen = Screen.RECEIVER_CHAT },
                goMilk = { screen = Screen.RECEIVER_QUANTITY },
                goProfile = { screen = Screen.RECEIVER_REGISTER }
            )
        )

        Screen.RECEIVER_AVAILABLE -> ReceiverAvailableScreen(
            goHome = { screen = Screen.RECEIVER_HOME },
            goTips = { screen = Screen.RECEIVER_TIPS },
            nav = ReceiverNavActions(
                goHome = { screen = Screen.RECEIVER_HOME },
                goChat = { screen = Screen.RECEIVER_CHAT },
                goMilk = { screen = Screen.RECEIVER_QUANTITY },
                goProfile = { screen = Screen.RECEIVER_REGISTER }
            )
        )

        Screen.RECEIVER_TIPS -> ReceiverTipsScreen(
            goHome = { screen = Screen.RECEIVER_HOME },
            nav = ReceiverNavActions(
                goHome = { screen = Screen.RECEIVER_HOME },
                goChat = { screen = Screen.RECEIVER_CHAT },
                goMilk = { screen = Screen.RECEIVER_QUANTITY },
                goProfile = { screen = Screen.RECEIVER_REGISTER }
            )
        )

        Screen.RECEIVER_CHAT -> ReceiverChatScreen(
            goBack = { screen = Screen.RECEIVER_HOME },
            nav = ReceiverNavActions(
                goHome = { screen = Screen.RECEIVER_HOME },
                goChat = { screen = Screen.RECEIVER_CHAT },
                goMilk = { screen = Screen.RECEIVER_QUANTITY },
                goProfile = { screen = Screen.RECEIVER_REGISTER }
            )
        )

        Screen.RECEIVER_HOME -> ReceiverHomeScreen(
            goRegister = { screen = Screen.RECEIVER_REGISTER },
            goQuantity = { screen = Screen.RECEIVER_QUANTITY },
            goStatus = { screen = Screen.RECEIVER_STATUS },
            goAvailable = { screen = Screen.RECEIVER_AVAILABLE },
            goTips = { screen = Screen.RECEIVER_TIPS },
            goChat = { screen = Screen.RECEIVER_CHAT },
            goAccessibility = { screen = Screen.ACCESSIBILITY },
            goHospitals = { location, message ->
                userLocationLatitude = location?.latitude
                userLocationLongitude = location?.longitude
                hospitalLocationMessage = message
                selectingDonationHospital = false
                screen = Screen.HOSPITALS
            },
            goRoleSelect = { screen = Screen.ROLE_SELECT }
        )

        Screen.HOME -> HomeScreen(
            goHome = { screen = Screen.HOME },
            goChat = { screen = Screen.CHAT },
            goDonate = { screen = Screen.TRIAGE },
            goProfile = { screen = Screen.PROFILE },
            goHospitals = {
                userLocationLatitude = null
                userLocationLongitude = null
                hospitalLocationMessage = ""
                selectingDonationHospital = false
                screen = Screen.HOSPITALS
            },
            goReceive = { screen = Screen.RECEIVE }
        )

        Screen.PROFILE -> ProfileScreen(
            goHome = { screen = Screen.HOME },
            goChat = { screen = Screen.CHAT },
            goDonate = { screen = Screen.TRIAGE },
            goProfile = { screen = Screen.PROFILE },
            goEditProfile = { screen = Screen.EDIT_PROFILE },
            goAccessibility = { screen = Screen.ACCESSIBILITY },
            goSupport = { screen = Screen.SUPPORT },
            goSettings = { screen = Screen.SETTINGS }
        )

        Screen.CHAT -> ChatScreen(
            goHome = { screen = Screen.HOME },
            goChatDetail = { hospitalName ->
                selectedHospitalName = hospitalName
                chatBackToHospitals = false
                screen = Screen.CHAT_DETAIL
            },
            goDonate = { screen = Screen.TRIAGE },
            goProfile = { screen = Screen.PROFILE }
        )

        Screen.CHAT_DETAIL -> ChatDetailScreen(
            hospitalName = selectedHospitalName,
            goBack = { screen = if (chatBackToHospitals) Screen.HOSPITALS else Screen.CHAT },
            goHome = { screen = Screen.HOME },
            goChat = { screen = Screen.CHAT },
            goDonate = { screen = Screen.TRIAGE },
            goProfile = { screen = Screen.PROFILE }
        )

        Screen.HOSPITALS -> HospitalsScreen(
            goBack = { screen = if (appRole == "receiver" && !selectingDonationHospital) Screen.RECEIVER_HOME else Screen.HOME },
            goHome = { screen = if (appRole == "receiver" && !selectingDonationHospital) Screen.RECEIVER_HOME else Screen.HOME },
            goChat = { screen = if (appRole == "receiver" && !selectingDonationHospital) Screen.RECEIVER_CHAT else Screen.CHAT },
            goDonate = { screen = Screen.TRIAGE },
            goProfile = { screen = if (appRole == "receiver" && !selectingDonationHospital) Screen.RECEIVER_REGISTER else Screen.PROFILE },
            isDonationSelection = selectingDonationHospital,
            userLocation = userLocation,
            locationMessage = hospitalLocationMessage,
            onSelectHospital = { hospitalName ->
                selectedHospitalName = hospitalName
                screen = Screen.DONATION_DETAILS
            },
            receiverNav = if (appRole == "receiver" && !selectingDonationHospital) {
                ReceiverNavActions(
                    goHome = { screen = Screen.RECEIVER_HOME },
                    goChat = { screen = Screen.RECEIVER_CHAT },
                    goMilk = { screen = Screen.RECEIVER_QUANTITY },
                    goProfile = { screen = Screen.RECEIVER_REGISTER }
                )
            } else {
                null
            },
            openHospitalContact = { hospitalName ->
                if (appRole == "receiver" && !selectingDonationHospital) {
                    screen = Screen.RECEIVER_CHAT
                } else {
                    selectedHospitalName = hospitalName
                    chatBackToHospitals = true
                    screen = Screen.CHAT_DETAIL
                }
            }
        )

        Screen.DONATION_DETAILS -> DonationDetailsScreen(
            hospitalName = selectedHospitalName,
            goBack = { screen = Screen.HOSPITALS },
            goHome = {
                selectingDonationHospital = false
                screen = Screen.HOME
            },
            goChat = {
                selectingDonationHospital = false
                screen = Screen.CHAT
            },
            goDonate = { screen = Screen.TRIAGE },
            goProfile = {
                selectingDonationHospital = false
                screen = Screen.PROFILE
            },
            onSubmit = { quantity ->
                registeredDonationQuantity = quantity
                screen = Screen.DONATION_COLLECTION_STATUS
            }
        )

        Screen.DONATION_COLLECTION_STATUS -> DonationCollectionStatusScreen(
            hospitalName = selectedHospitalName,
            quantity = registeredDonationQuantity,
            goHome = {
                selectingDonationHospital = false
                screen = Screen.HOME
            },
            goChat = {
                selectingDonationHospital = false
                screen = Screen.CHAT
            },
            goDonate = { screen = Screen.TRIAGE },
            goProfile = {
                selectingDonationHospital = false
                screen = Screen.PROFILE
            }
        )

        Screen.RECEIVE -> ReceiveScreen(
            goBack = { screen = Screen.HOME },
            goHome = { screen = Screen.HOME },
            goChat = { screen = Screen.CHAT },
            goDonate = { screen = Screen.TRIAGE },
            goProfile = { screen = Screen.PROFILE }
        )


        Screen.EDIT_PROFILE -> EditProfileScreen(
            goBack = { screen = if (appRole == "receiver") Screen.RECEIVER_HOME else Screen.PROFILE },
            goSave = { screen = Screen.PROFILE },
            goHome = { screen = if (appRole == "receiver") Screen.RECEIVER_HOME else Screen.HOME },
            goChat = { screen = if (appRole == "receiver") Screen.RECEIVER_CHAT else Screen.CHAT },
            goDonate = { screen = Screen.TRIAGE },
            goProfile = { screen = if (appRole == "receiver") Screen.RECEIVER_REGISTER else Screen.PROFILE }
        )

        Screen.TRIAGE -> TriageScreen(
            goBack = { screen = Screen.HOME },
            goFinish = {
                selectingDonationHospital = true
                screen = Screen.HOSPITALS
            },
            goHome = { screen = Screen.HOME },
            goChat = { screen = Screen.CHAT },
            goDonate = { screen = Screen.TRIAGE },
            goProfile = { screen = Screen.PROFILE }
        )


        Screen.ACCESSIBILITY -> AccessibilityScreen(
                prefs = accessibilityPrefs,
                onPrefsChange = { updated ->
                    largeText = updated.largeText
                    highContrast = updated.highContrast
                    guidedReading = updated.guidedReading
                },
                goBack = { screen = if (appRole == "receiver") Screen.RECEIVER_HOME else Screen.PROFILE }
            )

        Screen.SUPPORT -> SupportScreen(
                goBack = { screen = if (appRole == "receiver") Screen.RECEIVER_HOME else Screen.PROFILE }
            )

            Screen.SETTINGS -> SettingsScreen(
                goBack = { screen = if (appRole == "receiver") Screen.RECEIVER_HOME else Screen.PROFILE }
            )
            }
        }
    }
}

internal fun Screen.guidedMessage(): String = when (this) {
    Screen.WELCOME -> "Tela inicial do Laco de Leite. Toque em entrar para iniciar o cadastro."
    Screen.MOTHER_ONBOARDING -> "Cadastro inicial demonstrativo. Você pode avançar sem preencher tudo."
    Screen.ROLE_SELECT -> "Escolha se voce quer doar leite ou receber leite."
    Screen.RECEIVER_HOME -> "Area da mae receptora. Aqui voce pode solicitar leite, acompanhar o pedido e pedir ajuda."
    Screen.RECEIVER_REGISTER -> "Cadastro da mae receptora. Preencha seus dados pessoais."
    Screen.RECEIVER_BABY -> "Dados do bebe. Informe nome, nascimento e peso."
    Screen.RECEIVER_QUANTITY -> "Solicitacao de leite. Informe a quantidade que precisa receber."
    Screen.RECEIVER_STATUS -> "Status da solicitacao. Acompanhe cada etapa do pedido."
    Screen.RECEIVER_AVAILABLE -> "Leite disponivel. Veja local, endereco e horario de retirada."
    Screen.RECEIVER_TIPS -> "Dicas importantes sobre uso e armazenamento do leite."
    Screen.RECEIVER_CHAT -> "Chat de apoio para tirar duvidas sobre recebimento do leite."
    Screen.LOGIN -> "Tela de login. Digite seu e-mail e senha para entrar."
    Screen.REGISTER -> "Tela de cadastro. Preencha seus dados pessoais e envie seus exames."
    Screen.HOME -> "Tela inicial. Escolha doar, receber leite, conversar no chat ou ver seu perfil."
    Screen.PROFILE -> "Tela de perfil. Aqui voce encontra configuracoes, acessibilidade e suporte."
    Screen.CHAT -> "Tela de chat. Selecione uma conversa para abrir."
    Screen.CHAT_DETAIL -> "Conversa aberta. Leia as mensagens e acompanhe a orientacao."
    Screen.HOSPITALS -> "Tela de hospitais. Veja os bancos de leite e unidades proximas."
    Screen.DONATION_DETAILS -> "Informacoes da doacao. Informe a quantidade de leite e leia as instrucoes de coleta."
    Screen.DONATION_COLLECTION_STATUS -> "Coleta registrada. Acompanhe quando a equipe estiver em rota para sua casa."
    Screen.RECEIVE -> "Tela para receber leite. Confira as informacoes e orientacoes."
    Screen.EDIT_PROFILE -> "Tela de editar perfil. Atualize seus dados e salve."
    Screen.TRIAGE -> "Tela de triagem. Responda uma pergunta por vez."
    Screen.ACCESSIBILITY -> "Tela de acessibilidade. Ative fonte maior, alto contraste ou leitura guiada."
    Screen.SUPPORT -> "Tela de suporte. Escreva sua duvida ou mensagem para a equipe."
    Screen.SETTINGS -> "Tela de configuracoes. Ajuste notificacoes e opcoes do prototipo."
}
