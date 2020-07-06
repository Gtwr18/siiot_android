package com.example.siiot_android.Util

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.Toast
import com.example.siiot_android.Activities.SignInAndUp.LoginActivity
import com.example.siiot_android.R
import com.google.android.material.bottomsheet.BottomSheetDialog
import kotlinx.android.synthetic.main.layout_bottomsheet_needlogin.view.*
import java.text.DecimalFormat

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
    fun changePriceFormatOnFocusLos(priceEditText: EditText){
        priceEditText.setOnFocusChangeListener(object : View.OnFocusChangeListener{
            override fun onFocusChange(v: View?, hasFocus: Boolean) {
                if(!hasFocus){
                    priceEditText.setText(DecimalFormat("###,###").format(priceEditText.text.toString().toInt()).toString() + "원")
                }else{
                    priceEditText.setText("")
                }
            }
        })
    }

    fun youNeedToSign(context: Activity){
        val dialog = BottomSheetDialog(context)
        val view = (context as Activity).layoutInflater.inflate(R.layout.layout_bottomsheet_needlogin, null)

        view.loginBottomsheetAgree.setOnClickListener {
            this.openActivity(context, LoginActivity::class.java)
        }
        view.loginBottomsheetDisagree.setOnClickListener {
            dialog.dismiss()
        }

        dialog.setContentView(view)
        dialog.show()
    }

    fun changePriceFormat(price: Int) : String{
        return DecimalFormat("###,###").format(price).toString() + "원"
    }

    fun bottomSheetDialog(context : Context, bottomSheetViewId : Int, title : String){
        val dialog =  BottomSheetDialog(context, R.style.AppBottomSheetDialogTheme)
        val view = (context as Activity).layoutInflater.inflate(bottomSheetViewId, null)


        dialog.setContentView(view)
        dialog.show()


    }
}