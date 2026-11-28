package com.example.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit

class RemoteFetchException(
    val userMessageRu: String,
    val isOffline: Boolean,
    val httpCode: Int? = null,
    cause: Throwable? = null,
) : Exception(userMessageRu, cause)

class NetworkHttpClient(
    private val connectivityChecker: ConnectivityChecker,
    private val okHttpClient: OkHttpClient = defaultOkHttpClient(),
) {
    suspend fun getString(url: String): String = withContext(Dispatchers.IO) {
        if (!connectivityChecker.isNetworkAvailable()) {
            throw RemoteFetchException(
                userMessageRu = "Отсутствует подключение к интернету. Проверьте сеть или откройте ранее сохранённую в кэше главу.",
                isOffline = true,
            )
        }

        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "ObitelSanctuaryAndroid/1.0")
            .header("Accept", "application/json, text/plain;q=0.9, */*;q=0.8")
            .build()

        try {
            okHttpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val code = response.code
                    val msg = when (code) {
                        404 -> "Запрошенный раздел не найден на сервере (HTTP 404)."
                        in 500..599 -> "Внешний сервер текстов временно недоступен (HTTP $code). Повторите попытку позже."
                        else -> "Не удалось загрузить данные с сервера (HTTP $code)."
                    }
                    throw RemoteFetchException(
                        userMessageRu = msg,
                        isOffline = false,
                        httpCode = code,
                    )
                }
                response.body?.string()
                    ?: throw RemoteFetchException(
                        userMessageRu = "Сервер вернул пустой ответ.",
                        isOffline = false,
                        httpCode = response.code,
                    )
            }
        } catch (e: RemoteFetchException) {
            throw e
        } catch (e: UnknownHostException) {
            throw RemoteFetchException(
                userMessageRu = "Не удалось подключиться к серверу. Проверьте подключение к интернету.",
                isOffline = true,
                cause = e,
            )
        } catch (e: ConnectException) {
            throw RemoteFetchException(
                userMessageRu = "Соединение с внешним источником не установлено. Проверьте доступ к сети.",
                isOffline = true,
                cause = e,
            )
        } catch (e: SocketTimeoutException) {
            throw RemoteFetchException(
                userMessageRu = "Превышено время ожидания ответа от сервера текстов. Повторите попытку.",
                isOffline = false,
                cause = e,
            )
        } catch (e: IOException) {
            val offlineNow = !connectivityChecker.isNetworkAvailable()
            throw RemoteFetchException(
                userMessageRu = if (offlineNow) {
                    "Подключение к интернету прервано."
                } else {
                    "Ошибка сети при загрузке текста: ${e.localizedMessage ?: "неизвестный сбой"}."
                },
                isOffline = offlineNow,
                cause = e,
            )
        }
    }

    companion object {
        fun defaultOkHttpClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()
    }
}
