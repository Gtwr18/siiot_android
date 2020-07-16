package com.mondeique.siiot.Activities.Mypage

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.mondeique.siiot.R
import com.mondeique.siiot.Util.SiiotUtils
import com.mondeique.siiot.data.domain.NoticeListClass
import com.mondeique.siiot.data.network.HttpCore
import kotlinx.android.synthetic.main.activity_notice.*
import retrofit2.Call
import retrofit2.Response

class NoticeActivity : AppCompatActivity() {
    var itemList = arrayListOf<NoticeListClass>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notice)

        noticeTop.tabBackBtn.setOnClickListener {
            SiiotUtils.onBackPressed(this)
        }

        HttpCore.service.getNotice().enqueue(object : retrofit2.Callback<ArrayList<NoticeListClass>>{
            override fun onFailure(call: Call<ArrayList<NoticeListClass>>, t: Throwable) {
                t.printStackTrace()
            }

            override fun onResponse(
                call: Call<ArrayList<NoticeListClass>>,
                response: Response<ArrayList<NoticeListClass>>
            ) {
                if(response.isSuccessful){
                    itemList = response.body()!!
                    var mAdapter = NoticeRecyclerViewAdapter(itemList)
                    mAdapter.setOnNoticeItemClick(object : NoticeRecyclerViewAdapter.OnNoticeItemClick{
                        override fun onNoticeItemClick(position: Int) {
                            SiiotUtils.openActivity(this@NoticeActivity, NoticeDetailActivity::class.java){
                                putInt("id", itemList[position].id)
                            }
                        }
                    })

                    noticeRecyclerView.apply {
                        adapter = mAdapter
                        layoutManager = LinearLayoutManager(this@NoticeActivity, LinearLayoutManager.VERTICAL, false)
                    }
                }
            }
        })
    }
}
