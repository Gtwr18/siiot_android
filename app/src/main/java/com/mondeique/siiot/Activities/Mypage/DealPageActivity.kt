package com.mondeique.siiot.Activities.Mypage

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.mondeique.siiot.Activities.SplashActivity
import com.mondeique.siiot.R
import com.mondeique.siiot.Util.SiiotUtils
import com.mondeique.siiot.Util.Token
import kotlinx.android.synthetic.main.activity_deal_page.*

class DealPageActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_deal_page)

        dealTop.tabBackBtn.setOnClickListener {
            SiiotUtils.onBackPressed(this)
        }

        val purchaseOrSold = intent.getBooleanExtra("isPurchasing", true)

        if(Token.id != -1){
            val pageAdapter = DealPageAdapter(supportFragmentManager, Token.id)
            dealViewpgaer.adapter = pageAdapter
            dealTabLayout.setupWithViewPager(dealViewpgaer)
        }else{
            SiiotUtils.backToActivity(this, SplashActivity::class.java)
        }

        if(purchaseOrSold){
            dealViewpgaer.currentItem = 0
        }else{
            dealViewpgaer.currentItem = 1
        }
    }
}
