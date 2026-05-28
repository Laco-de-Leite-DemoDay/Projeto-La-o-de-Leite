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

// Cadastro, edicao de perfil e componentes do fluxo de dados.
// Cadastro e edicao de dados pessoais.
@Composable
fun EditProfileScreen(
    goBack: () -> Unit,
    goSave: () -> Unit,
    flowTitle: String = "Dados Pessoais",
    goHome: () -> Unit = {},
    goChat: () -> Unit = {},
    goDonate: () -> Unit = {},
    goProfile: () -> Unit = {}
) {
    var step by rememberSaveable { mutableStateOf(0) }
    var nome by rememberSaveable { mutableStateOf("Marta Andrade Silva") }
    var cpf by rememberSaveable { mutableStateOf("123.456.789-00") }
    var nascimento by rememberSaveable { mutableStateOf("15/03/1992") }
    var telefone by rememberSaveable { mutableStateOf("(11) 98765-4321") }
    var email by rememberSaveable { mutableStateOf("marta@email.com") }
    var endereco by rememberSaveable { mutableStateOf("São Paulo - SP") }
    val scope = rememberCoroutineScope()

    DataFlowScaffold(
        title = flowTitle,
        step = step,
        onBack = {
            if (step > 0) step-- else goBack()
        },
        goHome = goHome,
        goChat = goChat,
        goDonate = goDonate,
        goProfile = goProfile
    ) {
        when (step) {
            0 -> PersonalWelcomeStep(onNext = { step = 1 })
            1 -> PersonalFormStep(
                nome = nome,
                onNome = { nome = it },
                cpf = cpf,
                onCpf = { cpf = it },
                nascimento = nascimento,
                onNascimento = { nascimento = it },
                telefone = telefone,
                onTelefone = { telefone = it },
                email = email,
                onEmail = { email = it },
                endereco = endereco,
                onEndereco = { endereco = it },
                onNext = { step = 2 }
            )
            2 -> ExamUploadChoiceStep(onNext = { step = 3 })
            3 -> ExamReviewStep(onNext = { step = 4 })
            else -> PersonalSuccessStep(
                onFinish = {
                    scope.launch {
                        ApiClient.enviarColeta(
                            tipo = "perfil_atualizado",
                            usuarioId = email,
                            dados = JSONObject().apply {
                                put("nome", nome)
                                put("cpf", cpf)
                                put("nascimento", nascimento)
                                put("telefone", telefone)
                                put("email", email)
                                put("endereco", endereco)
                                put("examesEnviados", true)
                            }
                        )
                    }
                    goSave()
                }
            )
        }
    }
}

@Composable
fun DataFlowScaffold(
    title: String,
    step: Int,
    onBack: () -> Unit,
    nav: ReceiverNavActions? = null,
    selectedNav: String = "profile",
    goHome: () -> Unit = {},
    goChat: () -> Unit = {},
    goDonate: () -> Unit = {},
    goProfile: () -> Unit = {},
    content: @Composable ColumnScope.() -> Unit
) {
    Box(Modifier.fillMaxSize().background(Color(0xFFF8F3FF))) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                ) {
                    Image(
                        painterResource(R.drawable.login_bg),
                        null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(DarkPurple.copy(alpha = 0.58f))
                    )
                    Column(Modifier.fillMaxSize().padding(18.dp)) {
                        Text(title, color = White.copy(alpha = 0.82f), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(12.dp))
                        BackPillButton(onBack)
                        Spacer(Modifier.weight(1f))
                        Text(
                            when (step) {
                                0 -> "Olá, Marta Andrade."
                                1 -> "Confirme se seus dados estáo certos para continuarmos"
                                2 -> "Envie os seus exames aqui"
                                3 -> "Revise os seus exames enviados"
                                else -> "Triagem enviada com sucesso!"
                            },
                            color = White,
                            fontSize = 18.sp,
                            lineHeight = 22.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(Modifier.height(10.dp))
                        StepDots(step)
                    }
                }
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    content = content
                )
            }
        }
        if (nav != null) {
            ReceiverBottomMenu(selectedNav, nav, Modifier.align(Alignment.BottomCenter))
        } else {
            BottomMenu(
                selected = "profile",
                goHome = goHome,
                goChat = goChat,
                goDonate = goDonate,
                goProfile = goProfile,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

@Composable
fun StepDots(step: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        repeat(4) { index ->
            Box(
                Modifier
                    .width(if (index == step.coerceAtMost(3)) 42.dp else 8.dp)
                    .height(6.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (index <= step.coerceAtMost(3)) Lilac else White.copy(alpha = 0.56f))
            )
        }
    }
}

@Composable
fun ColumnScope.PersonalWelcomeStep(onNext: () -> Unit) {
    Text("Como é bom te ver novamente", color = PurpleDark, fontSize = 28.sp, lineHeight = 31.sp, fontWeight = FontWeight.ExtraBold)
    Card(
        colors = CardDefaults.cardColors(containerColor = Purple.copy(alpha = 0.88f)),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(18.dp)) {
            Text("Iremos realizar a coleta no dia 06/04, às 14h com muito carinho.", color = White, fontWeight = FontWeight.Bold, lineHeight = 20.sp)
            Spacer(Modifier.height(16.dp))
            Text("Seu leite salva vidas!", color = White, fontWeight = FontWeight.ExtraBold)
        }
    }
    Spacer(Modifier.height(80.dp))
    PrimaryButton("Concluir", Modifier.align(Alignment.CenterHorizontally).width(150.dp), onNext)
}

