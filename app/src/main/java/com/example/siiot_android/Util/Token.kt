package com.example.siiot_android.Util

import android.content.Context
import android.content.SharedPreferences

object Token {
    var token : String? = null
    var LoggedIn : Boolean = false
    var sellerRegistered : Boolean = false
    var hasLoggedIn : Boolean = false
    fun retrieveInfo(context: Context){
        val prefs : SharedPreferences = context.getSharedPreferences("Pref", Context.MODE_PRIVATE)
        token = prefs.getString("siiotToken", null)
        sellerRegistered = prefs.getBoolean("sellerRegistered", false)
        hasLoggedIn = prefs.getBoolean("hasLoggedIn", false)
    }
    fun setSiiotToken(context: Context, token : String, sellerRegistered : Boolean){
        this.token = token
        LoggedIn = true
        val prefs : SharedPreferences = context.getSharedPreferences("Pref", Context.MODE_PRIVATE)
        prefs.edit().putString("siiotToken", "token $token").apply()
        prefs.edit().putBoolean("hasLoggedIn", true).apply()
        prefs.edit().putBoolean("sellerRegistered", sellerRegistered).apply()
    }
    fun getRidOfSiiotToken(context: Context, token : String, sellerRegistered : Boolean){
        val prefs : SharedPreferences = context.getSharedPreferences("Pref", Context.MODE_PRIVATE)
        prefs.edit().remove("siiotToken").apply()
        prefs.edit().remove("sellerRegistered").apply()
    }
}