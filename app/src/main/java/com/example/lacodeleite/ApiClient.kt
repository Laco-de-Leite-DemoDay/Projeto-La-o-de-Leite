package com.example.lacodeleite

import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

object ApiClient {
    /*
     * No emulador Android, 10.0.2.2 aponta para o localhost do computador.
     * Se testar em celular fisico, troque pelo IP do seu computador na rede:
     * exemplo: http://192.168.0.10:3001/api/coletas
     */
    private const val BASE_URL = "http://10.0.2.2:3001/api/coletas"

    suspend fun enviarColeta(
        tipo: String,
        dados: JSONObject,
        usuarioId: String? = null
    ): Boolean = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        try {
            val body = JSONObject().apply {
                put("origem", "android-laco-de-leite")
                put("usuarioId", usuarioId)
                put("tipo", tipo)
                put("dados", dados)
            }

            val connection = (URL(BASE_URL).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 10000
                readTimeout = 10000
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
            }

            OutputStreamWriter(connection.outputStream).use { writer ->
                writer.write(body.toString())
            }

            val statusCode = connection.responseCode
            connection.disconnect()
            statusCode in 200..299
        } catch (_: Exception) {
            false
        }
    }
}