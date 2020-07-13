package com.example.siiot_android.Activities.Main

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.siiot_android.R
import com.example.siiot_android.Util.SiiotUtils
import com.example.siiot_android.data.domain.SearchCategoryClass
import com.example.siiot_android.data.domain.SearchMallClass
import com.example.siiot_android.data.domain.SearchRootObject
import com.example.siiot_android.data.network.HttpCore
import kotlinx.android.synthetic.main.activity_search.*
import retrofit2.Call
import retrofit2.Response

class SearchActivity : AppCompatActivity() {
    var itemList = arrayListOf<Any>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_search)

        SiiotUtils.hideKeyboardOnClickOutside(searchMid, this)
        val mAdapter = SearchRecyclerViewAdapter(itemList)
        mAdapter.apply {
            setCategoryClickListener(object : SearchRecyclerViewAdapter.CategoryClickListener{
                override fun categoryClickListener(position: Int) {
                    SiiotUtils.openActivity(this@SearchActivity, SearchResultActivity::class.java){
                        putInt("type", 200)
                        putInt("id", (itemList[position] as SearchCategoryClass).id)
                        putString("name", (itemList[position] as SearchCategoryClass).name)
                    }
                }
            })
            setMallClickListener(object : SearchRecyclerViewAdapter.MallClickListener{
                override fun mallClickListener(position: Int) {
                    SiiotUtils.openActivity(this@SearchActivity, SearchResultActivity::class.java){
                        putInt("type", 100)
                        putInt("id", (itemList[position] as SearchMallClass).id)
                        putString("name", (itemList[position] as SearchMallClass).name)
                    }
                }
            })
            setProductClickListener(object : SearchRecyclerViewAdapter.ProductClickListener{
                override fun productClickListener(position: Int) {
                    SiiotUtils.openActivity(this@SearchActivity, SearchResultActivity::class.java){
                        putInt("type", 300)
                        putString("keyword", (itemList[position] as SearchProductClass).keyword)
                    }
                }
            })
        }

        searchRecyclerView.let {
            it.adapter = mAdapter
            it.layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        }

        searchTopTab.setNavigationOnClickListener {
            SiiotUtils.onBackPressed(this)
        }

        searchBarText.addTextChangedListener(object : TextWatcher{
            override fun afterTextChanged(p0: Editable?) {
                var keyword = searchBarText.text.toString()
                if(keyword == ""){
                    itemList.clear()
                    mAdapter.notifyDataSetChanged()
                }else{
                    HttpCore.service.searchKeyword(searchBarText.text.toString()).enqueue(object : retrofit2.Callback<SearchRootObject>{
                        override fun onFailure(call: Call<SearchRootObject>, t: Throwable) {
                            t.printStackTrace()
                        }

                        override fun onResponse(
                            call: Call<SearchRootObject>,
                            response: Response<SearchRootObject>
                        ) {
                            if(response.isSuccessful){
                                var tempData = response.body()!!
                                itemList.clear()
                                if(tempData.shoppingMallResult.size >0){
                                    itemList.add(SearchDeviderClass("쇼핑몰"))
                                    for(i in 0 until tempData.shoppingMallResult.size){
                                        itemList.add(tempData.shoppingMallResult[i])
                                    }
                                }
                                if(tempData.categoryResult.size > 0){
                                    itemList.add(SearchDeviderClass("카테고리"))
                                    for(i in 0 until tempData.categoryResult.size){
                                        itemList.add(tempData.categoryResult[i])
                                    }
                                }
                                itemList.add(SearchProductClass(keyword, tempData.productResult))

                                mAdapter.notifyDataSetChanged()
                            }
                        }
                    })
                }
            }

            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
            }

            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
            }
        })
    }
}
