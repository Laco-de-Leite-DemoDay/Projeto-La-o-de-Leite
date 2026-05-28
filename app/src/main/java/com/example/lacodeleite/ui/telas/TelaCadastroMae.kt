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
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

// Fluxo inicial de cadastro e documentos da mae.
// Cadastro inicial usado antes da escolha de perfil.
internal data class MotherDocument(
    val key: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector
)

internal val RequiredMotherDocuments = listOf(
    MotherDocument("documento_frente", "Documento com foto", "RG ou CNH - frente", Icons.Rounded.Description),
    MotherDocument("documento_verso", "Verso do documento", "Foto clara do verso", Icons.Rounded.Description),
    MotherDocument("comprovante_residencia", "Comprovante de residência", "Ajuda a organizar coletas e entregas", Icons.Rounded.Home),
    MotherDocument("cartao_sus", "Cartão SUS ou pré-natal", "Apoia a validação de saúde", Icons.Rounded.HealthAndSafety)
)

@Composable
fun MotherOnboardingScreen(onComplete: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var step by rememberSaveable { mutableStateOf(0) }
    var nome by rememberSaveable { mutableStateOf("") }
    var cpf by rememberSaveable { mutableStateOf("") }
    var nascimento by rememberSaveable { mutableStateOf("") }
    var telefone by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var endereco by rememberSaveable { mutableStateOf("") }
    var cidadeUf by rememberSaveable { mutableStateOf("") }
    var contatoEmergencia by rememberSaveable { mutableStateOf("") }
    var partoNascimento by rememberSaveable { mutableStateOf("") }
    var observacoesSaude by rememberSaveable { mutableStateOf("") }
    var aceitaTermos by rememberSaveable { mutableStateOf(false) }
    var validationMessage by rememberSaveable { mutableStateOf("") }
    var documentBeingCaptured by rememberSaveable { mutableStateOf<String?>(null) }
    val documentPhotos = remember { mutableStateMapOf<String, Bitmap>() }
    val documentPaths = remember { mutableStateMapOf<String, String>() }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        val documentKey = documentBeingCaptured
        if (bitmap != null && documentKey != null) {
            documentPhotos[documentKey] = bitmap
            documentPaths[documentKey] = saveMotherDocumentPhoto(context, documentKey, bitmap)
            validationMessage = "Documento salvo para validação."
        }
        documentBeingCaptured = null
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            cameraLauncher.launch(null)
        } else {
            documentBeingCaptured = null
            validationMessage = "Permita o uso da câmera para tirar foto dos documentos."
        }
    }

    fun captureDocument(key: String) {
        documentBeingCaptured = key
        if (context.checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            cameraLauncher.launch(null)
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    fun validateAndContinue() {
        // Cadastro demonstrativo: salva o que tiver preenchido, mas nao bloqueia a entrada.
        validationMessage = ""
        scope.launch {
            ApiClient.enviarColeta(
                tipo = "cadastro_inicial_mae_demo",
                usuarioId = email.takeIf { it.isNotBlank() },
                dados = JSONObject().apply {
                    put("nome", nome)
                    put("cpf", cpf)
                    put("nascimento", nascimento)
                    put("telefone", telefone)
                    put("email", email)
                    put("endereco", endereco)
                    put("cidadeUf", cidadeUf)
                    put("contatoEmergencia", contatoEmergencia)
                    put("partoNascimento", partoNascimento)
                    put("observacoesSaude", observacoesSaude)
                    put("termosAceitos", aceitaTermos)
                    put("documentos", JSONArray().apply {
                        RequiredMotherDocuments.forEach { document ->
                            put(JSONObject().apply {
                                put("tipo", document.key)
                                put("arquivoLocal", documentPaths[document.key].orEmpty())
                                put(
                                    "status",
                                    if (document.key in documentPaths) {
                                        "salvo_para_validacao"
                                    } else {
                                        "nao_enviado_no_prototipo"
                                    }
                                )
                            })
                        }
                    })
                    put("validacao", "ignorada_no_prototipo")
                }
            )
        }
        onComplete()
    }
    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFF8F3FF), Color(0xFFE9DDFF), Lilac)))
    ) {
        LazyColumn(
            Modifier.fillMaxSize().padding(horizontal = 22.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                AppLogoRoxa(center = true)
                Spacer(Modifier.height(12.dp))
                Text("Cadastro da mãe", color = PurpleDark, fontSize = 28.sp, lineHeight = 31.sp, fontWeight = FontWeight.ExtraBold)
                Text("Este cadastro é demonstrativo. Você pode pular sem preencher tudo.", color = PurpleDark, fontSize = 14.sp, lineHeight = 20.sp)
                Spacer(Modifier.height(14.dp))
                MotherOnboardingProgress(step)
            }

            item {
                when (step) {
                    0 -> MotherOnboardingCard(Icons.Rounded.Person, "Dados pessoais") {
                        DataInput("Nome completo", nome, "Ex. Marta Andrade Silva") { nome = it }
                        DataInput("CPF", cpf, "000.000.000-00") { cpf = it }
                        DataInput("Data de nascimento", nascimento, "dd/mm/aaaa") { nascimento = it }
                        DataInput("Telefone/WhatsApp", telefone, "(00) 00000-0000") { telefone = it }
                        DataInput("E-mail", email, "seuemail@exemplo.com") { email = it }
                    }
                    1 -> MotherOnboardingCard(Icons.Rounded.Home, "Endereço e contato") {
                        DataInput("Endereço completo", endereco, "Rua, número, bairro e complemento") { endereco = it }
                        DataInput("Cidade e estado", cidadeUf, "São Paulo - SP") { cidadeUf = it }
                        DataInput("Contato de emergência", contatoEmergencia, "(00) 00000-0000") { contatoEmergencia = it }
                        PurpleNotice("Esse endereço ajuda o banco de leite a organizar coleta, entrega e atendimento próximo.")
                    }
                    2 -> MotherOnboardingCard(Icons.Rounded.HealthAndSafety, "Informações de saúde") {
                        DataInput("Data do parto ou nascimento do bebê", partoNascimento, "dd/mm/aaaa") { partoNascimento = it }
                        OutlinedTextField(
                            value = observacoesSaude,
                            onValueChange = { observacoesSaude = it },
                            placeholder = { Text("Medicamentos, alergias, intercorrências ou observações importantes.") },
                            modifier = Modifier.fillMaxWidth().height(130.dp),
                            shape = RoundedCornerShape(18.dp)
                        )
                        PurpleNotice("A equipe do banco de leite revisa essas informações antes de liberar doação ou recebimento.")
                    }
                    else -> MotherOnboardingCard(Icons.Rounded.PhotoCamera, "Documentos para validação") {
                        Text("Os documentos são opcionais neste protótipo. Toque em Entrar no app para continuar.", color = PurpleDark, fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Bold)
                        RequiredMotherDocuments.forEach { document ->
                            DocumentCaptureCard(
                                document = document,
                                photo = documentPhotos[document.key],
                                saved = document.key in documentPaths,
                                onCapture = { captureDocument(document.key) }
                            )
                        }
                        Row(verticalAlignment = Alignment.Top) {
                            Checkbox(
                                checked = aceitaTermos,
                                onCheckedChange = { aceitaTermos = it },
                                colors = CheckboxDefaults.colors(checkedColor = Purple)
                            )
                            Text(
                                "Autorizo o uso desses dados e documentos para validação do cadastro no protótipo.",
                                color = PurpleDark,
                                fontSize = 12.sp,
                                lineHeight = 16.sp,
                                modifier = Modifier.padding(top = 12.dp)
                            )
                        }
                    }
                }
            }

            if (validationMessage.isNotBlank()) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = White.copy(alpha = 0.94f)), shape = RoundedCornerShape(18.dp)) {
                        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Info, null, tint = Purple)
                            Spacer(Modifier.width(10.dp))
                            Text(validationMessage, color = PurpleDark, fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (step > 0) {
                        HospitalSecondaryButton("Voltar", Modifier.weight(1f)) { step-- }
                    }
                    PrimaryButton(
                        if (step < 3) "Continuar" else "Entrar no app",
                        Modifier.weight(1f)
                    ) {
                        validationMessage = ""
                        if (step < 3) step++ else validateAndContinue()
                    }
                }
            }
        }
    }
}

