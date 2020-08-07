package com.mondeique.siiot.data.domain

import com.google.gson.annotations.SerializedName

data class BootPayFormRootObject(
//    @SerializedName("code") var code : Int = 1,
    @SerializedName("results") var result : DealClass
)

data class BootPayDealItemClass(
    @SerializedName("item_name") var itemName : String,
    @SerializedName("unique") var unique : String,
    @SerializedName("price") var price : Int,
    @SerializedName("qty") var qty : Int
)

data class DealClass(
    @SerializedName("price") var price : Int,
    @SerializedName("application_id") var applicationId : String,
    @SerializedName("name") var name : String,
    @SerializedName("pg") var pg : String,
    @SerializedName("items") var items : ArrayList<BootPayDealItemClass>,
    @SerializedName("user_info") var userInfo : DealUserInfoClass,
    @SerializedName("order_id") var orderId : Int
)

data class DealUserInfoClass(
    @SerializedName("username") var username : String,
    @SerializedName("addr") var addr : String,
    @SerializedName("email") var email : String,
    @SerializedName("phone") var phone : String
)