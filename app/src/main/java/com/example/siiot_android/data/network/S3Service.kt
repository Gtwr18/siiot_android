package com.example.siiot_android.data.network

import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.HTTP

interface S3Service {

    @HTTP(method = "POST", path = "/", hasBody = true)
    fun uploadImgToS3(@Body requestBody: RequestBody) : retrofit2.Call<Unit>

}