@Composable
internal fun MotherOnboardingProgress(step: Int) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        repeat(4) { index ->
            Box(
                Modifier
                    .weight(1f)
                    .height(8.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (index <= step) Purple else White.copy(alpha = 0.70f))
            )
        }
    }
}

@Composable
internal fun MotherOnboardingCard(icon: ImageVector, title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = White.copy(alpha = 0.94f)), shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(46.dp).clip(RoundedCornerShape(16.dp)).background(Purple), contentAlignment = Alignment.Center) {
                    Icon(icon, null, tint = White, modifier = Modifier.size(27.dp))
                }
                Spacer(Modifier.width(12.dp))
                Text(
                    title,
                    color = PurpleDark,
                    fontSize = 21.sp,
                    lineHeight = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
            content()
        }
    }
}

@Composable
internal fun DocumentCaptureCard(document: MotherDocument, photo: Bitmap?, saved: Boolean, onCapture: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Lilac.copy(alpha = 0.24f))
            .border(1.dp, Purple.copy(alpha = 0.20f), RoundedCornerShape(18.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(58.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(White.copy(alpha = 0.92f)),
            contentAlignment = Alignment.Center
        ) {
            if (photo != null) {
                Image(photo.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            } else {
                Icon(document.icon, null, tint = Purple, modifier = Modifier.size(28.dp))
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(document.title, color = PurpleDark, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, lineHeight = 17.sp)
            Text(document.subtitle, color = PurpleDark, fontSize = 12.sp, lineHeight = 15.sp)
            if (saved) {
                Text("Salvo para validação", color = Success, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
        IconButton(onClick = onCapture) {
            Icon(Icons.Rounded.PhotoCamera, null, tint = PurpleDark)
        }
    }
}

internal fun saveMotherDocumentPhoto(context: Context, key: String, bitmap: Bitmap): String {
    val folder = File(context.filesDir, "cadastro_mae_docs").apply { mkdirs() }
    val file = File(folder, "${key}_${System.currentTimeMillis()}.jpg")
    FileOutputStream(file).use { stream ->
        bitmap.compress(Bitmap.CompressFormat.JPEG, 92, stream)
    }
    return file.absolutePath
}
