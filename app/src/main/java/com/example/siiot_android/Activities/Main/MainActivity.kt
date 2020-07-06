package com.example.siiot_android.Activities.Main

import android.os.Bundle
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.NestedScrollView
import androidx.recyclerview.widget.GridLayoutManager
import com.example.siiot_android.Activities.Chat.ChatRoomActivity
import com.example.siiot_android.Activities.CommonPage.DetailActivity
import com.example.siiot_android.R
import com.example.siiot_android.Util.BottomNavigationViewExHelper
import com.example.siiot_android.Util.SiiotUtils
import com.example.siiot_android.Util.Token
import com.example.siiot_android.data.domain.MainProductClass
import com.example.siiot_android.data.domain.MainRootObject
import com.example.siiot_android.data.network.HttpCore
import kotlinx.android.synthetic.main.activity_main.*
import kotlinx.android.synthetic.main.bottom_navigation_view.*
import retrofit2.Call
import retrofit2.Response

class MainActivity : AppCompatActivity() {
    var itemList = arrayListOf<MainProductClass>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val bottomNavigationViewExHelper = BottomNavigationViewExHelper()
        bottomNavigationViewExHelper.setUpBottomNavigationViewEx(bottomNavigationView)
        bottomNavigationViewExHelper.enableNavigation(this,bottomNavigationView)
        val menuItem = bottomNavigationView.menu.getItem(0)
        menuItem.setChecked(true)

        mainSearch.setOnClickListener {
            SiiotUtils.openActivity(this, ChatRoomActivity::class.java)
        }

        HttpCore.service.getMainList(Token.token).enqueue(object : retrofit2.Callback<MainRootObject>{

            override fun onFailure(call: Call<MainRootObject>, t: Throwable) {
                t.printStackTrace()
            }

            override fun onResponse(
                call: Call<MainRootObject>,
                response: Response<MainRootObject>
            ) {
                if(response.isSuccessful){
                    itemList = response.body()!!.results
                    var nextPageNum : Int? = response.body()!!.next
                    val mAdapter = MainRecyclerViewAdapter(itemList)
                    mAdapter.setOnMainItemClick(object : MainRecyclerViewAdapter.OnMainItemClick{
                        override fun onMainItemClick(pos: Int) {
                            SiiotUtils.openActivity(this@MainActivity, DetailActivity::class.java){
                                putInt("id", itemList[pos].id)
                            }
                        }
                    })
                    mainRecyclerView.apply {
                        adapter = mAdapter
                        layoutManager = GridLayoutManager(this@MainActivity, 2, GridLayoutManager.VERTICAL, false)
                    }
                    mainNestedScrollView.setOnScrollChangeListener { v: NestedScrollView?, scrollX: Int, scrollY: Int, oldScrollX: Int, oldScrollY: Int ->
                        nextPageNum?.let {
                            v?.let {
                                (v.getChildAt(0) as LinearLayout).let {

                                    if ((scrollY >= mainRecyclerView.measuredHeight - v.measuredHeight) && scrollY > oldScrollY) {
                                        val mLayoutManager =
                                            mainRecyclerView.layoutManager as GridLayoutManager
                                        var visibleItemCount = mLayoutManager.childCount
                                        var totalItemCount = mLayoutManager.itemCount
                                        var pastVisibleItem = mLayoutManager.findFirstVisibleItemPosition()
                                        if (visibleItemCount + pastVisibleItem > totalItemCount - 12) {
                                            var onSending = false
                                            if (!onSending) {
                                                onSending = true
                                                HttpCore.service.getMainList(Token.token).enqueue(object :
                                                    retrofit2.Callback<MainRootObject> {
                                                    override fun onFailure(
                                                        call: Call<MainRootObject>,
                                                        t: Throwable
                                                    ) {
                                                        t.printStackTrace()
                                                        onSending = false
                                                    }

                                                    override fun onResponse(
                                                        call: Call<MainRootObject>,
                                                        response: Response<MainRootObject>
                                                    ) {
                                                        onSending = false
                                                        if (response.isSuccessful) {
                                                            if (response.code() == 200) {
                                                                nextPageNum =
                                                                    response.body()!!.next
                                                                itemList.addAll(response.body()!!.results)
                                                                mainRecyclerView.adapter!!.notifyDataSetChanged()
                                                            }
                                                        }
                                                    }
                                                })
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        })
    }
}
