package com.example.siiot_android.Activities.CommonPage

import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity
import com.example.siiot_android.R
import com.example.siiot_android.Util.SiiotUtils
import kotlinx.android.synthetic.main.activity_web_view.*
import java.net.URISyntaxException

class WebViewActivity : AppCompatActivity() {

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if(event?.action == KeyEvent.ACTION_DOWN){
            when(keyCode){
                KeyEvent.KEYCODE_BACK->{
                    if(webView.canGoBack()){
                        webView.goBack()
                    }else{
                        finish()
                    }
                    return true
                }
            }
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_web_view)

        webviewTopTab.apply {
            setNavigationIcon(R.drawable.ic_back)
            setNavigationOnClickListener {
                SiiotUtils.onBackPressed(this@WebViewActivity)
            }
        }
        webviewCloseBtn.setOnClickListener {
            finish()
        }

        val pageurl = intent.getStringExtra("pageurl").toString()
        webView.apply {
            settings.javaScriptEnabled = true
            webView.webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                    progressBar.progress = newProgress.toFloat()
                    if (newProgress > 75 && newProgress<90){
//                        loadingImg.animate()
//                            .alpha(0.0f)
//                            .setDuration(500)
                    }else if(newProgress == 100){
                        progressBar.visibility = View.GONE
                    }
                }
            }
            var firstUrl : String? = null//좋아요 visibility control
            webView.webViewClient = object : WebViewClient() {
                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                    progressBar.visibility = View.VISIBLE
                    progressBar.bringToFront()
                    progressBar.progressColor = Color.parseColor("#566573")
                    progressBar.progressBackgroundColor = Color.parseColor("#ffffff")
                }
                override fun onPageFinished(view: WebView?, url: String?) {
//                    if(firstUrl == null){
//                        firstUrl = url
//                    }
//                    if(url == firstUrl){
//                        //해당 페이지에서만 좋아요 버튼활성화!
//                        webviewHeart.visibility= View.VISIBLE
//                    }else{
//                        webviewHeart.visibility= View.GONE
//                    }
//                    webView.visibility = View.VISIBLE
//                    if(isFavorite){
//                        webviewHeart.setImageResource(R.drawable.ic_webview_heart_on)
//                    }
//                    findViewById<ImageView>(R.id.loadingImg).visibility = View.GONE
//                    findViewById<WebView>(R.id.webView).visibility = View.VISIBLE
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
        }


        webView.loadUrl(pageurl)
    }
}
