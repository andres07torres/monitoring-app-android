package com.example.inframonitor.utils

import retrofit2.HttpException
import retrofit2.Response as RetrofitResponse
import okhttp3.Response as OkHttpResponse
import java.io.InterruptedIOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLException

object NetworkErrorMapper {

    fun parseCode(code: Int): String {
        return when (code) {
            530, 521, 522, 523 -> "El servidor se encuentra apagado o inalcanzable temporalmente (HTTP $code). Espera a que vuelva a estar en línea."
            502, 503 -> "El servidor se encuentra reiniciando o inalcanzable temporalmente (HTTP $code)."
            400 -> "No se pudo realizar la acción en el contenedor (HTTP 400 Bad Request)."
            524 -> "El servidor está tardando, la operación sigue en curso (Timeout 524)."
            in 520..527 -> "El servidor se encuentra inalcanzable temporalmente (Cloudflare $code)."
            504 -> "El servidor tardó demasiado en responder (Gateway Timeout 504)."
            in 500..503, in 505..511 -> "Error interno del servidor ($code). Intenta nuevamente en unos momentos."
            401, 403 -> "Error de autenticación. Verifica que la API Key sea correcta."
            404 -> "Recurso o servidor no encontrado (HTTP 404)."
            else -> "Error de conexión con el servidor (HTTP $code)"
        }
    }


    fun parseResponseError(response: RetrofitResponse<*>): String {
        try {
            val errorJson = response.errorBody()?.string()
            if (!errorJson.isNullOrBlank()) {
                if (errorJson.contains("\"detail\"")) {
                    val detail = errorJson.substringAfter("\"detail\":").substringBefore("}").trim(' ', '"', '\n', '\r')
                    if (detail.isNotBlank()) return detail
                }
                if (errorJson.contains("\"message\"")) {
                    val message = errorJson.substringAfter("\"message\":").substringBefore("}").trim(' ', '"', '\n', '\r')
                    if (message.isNotBlank()) return message
                }
            }
        } catch (e: Exception) {
            // Ignorar y usar parseCode
        }
        return parseCode(response.code())
    }

    fun parseResponseError(response: OkHttpResponse): String {
        return parseCode(response.code)
    }

    fun parseThrowable(throwable: Throwable): String {
        return when (throwable) {
            is HttpException -> {
                parseCode(throwable.code())
            }
            is SocketTimeoutException, is InterruptedIOException -> {
                "El servidor está tardando, la operación sigue en curso"
            }
            is UnknownHostException, is ConnectException -> {
                "Error de conexión. Verifica tu red o la dirección del servidor."
            }
            is SSLException -> {
                "Error de conexión segura SSL/TLS. Verifica la URL de tu servidor."
            }
            else -> {
                throwable.localizedMessage ?: "Error de conexión o red desconocido"
            }
        }
    }
}
