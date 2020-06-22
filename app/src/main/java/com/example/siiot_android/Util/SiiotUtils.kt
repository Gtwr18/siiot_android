package com.example.siiot_android.Util

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import com.example.siiot_android.R

object SiiotUtils{
    fun goNextWithAnim(context: Activity){
        context.overridePendingTransition(R.anim.rightin_activity, R.anim.leftout_activity)
    }
    fun goBackWithAnim(context: Activity){
        context.overridePendingTransition(R.anim.leftin_activity, R.anim.rightout_activity)
    }
    fun <T> openActivity(context : Activity, it: Class<T>, extras: Bundle.() -> Unit = {}) {
        val intent = Intent(context, it)
        intent.putExtras(Bundle().apply(extras))
        context.startActivity(intent)
        goNextWithAnim(context)
    }
    fun <T> backToActivity(context: Activity, it : Class<T>){
        val intent = Intent(context, it)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        context.startActivity(intent)
        goBackWithAnim(context)
    }
    fun onBackPressed(context: Activity){
        context.onBackPressed()
        goBackWithAnim(context)
    }
    //hide keyboard on touch outside
    fun hideKeyboardOnClickOutside(view: View, context:Context){
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        view.setOnTouchListener { _, _ ->
            imm.hideSoftInputFromWindow(view.windowToken, 0)
        }
    }
    fun makeToast(context: Context, msg : String, duration : Int = Toast.LENGTH_LONG){
        Toast.makeText(context, msg, duration).show()
    }
}