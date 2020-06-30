package com.example.siiot_android.data.domain

import com.google.gson.annotations.SerializedName

data class TokenClass(
    @SerializedName("token") val token : String,
    @SerializedName("seller_registered") val sellerRegistered : Boolean = false
)
data class CheckInfoClass(
    @SerializedName("seller_registered") val sellerRegistered: Boolean = false
)

data class TempKeyClass(
    @SerializedName("temp_key") var tempKey: String
)

data class ConfirmSMSClass(
    @SerializedName("phone") val phone : String,
    @SerializedName("temp_key") val tempKey : String
)

data class ShoppingMallItem(
    @SerializedName("id") val id : Int,
    @SerializedName("shoppingmall_img") val mallImg : String = "https://lh3.googleusercontent.com/proxy/A3lPsBgPUnoSLTiEmHyU2dzUCsx0E0TzWSvougRM9OC1NP8AeyOrPGxJcBaKwPj-sfd9mVK4jyIUaV2dlqyUcRl1_vomEOSLo42xQeC3weTSMhB8TlYOrzyRYG0osCfNrrzCj1MV2pcxRGlGVvvgXH0UGhBksqJurfpkWLo7dXy2Ctu44cmVuh7IKAlxxASIPUgFm3Wzmv4_uliOEk87iOfqq88udFQiu3soLarWC9OfXIQa67Wl8HI2tXBokXoMNGZa4IJdPEbaC1pRACZ368NTGlLzjEJIsTD_QbOisiI0XoBfb0Lsbm1GOIgRJWzKld_b8qcgVuvhb853myXmQ2pWi3cUqQUbMg",
    @SerializedName("name") val name : String,
    @SerializedName("domain") val domain : String? = null,
    @SerializedName("order") var order : Int,
    @SerializedName("is_active") var isActive : Boolean,
    var isSelected : Boolean = false
)

data class tempUploadCompleted(
    @SerializedName("id") val id : Int,
    @SerializedName("receipt_image_url") val receiptImgUrl : String? = null,
    @SerializedName("crawl_data") val crawlData : CrawlData
)

data class CrawlData(
    @SerializedName("thumbnail_image_url") val imageUrl : String?,
    @SerializedName("product_name") val name : String?,
    @SerializedName("int_price") val price : Int?
)

data class BankClass(
    @SerializedName("id") val id : Int,
    @SerializedName("bank") val bankName : String
)

data class CategoryClass(
    @SerializedName("id") val id : Int,
    @SerializedName("name") val name : String,
    @SerializedName("child") var child : Boolean = false
)

data class ColorClass(
    @SerializedName("id") val id : Int,
    @SerializedName("color") var color : String,
    @SerializedName("color_code") var colorCode : String
)

data class SizeClass(
    @SerializedName("id") var id : Int,
    @SerializedName("name") var name : String
)