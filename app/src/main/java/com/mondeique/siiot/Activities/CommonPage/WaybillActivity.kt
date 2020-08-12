package com.mondeique.siiot.Activities.CommonPage

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.view.View
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity
import com.mondeique.siiot.R
import kotlinx.android.synthetic.main.activity_waybill.*
import java.net.URISyntaxException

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

        findAddressWebView.settings.domStorageEnabled = true

        findAddressWebView.apply {
            settings.javaScriptEnabled=true
            settings.javaScriptCanOpenWindowsAutomatically = true
            settings.domStorageEnabled = true
            val javascriptInterface = AndroidBridge()

            addJavascriptInterface(javascriptInterface, "pepup")
            webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                    progressBar.progress = newProgress.toFloat()
                    if (newProgress > 75 && newProgress < 90) {
//                        loadingImg.animate()
//                            .alpha(0.0f)
//                            .setDuration(500)
                    } else if (newProgress == 100) {
                        progressBar.visibility = View.GONE
                    }
                }
            }
            webViewClient = object : WebViewClient(){
                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                    progressBar.visibility = View.VISIBLE
                    progressBar.bringToFront()
                    progressBar.progressColor = Color.parseColor("#566573")
                    progressBar.progressBackgroundColor = Color.parseColor("#ffffff")
                }

                override fun shouldOverrideUrlLoading(view: WebView, url: String): Boolean {
                    val intent = parse(url)
                    return if (isIntent(url)) {
                        if (isExistInfo(intent) or isExistPackage(intent))
                            start(intent)
                        else
                            gotoMarket(intent)
                    } else if (isMarket(url))
                        start(intent)
                    else
                        url.contains("https://bootpaymark")
                }
                private fun isIntent(url: String?) = url?.matches(Regex("^intent:?\\w*://\\S+$")) ?: false

                private fun isMarket(url: String?) = url?.matches(Regex("^market://\\S+$")) ?: false

                private fun isExistInfo(intent: Intent?): Boolean {
                    return try {
                        intent != null && context.packageManager.getPackageInfo(intent.`package`, PackageManager.GET_ACTIVITIES) != null
                    } catch (e: PackageManager.NameNotFoundException) {
                        false
                    }

                }

                private fun isExistPackage(intent: Intent?): Boolean {
                    return try {
                        if(intent?.`package` != null){
                            intent != null && context.packageManager.getLaunchIntentForPackage(intent.`package`!!) != null
                        }else{
                            false
                        }
                    }catch (e: PackageManager.NameNotFoundException){
                        false
                    }
                }


                private fun parse(url: String): Intent? {
                    return try {
                        Intent.parseUri(url, Intent.URI_INTENT_SCHEME)
                    } catch (e: URISyntaxException) {
                        null
                    }

                }

                private fun start(intent: Intent?): Boolean {
                    intent?.let { context.startActivity(it) }
                    return true
                }
                private fun gotoMarket(intent: Intent?): Boolean {
                    intent?.let { start(Intent(Intent.ACTION_VIEW).apply { data = Uri.parse("market://details?id=${it.`package`}") }) }
                    return true
                }
            }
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
