package com.example.siiot_android.data.network

import com.example.siiot_android.data.domain.ConfirmSMSClass
import com.example.siiot_android.data.domain.ShoppingMallItem
import com.example.siiot_android.data.domain.TempKeyClass
import com.example.siiot_android.data.domain.TokenClass
import com.google.gson.JsonObject
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.HTTP
import retrofit2.http.Header

interface SiiotService {
    @GET("accounts/v1/check_userinfo/")
    fun checkUserInfo(@Header("Authorization")token : String) : retrofit2.Call<Unit>

    @HTTP(method = "POST", path = "accounts/v1/login/", hasBody = true)
    fun login(@Body info : JsonObject) : retrofit2.Call<TokenClass>

    @HTTP(method = "POST", path = "accounts/v1/send_sms/signup/", hasBody = true)
    fun sendSMS(@Body phone : JsonObject) : retrofit2.Call<TempKeyClass>

    @HTTP(method = "POST", path = "accounts/v1/send_sms/reset_pw/", hasBody = true)
    fun resetPWsendSMS(@Body phone : JsonObject) : retrofit2.Call<TempKeyClass>

    @HTTP(method = "POST", path = "accounts/v1/send_sms/resend/", hasBody = true)
    fun resendSMS(@Body tempKey : JsonObject) : retrofit2.Call<Unit>

    @HTTP(method = "POST", path = "accounts/v1/send_sms/confirm/", hasBody = true)
    fun confirmSMS(@Body phoneKey : JsonObject) : retrofit2.Call<ConfirmSMSClass>

    @HTTP(method = "POST", path = "accounts/v1/signup/", hasBody = true)
    fun signUp(@Body data : JsonObject) : retrofit2.Call<TokenClass>

    @HTTP(method = "POST", path = "accounts/v1/reset_pw/", hasBody = true)
    fun resetPW(@Body data : JsonObject) : retrofit2.Call<TokenClass>

    @GET("api/v1/shopping_mall/")
    fun getShoppingMallList(@Header("Authorization") token: String) : retrofit2.Call<ArrayList<ShoppingMallItem>>

    @HTTP(method = "POST", path = "api/v1/shopping_mall/searching/", hasBody = true)
    fun searchShoppingMallList(@Header("Authorization")token: String, @Body data : JsonObject) : retrofit2.Call<ArrayList<ShoppingMallItem>>
}