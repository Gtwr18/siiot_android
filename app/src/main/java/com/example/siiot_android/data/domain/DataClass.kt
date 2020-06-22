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
