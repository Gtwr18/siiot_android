package com.example.siiot_android.data.domain

import com.google.gson.annotations.SerializedName

data class TokenClass(
    @SerializedName("token") val token : String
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