package com.mondeique.siiot.Activities.Mypage

import android.annotation.SuppressLint
import android.os.Bundle
import android.webkit.WebSettings
import androidx.appcompat.app.AppCompatActivity
import com.mondeique.siiot.R
import com.mondeique.siiot.Util.SiiotUtils
import com.mondeique.siiot.data.domain.NoticeDetailClass
import com.mondeique.siiot.data.network.HttpCore
import kotlinx.android.synthetic.main.activity_notice_detail.*
import retrofit2.Call
import retrofit2.Response

class NoticeDetailActivity : AppCompatActivity() {
    private val NO_CONTENT = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notice_detail)

        noticeDetailTop.tabBackBtn.setOnClickListener {
            SiiotUtils.onBackPressed(this)
        }

        val id = intent.getIntExtra("id", NO_CONTENT)
        if(id != NO_CONTENT){
            HttpCore.service.getNoticeDetail(id).enqueue(object : retrofit2.Callback<NoticeDetailClass>{
                override fun onFailure(call: Call<NoticeDetailClass>, t: Throwable) {
                    t.printStackTrace()
                }

                @SuppressLint("SetJavaScriptEnabled")
                override fun onResponse(
                    call: Call<NoticeDetailClass>,
                    response: Response<NoticeDetailClass>
                ) {
                    if(response.isSuccessful){
                        noticeDetailContent.settings.layoutAlgorithm = WebSettings.LayoutAlgorithm.SINGLE_COLUMN
                        noticeDetailContent.settings.javaScriptEnabled = true
                        noticeDetailContent.loadData(SiiotUtils.getHtmlData(response.body()!!.content), "text/html; charset=utf-8", "utf-8")
                    }
                }
            })
        }else{
            SiiotUtils.onBackPressed(this)
            SiiotUtils.makeToast(this, "공지사항이 삭제되었습니다.")
        }


    }
}
