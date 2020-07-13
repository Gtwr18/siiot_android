package com.example.siiot_android.Activities.Favorite

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.example.siiot_android.Activities.CommonPage.DetailActivity
import com.example.siiot_android.Activities.CommonPage.DetailOwnerActivity
import com.example.siiot_android.Activities.Main.MainRecyclerViewAdapter
import com.example.siiot_android.R
import com.example.siiot_android.Util.BottomNavigationViewExHelper
import com.example.siiot_android.Util.FavoriteMarginItemDecoration
import com.example.siiot_android.Util.SiiotUtils
import com.example.siiot_android.Util.Token
import com.example.siiot_android.data.domain.MainProductClass
import com.example.siiot_android.data.network.HttpCore
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import kotlinx.android.synthetic.main.activity_favorite.*
import kotlinx.android.synthetic.main.bottom_navigation_view.*
import retrofit2.Call
import retrofit2.Response

class FavoriteActivity : AppCompatActivity() {
    var itemList = arrayListOf<MainProductClass>()
    var itemList2 = arrayListOf<MainProductClass>()
    var onEditList = arrayListOf<MainProductClass>()
    var onSending = false
    var mAdapter : MainRecyclerViewAdapter? = null
    var mAdapter2 : FavoriteEditRecyclerViewAdapter? = null

