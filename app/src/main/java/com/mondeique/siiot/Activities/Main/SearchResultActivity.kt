package com.mondeique.siiot.Activities.Main

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.mondeique.siiot.Activities.CommonPage.DetailActivity
import com.mondeique.siiot.Activities.CommonPage.DetailOwnerActivity
import com.mondeique.siiot.R
import com.mondeique.siiot.Util.MarginItemDecoration
import com.mondeique.siiot.Util.SiiotUtils
import com.mondeique.siiot.Util.Token
import com.mondeique.siiot.data.domain.MainProductClass
import com.mondeique.siiot.data.domain.MainRootObject
import com.mondeique.siiot.data.network.HttpCore
import kotlinx.android.synthetic.main.activity_search_result.*
import retrofit2.Call
import retrofit2.Response

class SearchResultActivity : AppCompatActivity() {
    private val MALL = 100
    private val CATEGORY = 200
    private val PRODUCT = 300
    var itemList = arrayListOf<MainProductClass>()
    var nextPageNum : Int? = null
    var onSending = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_search_result)

        searchResultTop.tabCloseBtn.setOnClickListener {
            SiiotUtils.backToActivity(this, MainActivity::class.java)
        }
        searchResultTop.tabBackBtn.setOnClickListener {
            SiiotUtils.onBackPressed(this)
        }

        val type = intent.getIntExtra("type", -1)
        when(type){
            MALL->{
                val id = intent.getIntExtra("id", -1)
                val name = intent.getStringExtra("name")
                name?.let {
                    searchResultTop.tabText.text = name
                }
                HttpCore.service.searchMall(Token.token, id).enqueue(object : retrofit2.Callback<MainRootObject>{
                    override fun onFailure(call: Call<MainRootObject>, t: Throwable) {
                        t.printStackTrace()
                    }

                    override fun onResponse(
                        call: Call<MainRootObject>,
                        response: Response<MainRootObject>
                    ) {
                        if(response.isSuccessful){
                            itemList =response.body()!!.results
                            nextPageNum = response.body()!!.next

                            setAdapter()

                            searchResultRecylcerView.addOnScrollListener(object : RecyclerView.OnScrollListener(){
                                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                                    nextPageNum?.let {
                                        val lastVisibleItem = (recyclerView.layoutManager as GridLayoutManager).findLastVisibleItemPosition()
                                        if(!onSending){
                                            if(lastVisibleItem > recyclerView.adapter!!.itemCount - 12){
                                                onSending = true
                                                HttpCore.service.searchMall(Token.token, id, it).enqueue(object : retrofit2.Callback<MainRootObject>{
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
                                                        if(response.isSuccessful){
                                                            var resData = response.body()!!.results
                                                            for(i in 0 until resData.size){
                                                                itemList.add(resData[i])
                                                            }
                                                            nextPageNum = response.body()!!.next
                                                            recyclerView.adapter!!.notifyDataSetChanged()
                                                            onSending = false
                                                        }
                                                    }
                                                })
                                            }
                                        }
                                    }
                                }
                            })
                        }
                    }
                })
            }
            CATEGORY->{
                val id = intent.getIntExtra("id", -1)
                val name = intent.getStringExtra("name")
                name?.let {
                    searchResultTop.tabText.text = name
                }
                HttpCore.service.searchCategory(Token.token, id).enqueue(object : retrofit2.Callback<MainRootObject>{
                    override fun onFailure(call: Call<MainRootObject>, t: Throwable) {
                        t.printStackTrace()
                    }

                    override fun onResponse(
                        call: Call<MainRootObject>,
                        response: Response<MainRootObject>
                    ) {
                        if(response.isSuccessful){
                            itemList =response.body()!!.results
                            nextPageNum = response.body()!!.next

                            setAdapter()

                            searchResultRecylcerView.addOnScrollListener(object : RecyclerView.OnScrollListener(){
                                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                                    nextPageNum?.let {
                                        val lastVisibleItem = (recyclerView.layoutManager as GridLayoutManager).findLastVisibleItemPosition()
                                        if(!onSending){
                                            if(lastVisibleItem > recyclerView.adapter!!.itemCount - 12){
                                                onSending = true
                                                HttpCore.service.searchCategory(Token.token, id, it).enqueue(object : retrofit2.Callback<MainRootObject>{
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
                                                        if(response.isSuccessful){
                                                            var resData = response.body()!!.results
                                                            for(i in 0 until resData.size){
                                                                itemList.add(resData[i])
                                                            }
                                                            nextPageNum = response.body()!!.next
                                                            recyclerView.adapter!!.notifyDataSetChanged()
                                                            onSending = false
                                                        }
                                                    }
                                                })
                                            }
                                        }
                                    }
                                }
                            })
                        }
                    }
                })

            }
            PRODUCT->{
                val keyword = intent.getStringExtra("keyword")
                searchResultTop.tabText.text = "검색 결과"
                keyword?.let {keyword ->
                    HttpCore.service.searchProduct(Token.token, keyword).enqueue(object : retrofit2.Callback<MainRootObject>{
                        override fun onFailure(call: Call<MainRootObject>, t: Throwable) {
                            t.printStackTrace()
                        }

                        override fun onResponse(
                            call: Call<MainRootObject>,
                            response: Response<MainRootObject>
                        ) {
                            if(response.isSuccessful){
                                itemList =response.body()!!.results
                                nextPageNum = response.body()!!.next

                                setAdapter()

                                searchResultRecylcerView.addOnScrollListener(object : RecyclerView.OnScrollListener(){
                                    override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                                        nextPageNum?.let {
                                            val lastVisibleItem = (recyclerView.layoutManager as GridLayoutManager).findLastVisibleItemPosition()
                                            if(!onSending){
                                                if(lastVisibleItem > recyclerView.adapter!!.itemCount - 12){
                                                    onSending = true
                                                    HttpCore.service.searchProduct(Token.token, keyword, it).enqueue(object : retrofit2.Callback<MainRootObject>{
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
                                                            if(response.isSuccessful){
                                                                var resData = response.body()!!.results
                                                                for(i in 0 until resData.size){
                                                                    itemList.add(resData[i])
                                                                }
                                                                nextPageNum = response.body()!!.next
                                                                recyclerView.adapter!!.notifyDataSetChanged()
                                                                onSending = false
                                                            }
                                                        }
                                                    })
                                                }
                                            }
                                        }
                                    }
                                })
                            }
                        }
                    })
                }
            }
        }

    }

    fun setAdapter(){
        var mAdapter = MainRecyclerViewAdapter(itemList)
        mAdapter.setOnMainItemClick(object : MainRecyclerViewAdapter.OnMainItemClick{
            override fun onMainItemClick(pos: Int) {
                if(itemList[pos].isOwner){
                    SiiotUtils.openActivity(this@SearchResultActivity, DetailOwnerActivity::class.java){
                        putInt("id", itemList[pos].id)
                    }
                }else{
                    SiiotUtils.openActivity(this@SearchResultActivity, DetailActivity::class.java){
                        putInt("id", itemList[pos].id)
                    }
                }
            }
        })
        searchResultRecylcerView.apply {
            adapter = mAdapter
            layoutManager = GridLayoutManager(this@SearchResultActivity, 2, GridLayoutManager.VERTICAL, false)
            addItemDecoration(MarginItemDecoration(resources.displayMetrics.density))
        }
    }
}
