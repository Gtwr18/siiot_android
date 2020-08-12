package com.mondeique.siiot.Util

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.firebase.analytics.FirebaseAnalytics
import com.mondeique.siiot.Activities.SignInAndUp.LoginActivity
import com.mondeique.siiot.R
import com.mondeique.siiot.Util.CustomView.CustomBottomBtn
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
    fun <T> openActivityForResult(context : Activity, it: Class<T>, requestCode : Int,extras: Bundle.() -> Unit = {}){
        val intent = Intent(context, it)
        intent.putExtras(Bundle().apply(extras))
        context.startActivityForResult(intent, requestCode)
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
    fun hideKeyboard(view : View, context: Context){
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(view.windowToken, 0)
    }
    fun makeToast(context: Context, msg : String, duration : Int = Toast.LENGTH_LONG){
        Toast.makeText(context, msg, duration).show()
    }
    fun changePriceFormatOnFocusLos(priceEditText: EditText){
        priceEditText.setOnFocusChangeListener(object : View.OnFocusChangeListener{
            override fun onFocusChange(v: View?, hasFocus: Boolean) {
                if(!hasFocus){
                    if(priceEditText.text.toString() != ""){
                        if(priceEditText.text.toString().toInt() != 0){
                            priceEditText.setText(DecimalFormat("###,###").format(priceEditText.text.toString().toInt()).toString() + "원")
                        }else{
                            priceEditText.setText("")
                        }
                    }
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

    fun setResultTrue(context: Activity,extras: Bundle.() -> Unit = {}){
        val intent = Intent()
        intent.putExtra("isChanged", true)
        context.setResult(Activity.RESULT_OK, intent)
        context.finish()
    }

    fun showSorryBottomSheetDialog(context : Context){
        val dialog =  BottomSheetDialog(context, R.style.AppBottomSheetDialogTheme)
        val view = (context as Activity).layoutInflater.inflate(R.layout.layout_bottomsheet_cannot_pay, null)
        val sorryBtn = view.findViewById<CustomBottomBtn>(R.id.sorryBtn)
        sorryBtn.setOnClickListener {
            dialog.dismiss()
        }

        dialog.setContentView(view)
        dialog.show()
    }
    interface SelectBottomSheetDialogOnClickYes{
        fun onClickYes(dialog : BottomSheetDialog)
    }

    fun showSelectBottomSheetDialog(context : Context, titleText : String, contentText : String, noText : String, yesText : String, onClickYes : SelectBottomSheetDialogOnClickYes){
        val dialog =  BottomSheetDialog(context, R.style.AppBottomSheetDialogTheme)
        val view = (context as Activity).layoutInflater.inflate(R.layout.layout_bottomsheet_two_selection, null)
        val title = view.findViewById<TextView>(R.id.twoSelectionTitle)
        val content = view.findViewById<TextView>(R.id.twoSelectionContent)
        val noBtn = view.findViewById<TextView>(R.id.twoSelectionNo)
        val yesBtn = view.findViewById<TextView>(R.id.twoSelectionYes)

        title.text = titleText
        content.text = contentText
        noBtn.setOnClickListener {
            dialog.dismiss()
        }
        noBtn.text = noText
        yesBtn.setOnClickListener{
            onClickYes.onClickYes(dialog)
        }
        yesBtn.text = yesText

        dialog.setContentView(view)
        dialog.show()
    }

    fun showSorryBottomSheetDialog2(context : Context){
        val dialog =  BottomSheetDialog(context, R.style.AppBottomSheetDialogTheme)
        val view = (context as Activity).layoutInflater.inflate(R.layout.layout_bottomsheet_cannot_use, null)
        val sorryBtn = view.findViewById<CustomBottomBtn>(R.id.sorryBtn)
        sorryBtn.setOnClickListener {
            dialog.dismiss()
        }

        dialog.setContentView(view)
        dialog.show()
    }

    fun getHtmlData(bodyHtml : String) : String{
        val head = "<head><style>img{max-width:100%;width:auto; height:auto;}</style></head>"
        val newString = "<html>$head<body>$bodyHtml</body><//html>"

        return newString
    }

    fun setSiiotActionWithString(context: Context, action: String, bundle: Bundle? = null){
        FirebaseAnalytics.getInstance(context).logEvent(action, bundle)
    }
}