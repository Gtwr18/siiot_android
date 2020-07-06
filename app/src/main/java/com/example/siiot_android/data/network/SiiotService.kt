package com.example.siiot_android.data.network

import com.example.siiot_android.data.domain.*
import com.google.gson.JsonObject
import retrofit2.http.*

interface SiiotService {
    @GET("accounts/v1/check_userinfo/")
    fun checkUserInfo(@Header("Authorization")token : String) : retrofit2.Call<CheckInfoClass>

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

    @HTTP(method = "POST", path = "api/v1/product/check_url/", hasBody = true)
    fun checkUrlValid(@Body data : JsonObject) : retrofit2.Call<Unit>

    @HTTP(method = "POST", path = "api/v1/product/", hasBody = true)
    fun presignProduct(@Header("Authorization")token: String, @Body data : JsonObject) : retrofit2.Call<tempUploadCompleted>

    @GET("api/v1/accounts/bank_list/")
    fun getBankList(@Header("Authorization") token : String) : retrofit2.Call<ArrayList<BankClass>>

    @HTTP(method = "POST", path = "api/v1/accounts/", hasBody = true)
    fun registerSeller(@Header("Authorization")token: String, @Body data : JsonObject) : retrofit2.Call<Unit>

    @GET("api/v1/category/first_category/")
    fun getFirstCategory(@Header("Authorization") token : String) : retrofit2.Call<ArrayList<CategoryClass>>

    @GET("api/v1/category/{id}/second_category/")
    fun getSecondCategory(@Header("Authorization") token : String, @Path("id") id : Int) : retrofit2.Call<ArrayList<CategoryClass>>

    @GET("api/v1/category/color/")
    fun getColorList(@Header("Authorization") token : String) : retrofit2.Call<ArrayList<ColorClass>>

    @GET("api/v1/category/{id}/size/")
    fun getSizeList(@Header("Authorization") token : String, @Path("id") categoryId : Int) : retrofit2.Call<ArrayList<SizeClass>>

    @HTTP(method = "POST", path = "api/v1/s3/image_key_list/", hasBody = true)
    fun getPresignedUrlList(@Header("Authorization")token: String, @Body data : JsonObject) : retrofit2.Call<ArrayList<S3PresignedUrl>>

    @HTTP(method = "PUT", path = "api/v1/product/{id}/", hasBody = true)
    fun uploadData(@Header("Authorization") token : String, @Body data : JsonObject) : retrofit2.Call<Unit>

    @HTTP(method = "PUT", path = "api/v1/product/{id}/complete/", hasBody = true)
    fun uploadDataComplete(@Header("Authorization") token : String, @Path("id") id : Int, @Body data : JsonObject) : retrofit2.Call<Unit>

    @GET("api/v1/product/{id}/")
    fun getProductDetail(@Path("id") id : Int) : retrofit2.Call<ProductClass>

    @HTTP(method = "PUT", path = "api/v1/product/{id}/like/", hasBody = true)
    fun like(@Header("Authorization") token : String, @Path("id") id : Int) : retrofit2.Call<Unit>

    @GET("api/v1/main/list/")
    fun getMainList(@Header("Authorization") token : String? = null) : retrofit2.Call<MainRootObject>
}