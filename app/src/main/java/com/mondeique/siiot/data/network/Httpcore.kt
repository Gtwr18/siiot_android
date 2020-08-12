package com.mondeique.siiot.data.network

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.create
import java.util.concurrent.TimeUnit

object HttpCore {
    //static final 이랑 동일."http://monde-dev.ap-northeast-2.elasticbeanstalk.com/"
//    private const val baseUrl = "http://15.164.101.147:8000/"
//    private const val baseUrl = "http://1567e764.ngrok.io/"
//    private const val baseUrl = "http://15.164.101.147:8000/"
//    private const val baseUrl = "http://15.165.214.127/"
//    private const val baseUrl = "http://sii-ot.com/"
    private const val baseUrl = "http://3.35.39.98:8000/"
//    private const val baseUrl = "http://54.180.89.57:8887/"
    lateinit var service : SiiotService

    init {
        val okHttpClient = OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BODY))
            .build()
        service = Retrofit.Builder()
            .client(okHttpClient)
            .baseUrl(baseUrl)
            .addConverterFactory(GsonConverterFactory.create())
            .build().create()
    }
}

object S3Core {
    //static final 이랑 동일."http://monde-dev.ap-northeast-2.elasticbeanstalk.com/"
//    private const val baseUrl = "http://15.164.101.147:8000/"
//    private const val baseUrl = "http://1567e764.ngrok.io/"
//    private const val baseUrl = "http://54.180.150.167/"
    private const val baseUrl = "https://siiot-media-storage.s3.amazonaws.com/"
    lateinit var service : S3Service

    init {
        service = Retrofit.Builder()
            .client(OkHttpClient.Builder().addInterceptor(HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BODY)).build())
            .baseUrl(baseUrl)
            .addConverterFactory(GsonConverterFactory.create())
            .build().create<S3Service>()
    }
}