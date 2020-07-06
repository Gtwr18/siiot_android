package com.example.siiot_android.data.ForEren

import com.example.siiot_android.data.network.S3Service
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.create

object Chatcore {
        //static final 이랑 동일."http://monde-dev.ap-northeast-2.elasticbeanstalk.com/"
//    private const val baseUrl = "http://15.164.101.147:8000/"
//    private const val baseUrl = "http://1567e764.ngrok.io/"
//    private const val baseUrl = "http://54.180.150.167/"
        private const val baseUrl = "http://3.34.169.192:8000/"
        lateinit var service : ChatService

        init {
            service = Retrofit.Builder()
                .client(
                    OkHttpClient.Builder().addInterceptor(
                        HttpLoggingInterceptor().setLevel(
                            HttpLoggingInterceptor.Level.BODY)).build())
                .baseUrl(baseUrl)
                .addConverterFactory(GsonConverterFactory.create())
                .build().create<ChatService>()
        }
}