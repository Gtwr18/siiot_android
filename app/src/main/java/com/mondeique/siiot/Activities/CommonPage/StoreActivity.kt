package com.mondeique.siiot.Activities.CommonPage

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.mondeique.siiot.Activities.Main.MainActivity
import com.mondeique.siiot.R
import com.mondeique.siiot.Util.SiiotUtils
import com.mondeique.siiot.Util.Token
import com.mondeique.siiot.data.domain.SellerClass
import com.mondeique.siiot.data.domain.StoreItemClass
import com.mondeique.siiot.data.network.HttpCore
import kotlinx.android.synthetic.main.activity_store.*
import retrofit2.Call
import retrofit2.Response

class StoreActivity : AppCompatActivity() {
    var itemList = arrayListOf<StoreItemClass>()
    var sellerId = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_store)

        storeTop.tabBackBtn.setOnClickListener {
            SiiotUtils.onBackPressed(this)
        }


        sellerId = intent.getIntExtra("id", -1)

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
                                SiiotUtils.openActivityForResult(this@StoreActivity, DetailOwnerActivity::class.java, 1111){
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
                    setRating(tempData.rating, arrayListOf<ImageView>(storeStar1,storeStar2,storeStar3,storeStar4,storeStar5))
                    Glide.with(this@StoreActivity)
                        .load(tempData.profileImg)
                        .into(storeProfile)
                    storeName.text = tempData.name
                    storeScore.text = tempData.rating.toString()
                }
            }
        })
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if(requestCode == 1111){
            if(resultCode == Activity.RESULT_OK){
                if(data!!.getBooleanExtra("isChanged", false)){
                    if(sellerId != -1){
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
                                                SiiotUtils.openActivityForResult(this@StoreActivity, DetailOwnerActivity::class.java, 1111){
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
                    }else{
                        SiiotUtils.backToActivity(this, MainActivity::class.java)
                    }
                }
            }
        }
    }

    fun setRating(reviewRate : Float, ratingStar : ArrayList<ImageView>){
        val ratingInt = reviewRate.toInt()
        for(i in 0 until ratingInt){
            ratingStar[i].setImageResource(R.drawable.ic_actionblue_star_on)
        }
    }
}
