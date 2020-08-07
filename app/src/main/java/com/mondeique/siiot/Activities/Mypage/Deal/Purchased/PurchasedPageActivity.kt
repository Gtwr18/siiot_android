package com.mondeique.siiot.Activities.Mypage.Deal.Purchased

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.mondeique.siiot.Activities.Mypage.MypageActivity
import com.mondeique.siiot.Activities.SplashActivity
import com.mondeique.siiot.R
import com.mondeique.siiot.Util.SiiotUtils
import com.mondeique.siiot.Util.Token
import kotlinx.android.synthetic.main.activity_deal_page.*

class PurchasedPageActivity : AppCompatActivity() {
    override fun onBackPressed() {
        SiiotUtils.backToActivity(this, MypageActivity::class.java)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_deal_page)

        dealTop.tabBackBtn.setOnClickListener {
            SiiotUtils.onBackPressed(this)
        }

        if(Token.id != -1){
            val pageAdapter =
                PurchasedPageAdapter(
                    supportFragmentManager,
                    Token.id
                )
            dealViewpgaer.adapter = pageAdapter
            dealTabLayout.setupWithViewPager(dealViewpgaer)
        }else{
            SiiotUtils.backToActivity(this, SplashActivity::class.java)
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if(resultCode == Activity.RESULT_OK){
            val currentPage = dealViewpgaer.currentItem
            dealViewpgaer.apply {
                adapter!!.notifyDataSetChanged()
                currentItem = currentPage
            }
        }
    }
}
