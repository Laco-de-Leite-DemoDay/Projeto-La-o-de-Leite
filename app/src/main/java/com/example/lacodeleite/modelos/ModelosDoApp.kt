package com.example.lacodeleite


// Modelos simples compartilhados entre telas e navegacao.
data class AccessibilityPrefs(
    val largeText: Boolean = false,
    val highContrast: Boolean = false,
    val guidedReading: Boolean = true
)

data class UserLocation(
    val latitude: Double,
    val longitude: Double
)

internal data class ChatMessage(
    val text: String,
    val fromHospital: Boolean
)

internal data class HospitalOption(
    val name: String,
    val milk: String,
    val address: String,
    val distance: String,
    val hours: String,
    val service: String,
    val latitude: Double,
    val longitude: Double
)

internal val HospitalOptions = listOf(
    HospitalOption(
        "Hospital e Maternidade Santa Joana",
        "Banco de leite: 150 Litros",
        "Rua Dr. Alceu de Campos Rodrigues, 95 Vila Nova Conceição",
        "5,0 km",
        "Segunda a sexta, 8h às 17h",
        "Orientação para doação, cadastro e entrega de leite humano.",
        -23.5959,
        -46.6721
    ),
    HospitalOption(
        "Hospital e Maternidade São Luiz",
        "Banco de leite: 150 Litros",
        "Rua Dr. Alceu de Campos Rodrigues, 95 Vila Nova Conceição",
        "5,0 km",
        "Segunda a sexta, 8h às 17h",
        "Atendimento para dúvidas, triagem e acompanhamento da doadora.",
        -23.5928,
        -46.6748
    ),
    HospitalOption(
        "Hospital Israelita Albert Einstein",
        "Banco de leite: 190 Litros",
        "Av. Albert Einstein, 627 - Morumbi",
        "6,0 km",
        "Segunda a sábado, 8h às 18h",
        "Banco de leite com orientação sobre coleta, armazenamento e retirada.",
        -23.5993,
        -46.7159
    ),
    HospitalOption(
        "Hospital Sírio-Libanês",
        "Banco de leite: 150 Litros",
        "Rua Dona Adma Jafet, 91 - Bela Vista",
        "8,0 km",
        "Segunda a sexta, 9h às 17h",
        "Equipe disponível para informações sobre disponibilidade e doação.",
        -23.5574,
        -46.6564
    )
)

data class ReceiverNavActions(
    val goHome: () -> Unit,
    val goChat: () -> Unit,
    val goMilk: () -> Unit,
    val goProfile: () -> Unit
)
