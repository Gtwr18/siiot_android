package com.mondeique.siiot.Activities.Mypage

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.mondeique.siiot.Activities.CommonPage.WebViewActivity
import com.mondeique.siiot.Activities.SignInAndUp.LoginActivity
import com.mondeique.siiot.R
import com.mondeique.siiot.Util.SiiotUtils
import com.mondeique.siiot.Util.Token
import com.mondeique.siiot.data.network.HttpCore
import kotlinx.android.synthetic.main.activity_setting.*
import retrofit2.Call
import retrofit2.Response

class SettingActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_setting)

        settingTop.tabBackBtn.setOnClickListener {
            SiiotUtils.onBackPressed(this)
        }

        logout.setOnClickListener {
            HttpCore.service.logout(Token.token).enqueue(object : retrofit2.Callback<Unit>{
                override fun onFailure(call: Call<Unit>, t: Throwable) {
                    t.printStackTrace()
                }

                override fun onResponse(call: Call<Unit>, response: Response<Unit>) {
                    if(response.isSuccessful){
                        Token.getRidOfSiiotToken(this@SettingActivity)
                        SiiotUtils.backToActivity(this@SettingActivity, LoginActivity::class.java)
                    }else{
                        SiiotUtils.makeToast(this@SettingActivity, "로그아웃 실패!")
                    }
                }
            })
        }

        termsOfUse.setOnClickListener {
            SiiotUtils.openActivity(this, WebViewActivity::class.java){
                putString("pageurl", "http://pepup.world/terms-of-use/")
            }
        }

        privatePolicy.setOnClickListener {
            SiiotUtils.openActivity(this, WebViewActivity::class.java){
                putString("pageurl", "http://pepup.world/private-policy/")
            }
        }
    }
}
