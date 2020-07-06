package com.example.siiot_android.data.ForEren

import com.google.gson.JsonObject
import retrofit2.http.Body
import retrofit2.http.HTTP
import retrofit2.http.Header

interface ChatService {
    @HTTP(method = "POST", path = "/chat/1/message/", hasBody = true)
    fun send(@Header("Authorization") token : String, @Body message: JsonObject) : retrofit2.Call<Unit>
}