    //closing control
    var time :Long = 0
    override fun onBackPressed() {
        if(System.currentTimeMillis()-time>=2000){
            time = System.currentTimeMillis()
            Toast.makeText(this,"뒤로버튼을 한번 더 누르시면 종료됩니다.", Toast.LENGTH_LONG).show()
        }else if (System.currentTimeMillis()-time<2000){
            val a = Intent(Intent.ACTION_MAIN)
            a.addCategory(Intent.CATEGORY_HOME)
            a.flags = Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(a)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_favorite)

        val bottomNavigationViewExHelper = BottomNavigationViewExHelper()
        bottomNavigationViewExHelper.setUpBottomNavigationViewEx(bottomNavigationView)
        bottomNavigationViewExHelper.enableNavigation(this,bottomNavigationView)
        val menuItem = bottomNavigationView.menu.getItem(1)
        menuItem.setChecked(true)

        favoriteEditBtn.setOnClickListener {
            favoriteRecyclerView.adapter = null
            mAdapter2 = FavoriteEditRecyclerViewAdapter(itemList2)
            mAdapter2!!.setOnEditClickListener(object : FavoriteEditRecyclerViewAdapter.OnEditClickListener{
                override fun onEditClickListener(position: Int) {
                    if(itemList2[position].onEdit){
                        onEditList.remove(itemList2[position])
                    }else{
                        onEditList.add(itemList2[position])
                    }
                    if (onEditList.size ==0){
                        favoriteBottomBtn.setColorGray()
                        favoriteBottomBtn.isClickable = false
                    }else{
                        favoriteBottomBtn.setColorActionBlue()
                        favoriteBottomBtn.isClickable = true
                    }
                    itemList2[position].onEdit = !itemList2[position].onEdit
                    favoriteRecyclerView.adapter!!.notifyDataSetChanged()
                }
            })
            favoriteRecyclerView.adapter = mAdapter2
            it.visibility = View.GONE
            favoriteEditCompleteBtn.visibility = View.VISIBLE
            favoriteBottomBtn.visibility = View.VISIBLE
            bottomNavigationView.visibility = View.GONE

        }
        favoriteBottomBtn.setOnClickListener {
            JsonObject().let {
                val jarray = JsonArray()
                for(i in 0 until onEditList.size){
                    jarray.add(onEditList[i].id)
                }
                it.add("product_id", jarray)
                HttpCore.service.deleteLikes(Token.token!!, it).enqueue(object : retrofit2.Callback<Unit>{
                    override fun onFailure(call: Call<Unit>, t: Throwable) {
                        t.printStackTrace()
                    }

                    override fun onResponse(call: Call<Unit>, response: Response<Unit>) {
                        if(response.isSuccessful){
                            for(i in 0 until onEditList.size){
                                itemList2.remove(onEditList[i])
                            }
                            onEditList.clear()
                            favoriteRecyclerView.adapter!!.notifyDataSetChanged()
                            favoriteBottomBtn.setColorGray()
                            favoriteBottomBtn.isClickable = false
                        }
                    }
                })
            }
        }
        favoriteEditCompleteBtn.setOnClickListener {
            favoriteBottomBtn.visibility = View.GONE
            bottomNavigationView.visibility = View.VISIBLE
            it.visibility = View.GONE
            favoriteEditBtn.visibility = View.VISIBLE
            onEditList.clear()
            HttpCore.service.likesRetrieve(Token.token!!).enqueue(object : retrofit2.Callback<ArrayList<MainProductClass>>{
                override fun onFailure(call: Call<ArrayList<MainProductClass>>, t: Throwable) {
                    t.printStackTrace()
                }

                override fun onResponse(
                    call: Call<ArrayList<MainProductClass>>,
                    response: Response<ArrayList<MainProductClass>>
                ) {
                    if(response.isSuccessful){
                        itemList = response.body()!!
                        itemList2 = itemList
                        if(itemList.size == 0){
                            favoriteMidBox.visibility = View.VISIBLE
                            favoriteRecyclerView.visibility = View.GONE
                            favoriteEditBtn.visibility = View.GONE
                        }else{
                            favoriteEditBtn.visibility = View.VISIBLE
                            favoriteMidBox.visibility = View.GONE
                            favoriteRecyclerView.visibility = View.VISIBLE
                        }
                        mAdapter!!.notifyDataSetChanged()
                        favoriteRecyclerView.adapter = mAdapter
                    }
                }
            })
        }

        HttpCore.service.likesRetrieve(Token.token!!).enqueue(object : retrofit2.Callback<ArrayList<MainProductClass>>{
            override fun onFailure(call: Call<ArrayList<MainProductClass>>, t: Throwable) {
                t.printStackTrace()
            }

            override fun onResponse(
                call: Call<ArrayList<MainProductClass>>,
                response: Response<ArrayList<MainProductClass>>
            ) {
                if(response.isSuccessful){
                    itemList = response.body()!!
                    itemList2 = itemList
                    if(itemList.size == 0){
                        favoriteMidBox.visibility = View.VISIBLE
                        favoriteRecyclerView.visibility = View.GONE
                        favoriteEditBtn.visibility = View.GONE
                    }else{
                        favoriteEditBtn.visibility = View.VISIBLE
                        favoriteMidBox.visibility = View.GONE
                        favoriteRecyclerView.visibility = View.VISIBLE

                    }
                    mAdapter = MainRecyclerViewAdapter(itemList)
                    mAdapter!!.setOnMainItemClick(object : MainRecyclerViewAdapter.OnMainItemClick{
                        override fun onMainItemClick(pos: Int) {
                            if(itemList[pos].isOwner){
                                SiiotUtils.openActivity(this@FavoriteActivity, DetailOwnerActivity::class.java){
                                    putInt("id", itemList[pos].id)
                                }
                            }else{
                                val intent = Intent(this@FavoriteActivity, DetailActivity::class.java)
                                intent.putExtra("id", itemList[pos].id)
                                startActivityForResult(intent, 2500)
                                overridePendingTransition(R.anim.rightin_activity, R.anim.leftout_activity)
                            }
                        }
                    })
                    favoriteRecyclerView.apply {
                        adapter = mAdapter
                        layoutManager = GridLayoutManager(this@FavoriteActivity, 2, GridLayoutManager.VERTICAL, false)
                        addItemDecoration(FavoriteMarginItemDecoration(resources.displayMetrics.density))
                    }
                }
            }
        })
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if(requestCode == 2500){
            if(resultCode == Activity.RESULT_OK){
                if(data!!.getBooleanExtra("isChanged", false)){
                    HttpCore.service.likesRetrieve(Token.token!!).enqueue(object : retrofit2.Callback<ArrayList<MainProductClass>>{
                        override fun onFailure(call: Call<ArrayList<MainProductClass>>, t: Throwable) {
                            t.printStackTrace()
                        }

                        override fun onResponse(
                            call: Call<ArrayList<MainProductClass>>,
                            response: Response<ArrayList<MainProductClass>>
                        ) {
                            if(response.isSuccessful){
                                itemList = response.body()!!
                                itemList2 = itemList
                                if(itemList.size == 0){
                                    favoriteMidBox.visibility = View.VISIBLE
                                    favoriteRecyclerView.visibility = View.GONE
                                    favoriteEditBtn.visibility = View.GONE
                                }else{
                                    favoriteEditBtn.visibility = View.VISIBLE
                                    favoriteMidBox.visibility = View.GONE
                                    favoriteRecyclerView.visibility = View.VISIBLE

                                }
                                mAdapter = MainRecyclerViewAdapter(itemList)
                                mAdapter!!.setOnMainItemClick(object : MainRecyclerViewAdapter.OnMainItemClick{
                                    override fun onMainItemClick(pos: Int) {
                                        if(itemList[pos].isOwner){
                                            SiiotUtils.openActivity(this@FavoriteActivity, DetailOwnerActivity::class.java){
                                                putInt("id", itemList[pos].id)
                                            }
                                        }else{
                                            val intent = Intent(this@FavoriteActivity, DetailActivity::class.java)
                                            intent.putExtra("id", itemList[pos].id)
                                            startActivityForResult(intent, 2500)
                                            overridePendingTransition(R.anim.rightin_activity, R.anim.leftout_activity)
                                        }
                                    }
                                })
                                favoriteRecyclerView.apply {
                                    adapter = mAdapter
                                }
                            }
                        }
                    })
                }
            }
        }
    }

}
