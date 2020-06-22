package com.example.siiot_android.Util

import android.content.Context
import android.content.SharedPreferences

object Token {
    var token : String? = null
    var sellerRegistered : Boolean? = null
    fun retrieveInfo(context: Context){
        val prefs : SharedPreferences = context.getSharedPreferences("Pref", Context.MODE_PRIVATE)
        token = prefs.getString("siiotToken", null)
        sellerRegistered = prefs.getBoolean("sellerRegistered", false)
    }
    fun setSiiotToken(context: Context, token : String){
        this.token = token
        val prefs : SharedPreferences = context.getSharedPreferences("Pref", Context.MODE_PRIVATE)
        prefs.edit().putString("siiotToken", "token $token").apply()
    }
}