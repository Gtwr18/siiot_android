package com.example.siiot_android.Util

import android.content.Context
import android.content.SharedPreferences

object Token {
    var token : String? = null
    var LoggedIn : Boolean = false
    var sellerRegistered : Boolean = false
    var hasLoggedIn : Boolean = false
    var id : Int = -1
    fun retrieveInfo(context: Context){
        val prefs : SharedPreferences = context.getSharedPreferences("Pref", Context.MODE_PRIVATE)
        token = prefs.getString("siiotToken", null)
        sellerRegistered = prefs.getBoolean("sellerRegistered", false)
        hasLoggedIn = prefs.getBoolean("hasLoggedIn", false)
    }
    fun setSiiotToken(context: Context, token : String, sellerRegistered : Boolean, idid : Int){
        this.token = "token $token"
        LoggedIn = true
        id = idid
        val prefs : SharedPreferences = context.getSharedPreferences("Pref", Context.MODE_PRIVATE)
        prefs.edit().putString("siiotToken", "token $token").apply()
        prefs.edit().putBoolean("hasLoggedIn", true).apply()
        prefs.edit().putBoolean("sellerRegistered", sellerRegistered).apply()
    }
    fun getRidOfSiiotToken(context: Context){
        val prefs : SharedPreferences = context.getSharedPreferences("Pref", Context.MODE_PRIVATE)
        prefs.edit().remove("sellerRegistered").apply()
        prefs.edit().remove("siiotToken").apply()
    }
}