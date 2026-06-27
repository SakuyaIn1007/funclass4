package org.jxxy.debug.common.network

import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

//api请求
object ApiClient {
    const val BASE_HOST = "47.121.185.247"
    const val BASE_PORT = 8888
    const val SCHEME = "http"

    val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }
}