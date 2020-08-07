package com.mondeique.siiot.Activities.CommonPage

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import androidx.appcompat.app.AppCompatActivity
import com.mondeique.siiot.R
import kotlinx.android.synthetic.main.activity_waybill.*

class WaybillActivity : AppCompatActivity() {
    override fun onBackPressed() {
        if(findAddressWebView.canGoBack()){
            findAddressWebView.goBack()
        }else{
            super.onBackPressed()
        }
    }
    var handler : Handler? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_waybill)

        init_webView()
    }

    @SuppressLint("SetJavaScriptEnabled")
    fun init_webView() {

        // JavaScript 허용

        findAddressWebView.apply {
            settings.javaScriptEnabled=true
            settings.javaScriptCanOpenWindowsAutomatically = true
            var javascriptInterface = AndroidBridge()
            addJavascriptInterface(javascriptInterface, "pepup")
            webChromeClient = WebChromeClient()
            loadUrl("http://54.180.89.57:8887/accounts/v1/search_address/")
//            loadUrl("http://192.168.35.163:8080/address")
        }
    }

    inner class AndroidBridge {
        @JavascriptInterface
        fun setAddress(arg1 : String, arg2 : String, arg3 : String){
            val intent = Intent()
            intent.putExtra("zipNo", arg1)
            intent.putExtra("address", "$arg2 $arg3")
            setResult(Activity.RESULT_OK, intent)
            finish()
        }
    }
}
