package com.mondeique.siiot.data.network

import com.google.gson.JsonObject
import com.mondeique.siiot.data.domain.*
import okhttp3.RequestBody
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

    @GET("api/v1/shopping_mall/searching/")
    fun searchShoppingMallList(@Header("Authorization")token: String, @Query("search_query") keyword : String) : retrofit2.Call<ArrayList<ShoppingMallItem>>

    @HTTP(method = "POST", path = "api/v1/product/check_url/", hasBody = true)
    fun checkUrlValid(@Body data : JsonObject) : retrofit2.Call<Unit>

    @HTTP(method = "POST", path = "api/v1/product/", hasBody = true)
    fun presignProduct(@Header("Authorization")token: String, @Body data : JsonObject) : retrofit2.Call<tempUploadCompleted>

    @GET("api/v1/accounts/bank_list/")
    fun getBankList(@Header("Authorization") token : String) : retrofit2.Call<ArrayList<BankClass>>

    @HTTP(method = "POST", path = "api/v1/accounts/", hasBody = true)
    fun registerSeller(@Header("Authorization")token: String, @Body data : JsonObject) : retrofit2.Call<Unit>

    @GET("api/v1/category/first_category/")
    fun getFirstCategory(@Header("Authorization") token : String?) : retrofit2.Call<ArrayList<CategoryClass>>

    @GET("api/v1/category/{id}/second_category/")
    fun getSecondCategory(@Header("Authorization") token : String, @Path("id") id : Int) : retrofit2.Call<ArrayList<CategoryClass>>

    @GET("api/v1/category/color/")
    fun getColorList(@Header("Authorization") token : String?) : retrofit2.Call<ArrayList<ColorClass>>

    @GET("api/v1/category/{id}/size/")
    fun getSizeList(@Header("Authorization") token : String, @Path("id") categoryId : Int) : retrofit2.Call<ArrayList<SizeClass>>

    @HTTP(method = "POST", path = "api/v1/s3/image_key_list/", hasBody = true)
    fun getPresignedUrlList(@Header("Authorization")token: String, @Body data : JsonObject) : retrofit2.Call<ArrayList<S3PresignedUrl>>

    @HTTP(method = "PUT", path = "api/v1/product/{id}/", hasBody = true)
    fun uploadData(@Header("Authorization") token : String, @Body data : JsonObject) : retrofit2.Call<Unit>

    @HTTP(method = "PUT", path = "api/v1/product/{id}/complete/", hasBody = true)
    fun uploadDataComplete(@Header("Authorization") token : String, @Path("id") id : Int, @Body data : JsonObject) : retrofit2.Call<Unit>

    @HTTP(method = "PUT", path = "api/v1/product/{id}/edit/", hasBody = true)
    fun uploadDataEdit(@Header("Authorization") token : String, @Path("id") id : Int, @Body data : JsonObject) : retrofit2.Call<Unit>

    @GET("api/v1/product/{id}/")
    fun getProductDetail(@Header("Authorization") token : String?, @Path("id") id : Int) : retrofit2.Call<ProductClass>

    @HTTP(method = "PUT", path = "api/v1/product/{id}/like/", hasBody = true)
    fun like(@Header("Authorization") token : String, @Path("id") id : Int) : retrofit2.Call<Unit>

    @GET("api/v1/main/")
    fun getMainList(@Header("Authorization") token : String? = null,@Query("page") page : Int = 1) : retrofit2.Call<MainRootObject>

    @GET("api/v1/main/banner/")
    fun getBanner(@Header("Authorization") token : String? = null) : retrofit2.Call<ArrayList<BannerClass>>

    @GET("api/v1/product/likes/")
    fun likesRetrieve(@Header("Authorization")token: String) : retrofit2.Call<ArrayList<MainProductClass>>

    @HTTP(method = "POST", path = "api/v1/product/delete_like/", hasBody = true)
    fun deleteLikes(@Header("Authorization")token: String, @Body data : JsonObject) : retrofit2.Call<Unit>

    @GET("accounts/v1/logout/")
    fun logout(@Header("Authorization")token: String?) : retrofit2.Call<Unit>

    @GET("api/v1/main/filter/")
    fun getMainFilteredItem(@Header("Authorization") token : String? = null,@Query("search_category") categoryId: Int?, @Query("search_color") colorId: Int?) : retrofit2.Call<MainRootObject>

    @GET("api/v1/search/")
    fun searchKeyword(@Query("search_query") keyword : String) : retrofit2.Call<SearchRootObject>

    @GET("api/v1/search/product/")
    fun searchProduct(@Header("Authorization") token : String? = null, @Query("search_query")keyword : String,@Query("page")page: Int = 1) : retrofit2.Call<MainRootObject>

    @GET("api/v1/search/{id}/shopping_mall/")
    fun searchMall(@Header("Authorization") token : String? = null, @Path("id") id : Int,@Query("page")page: Int = 1) : retrofit2.Call<MainRootObject>

    @GET("api/v1/search/{id}/category/")
    fun searchCategory(@Header("Authorization") token : String? = null, @Path("id") id : Int,@Query("page")page: Int = 1) : retrofit2.Call<MainRootObject>

    @GET("api/v1/store/{id}/profile/")
    fun getProfile(@Path("id") id : Int) : retrofit2.Call<SellerClass>

    @GET("api/v1/store/{id}/sales/")
    fun getStoreItems(@Header("Authorization") token : String? = null, @Path("id") id : Int) : retrofit2.Call<ArrayList<StoreItemClass>>

    @HTTP(method = "PUT", path = "api/v1/product/{id}/sold/", hasBody = true)
    fun changeStateToSold(@Header("Authorization") token : String, @Path("id") id : Int, @Body fakeBody : JsonObject) : retrofit2.Call<Unit>

    @HTTP(method = "DELETE", path = "api/v1/product/{id}/")
    fun deleteProduct(@Header("Authorization") token : String, @Path("id") id : Int) : retrofit2.Call<Unit>

    @HTTP(method = "POST", path = "accounts/v1/profile/", hasBody = true)
    fun setProfileImage(@Header("Authorization") token:String ,@Body requestBody: RequestBody) : retrofit2.Call<Unit>

    @GET("api/v1/notice/")
    fun getNotice() : retrofit2.Call<ArrayList<NoticeListClass>>

    @GET("api/v1/notice/{id}/")
    fun getNoticeDetail(@Path("id") id : Int) : retrofit2.Call<NoticeDetailClass>

    @HTTP(method = "POST", path = "accounts/v1/nickname/register/", hasBody = true)
    fun setNickName(@Header("Authorization") token:String ,@Body nickname: JsonObject) : retrofit2.Call<Unit>

    @GET("accounts/v1/nickname/random/")
    fun randomNickName(@Header("Authorization") token:String) : retrofit2.Call<NicknameClass>

    @GET("api/v1/transaction-history/purchased/")
    fun getPurchasedOnProcessItem(@Header("Authorization") token: String) : retrofit2.Call<ArrayList<DealItemClass>>

    @GET("api/v1/transaction-history/sales/")
    fun getSaledOnProcessItem(@Header("Authorization") token: String) : retrofit2.Call<ArrayList<DealItemClass>>

    @GET("api/v1/transaction-history/purchase_confirmed/")
    fun getPurchasedCompletedItem(@Header("Authorization") token: String) : retrofit2.Call<ArrayList<DealItemClass>>

    @GET("api/v1/transaction-history/sold/")
    fun getSaledCompletedItem(@Header("Authorization") token: String) : retrofit2.Call<ArrayList<DealItemClass>>

    @GET("api/v1/transaction-history/{id}/buyer_detail/")
    fun getBuyerDetail(@Header("Authorization") token : String, @Path("id") tradeId: Int) : retrofit2.Call<DealItemDetailClass>

    @GET("api/v1/transaction-history/{id}/seller_detail/")
    fun getSellerDetail(@Header("Authorization") token : String, @Path("id") tradeId: Int) : retrofit2.Call<DealItemDetailClass>

    @HTTP(method = "PUT", path = "api/v1/transaction/{id}/confirm/", hasBody = true)
    fun confirmDeal(@Header("Authorization") token: String, @Path("id") tradeId : Int, @Body any : Boolean) : retrofit2.Call<Unit>

    @HTTP(method = "PUT", path = "api/v1/transaction/{id}/cancel/", hasBody = true)
    fun cancelDeal(@Header("Authorization") token: String, @Path("id") tradeId : Int, @Body reason : JsonObject) : retrofit2.Call<CancelMsgClass>

    @HTTP(method = "PUT", path = "api/v1/transaction/{id}/reject/", hasBody = true)
    fun rejectDeal(@Header("Authorization") token: String, @Path("id") tradeId : Int, @Body reason : JsonObject) : retrofit2.Call<Unit>

    @HTTP(method = "PUT", path = "api/v1/transaction/{id}/approval/", hasBody = true)
    fun approveDeal(@Header("Authorization") token: String, @Path("id") tradeId : Int, @Body any : Boolean) : retrofit2.Call<Unit>

    @HTTP(method = "POST", path = "api/v1/trade/get_payform/", hasBody = true)
    fun getPayForm(@Header("Authorization") token : String, @Body id : JsonObject) : retrofit2.Call<PayFormRootObject>

    @HTTP(method = "POST", path = "api/v1/payment/", hasBody = true)
    fun startPayment(@Header("Authorization") token : String, @Body id : JsonObject) : retrofit2.Call<BootPayFormRootObject>

    @HTTP(method = "POST", path = "api/v1/payment/confirm/", hasBody = true)
    fun confirmPayment(@Header("Authorization") token:String, @Body body : JsonObject) : retrofit2.Call<Unit>

    @HTTP(method = "POST", path = "api/v1/payment/done/", hasBody = true)
    fun donePayment(@Header("Authorization") token:String, @Body body : JsonObject) : retrofit2.Call<Unit>

    @GET("api/v1/wallet/")
    fun getWalletItems(@Header("Authorization") token : String) : retrofit2.Call<ArrayList<WalletItemClass>>

    @GET("api/v1/accounts/simple_accounts/")
    fun getWalletSimpleAccount(@Header("Authorization") token : String) : retrofit2.Call<WalletSimpleAccount>


}