@Composable
fun ColumnScope.PersonalFormStep(
    nome: String,
    onNome: (String) -> Unit,
    cpf: String,
    onCpf: (String) -> Unit,
    nascimento: String,
    onNascimento: (String) -> Unit,
    telefone: String,
    onTelefone: (String) -> Unit,
    email: String,
    onEmail: (String) -> Unit,
    endereco: String,
    onEndereco: (String) -> Unit,
    onNext: () -> Unit
) {
    DataInput("Seu nome completo:", nome, onNome)
    DataInput("CPF:", cpf, onCpf)
    DataInput("Data de nascimento:", nascimento, onNascimento)
    DataInput("Telefone:", telefone, onTelefone)
    DataInput("E-mail:", email, onEmail)
    DataInput("Endereço:", endereco, onEndereco)
    PrimaryButton("Próximo", Modifier.align(Alignment.End).width(132.dp), onNext)
}

@Composable
fun DataInput(label: String, value: String, onChange: (String) -> Unit) {
    DataInput(label, value, "", onChange)
}

@Composable
fun DataInput(label: String, value: String, placeholder: String, onChange: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Text(label, color = PurpleDark, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
        OutlinedTextField(
            value = value,
            onValueChange = onChange,
            placeholder = {
                if (placeholder.isNotBlank()) {
                    Text(placeholder, color = PurpleDark.copy(alpha = 0.45f))
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(28.dp),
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

@Composable
fun ColumnScope.ExamUploadChoiceStep(onNext: () -> Unit) {
    PurpleNotice("Basta anexar foto ou PDF dos seus exames do pré-natal.")
    Text("Escolha a melhor forma de enviar seus arquivos:", color = PurpleDark, fontWeight = FontWeight.ExtraBold, lineHeight = 19.sp)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
        UploadChoice(Icons.Rounded.PictureAsPdf, "PDF")
        UploadChoice(Icons.Rounded.Image, "Galeria")
        UploadChoice(Icons.Rounded.PhotoCamera, "Câmera")
    }
    Spacer(Modifier.height(40.dp))
    PrimaryButton("Próximo", Modifier.align(Alignment.End).width(132.dp), onNext)
}

@Composable
fun PurpleNotice(text: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Lilac.copy(alpha = 0.45f))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text, color = PurpleDark, fontWeight = FontWeight.Bold, fontSize = 13.sp, lineHeight = 18.sp, modifier = Modifier.weight(1f))
        Icon(Icons.Rounded.Description, null, tint = Purple, modifier = Modifier.size(34.dp))
    }
}

@Composable
fun UploadChoice(icon: ImageVector, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .size(58.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Lilac.copy(alpha = 0.48f))
                .border(1.dp, Purple.copy(alpha = 0.25f), RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = Purple, modifier = Modifier.size(28.dp))
        }
        Text(label, color = PurpleDark, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 6.dp))
    }
}

@Composable
fun ColumnScope.ExamReviewStep(onNext: () -> Unit) {
    PurpleNotice("Basta anexar foto ou PDF dos seus exames do pré-natal.")
    Text("Seus exames:", color = PurpleDark, fontWeight = FontWeight.ExtraBold)
    Card(
        colors = CardDefaults.cardColors(containerColor = Lilac.copy(alpha = 0.28f)),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            repeat(2) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    repeat(3) { index ->
                        ExamThumb(index, Modifier.weight(1f))
                    }
                }
            }
        }
    }
    PrimaryButton("Próximo", Modifier.align(Alignment.End).width(132.dp), onNext)
}

@Composable
fun ExamThumb(index: Int, modifier: Modifier = Modifier) {
    Box(
        modifier
            .height(72.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(White)
            .border(2.dp, if (index == 0) Purple else Lilac, RoundedCornerShape(6.dp))
            .padding(6.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            repeat(5) {
                Box(Modifier.fillMaxWidth().height(5.dp).background(if (it == 0) Purple.copy(alpha = 0.38f) else Color(0xFFD9D9D9)))
            }
        }
    }
}

@Composable
fun ColumnScope.PersonalSuccessStep(onFinish: () -> Unit) {
    Text("Agradecemos por dedicar esse momento para cuidar de você também.", color = PurpleDark, fontSize = 19.sp, lineHeight = 24.sp, fontWeight = FontWeight.ExtraBold)
    Box(Modifier.fillMaxWidth().height(170.dp), contentAlignment = Alignment.Center) {
        Icon(Icons.Rounded.Favorite, null, tint = Lilac, modifier = Modifier.size(120.dp))
        Icon(Icons.Rounded.FavoriteBorder, null, tint = Purple, modifier = Modifier.size(86.dp))
    }
    Text(
        "Agora é só aguardar: nossa equipe irá validar suas informações e te avisamos assim que estiver tudo pronto para seguir com a doação.",
        color = PurpleDark,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Bold
    )
    PrimaryButton("Finalizar", Modifier.align(Alignment.CenterHorizontally).width(150.dp), onFinish)
}
