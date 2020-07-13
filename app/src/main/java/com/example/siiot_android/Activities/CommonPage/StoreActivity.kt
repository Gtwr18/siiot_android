package com.example.siiot_android.Activities.CommonPage

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.siiot_android.R
import com.example.siiot_android.Util.SiiotUtils
import com.example.siiot_android.Util.Token
import com.example.siiot_android.data.domain.SellerClass
import com.example.siiot_android.data.domain.StoreItemClass
import com.example.siiot_android.data.network.HttpCore
import kotlinx.android.synthetic.main.activity_store.*
import retrofit2.Call
import retrofit2.Response

class StoreActivity : AppCompatActivity() {
    var itemList = arrayListOf<StoreItemClass>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_store)

        storeTop.tabBackBtn.setOnClickListener {
            SiiotUtils.onBackPressed(this)
        }


        val sellerId = intent.getIntExtra("id", -1)

        HttpCore.service.getStoreItems(Token.token, sellerId).enqueue(object : retrofit2.Callback<ArrayList<StoreItemClass>>{
            override fun onFailure(call: Call<ArrayList<StoreItemClass>>, t: Throwable) {
                t.printStackTrace()
            }

            override fun onResponse(
                call: Call<ArrayList<StoreItemClass>>,
                response: Response<ArrayList<StoreItemClass>>
            ) {
                if(response.isSuccessful){
                    itemList = response.body()!!
                    var mAdapter = StoreRecyclerViewAdapter(itemList)
                    mAdapter.setOnStoreItemClick(object : StoreRecyclerViewAdapter.OnStoreItemClick{
                        override fun onStoreItemClick(position: Int) {
                            if(itemList[position].isOwner){
                                SiiotUtils.openActivity(this@StoreActivity, DetailOwnerActivity::class.java){
                                    putInt("id", itemList[position].id)
                                }
                            }else{
                                SiiotUtils.openActivity(this@StoreActivity, DetailActivity::class.java){
                                    putInt("id", itemList[position].id)
                                }
                            }
                        }
                    })
                    storeRecyclerView.apply {
                        adapter = mAdapter
                        layoutManager = LinearLayoutManager(this@StoreActivity, LinearLayoutManager.VERTICAL, false)
                    }
                }
            }
        })

        HttpCore.service.getProfile(sellerId).enqueue(object : retrofit2.Callback<SellerClass>{
            override fun onFailure(call: Call<SellerClass>, t: Throwable) {
                t.printStackTrace()
            }

            override fun onResponse(call: Call<SellerClass>, response: Response<SellerClass>) {
                if(response.isSuccessful){
                    val tempData = response.body()!!
                    Glide.with(this@StoreActivity)
                        .load(tempData.profileImg)
                        .into(storeProfile)
                    storeName.text = tempData.name
                    storeScore.text = tempData.rating.toString()
                }
            }
        })
    }
}
