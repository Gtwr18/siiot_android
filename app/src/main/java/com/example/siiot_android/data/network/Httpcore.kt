package com.example.siiot_android.data.network

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.create

object HttpCore {
    //static final 이랑 동일."http://monde-dev.ap-northeast-2.elasticbeanstalk.com/"
//    private const val baseUrl = "http://15.164.101.147:8000/"
//    private const val baseUrl = "http://1567e764.ngrok.io/"
    private const val baseUrl = "http://54.180.89.57:8000/"
//    private const val baseUrl = "http://13.125.84.188:8000/"
//    private const val baseUrl = "http://pepup.world/"
    lateinit var service : SiiotService

    init {
        service = Retrofit.Builder()
            .client(OkHttpClient.Builder().addInterceptor(HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BODY)).build())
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
    private const val baseUrl = "https://pepup-storage.s3.amazonaws.com/"
    lateinit var service : S3Service

    init {
        service = Retrofit.Builder()
            .client(OkHttpClient.Builder().addInterceptor(HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BODY)).build())
            .baseUrl(baseUrl)
            .addConverterFactory(GsonConverterFactory.create())
            .build().create<S3Service>()
    }
}