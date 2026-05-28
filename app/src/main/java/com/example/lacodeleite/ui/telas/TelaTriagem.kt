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
import org.json.JSONArray
import org.json.JSONObject

// Perguntas de triagem antes de selecionar o banco de leite.
// Triagem rapida antes da doacao.
@Composable
fun TriageScreen(
    goBack: () -> Unit,
    goFinish: () -> Unit,
    goHome: () -> Unit,
    goChat: () -> Unit,
    goDonate: () -> Unit,
    goProfile: () -> Unit
) {
    val perguntas = listOf(
        "Você está se sentindo bem de saúde hoje?",
        "Teve febre ou infecção nos últimos dias?",
        "Está usando algum medicamento atualmente?",
        "Você amamenta normalmente? E ainda sobra leite?",
        "Você consegue armazenar o leite em frasco limpo e esterilizado?"
    )

    var etapa by remember { mutableStateOf(0) }
    var respostas by remember { mutableStateOf(List(perguntas.size) { "" }) }

        val scope = rememberCoroutineScope()

    fun finalizarTriagem(respostasFinais: List<String>) {
        scope.launch {
            val respostasJson = JSONArray()
            perguntas.forEachIndexed { index, pergunta ->
                respostasJson.put(JSONObject().apply {
                    put("pergunta", pergunta)
                    put("resposta", respostasFinais.getOrElse(index) { "" })
                })
            }
            ApiClient.enviarColeta(
                tipo = "triagem_doacao",
                dados = JSONObject().apply {
                    put("respostas", respostasJson)
                }
            )
        }
        goFinish()
    }
AppBackground {
        Column(Modifier.weight(1f).padding(horizontal = 20.dp, vertical = 22.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = goBack) { Icon(Icons.Rounded.ArrowBack, null, tint = PurpleDark) }
                Text("Triagem rápida", color = PurpleDark, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
            }

            Spacer(Modifier.height(18.dp))

            LinearProgressIndicator(
                progress = { (etapa + 1).toFloat() / perguntas.size.toFloat() },
                modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(20.dp)),
                color = PurpleMid,
                trackColor = PurpleSoft
            )

            Spacer(Modifier.height(24.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = White.copy(alpha = 0.90f)),
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Rounded.HealthAndSafety, null, tint = PurpleMid, modifier = Modifier.size(58.dp))
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "Pergunta ${etapa + 1} de ${perguntas.size}",
                        color = PurpleMid,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        perguntas[etapa],
                        color = PurpleDark,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center,
                        lineHeight = 28.sp
                    )
                    Spacer(Modifier.height(22.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        DecisionButton(
                            text = "Sim",
                            color = Purple,
                            modifier = Modifier.weight(1f)
                        ) {
                            val novasRespostas = respostas.toMutableList().also { it[etapa] = "Sim" }
                            respostas = novasRespostas
                            if (etapa < perguntas.lastIndex) etapa++ else finalizarTriagem(novasRespostas)
                        }

                        DecisionButton(
                            text = "Não",
                            color = Color(0xFFE3D2FF),
                            textColor = DarkPurple,
                            modifier = Modifier.weight(1f)
                        ) {
                            val novasRespostas = respostas.toMutableList().also { it[etapa] = "Não" }
                            respostas = novasRespostas
                            if (etapa < perguntas.lastIndex) etapa++ else finalizarTriagem(novasRespostas)
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    if (etapa > 0) {
                        TextButton(onClick = { etapa-- }) {
                            Text("Voltar pergunta", color = PurpleDark, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = White),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "Essa triagem é apenas demonstrativa. A liberação real precisa ser feita por um banco de leite ou profissional de saúde.",
                    color = PurpleDark,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }

        BottomMenu("donate", goHome, goChat, goDonate, goProfile)
    }
}
