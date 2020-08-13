package com.mondeique.siiot.Activities.Main

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.NestedScrollView
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.mondeique.siiot.Activities.CommonPage.DetailActivity
import com.mondeique.siiot.Activities.CommonPage.DetailOwnerActivity
import com.mondeique.siiot.R
import com.mondeique.siiot.Util.*
import com.mondeique.siiot.data.domain.*
import com.mondeique.siiot.data.network.HttpCore
import kotlinx.android.synthetic.main.activity_main.*
import kotlinx.android.synthetic.main.bottom_navigation_view.*
import kotlinx.android.synthetic.main.layout_bottomsheet_category.view.*
import retrofit2.Call
import retrofit2.Response

class MainActivity : AppCompatActivity() {
    var itemList = arrayListOf<MainProductClass>()
    var onSending = false
    var firstCategoryList = arrayListOf<CategoryClass>()
    var colorList = arrayListOf<ColorClass>()

    var nextPageNum : Int? = null
    var categoryId : Int? = null
    var colorId : Int? = null
    var colorName : String? = null
    var categoryName : String? = null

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
        setContentView(R.layout.activity_main)

        val bottomNavigationViewExHelper = BottomNavigationViewExHelper()
        bottomNavigationViewExHelper.setUpBottomNavigationViewEx(bottomNavigationView)
        bottomNavigationViewExHelper.enableNavigation(this,bottomNavigationView)
        val menuItem = bottomNavigationView.menu.getItem(0)
        menuItem.setChecked(true)

        mainSearch.setOnClickListener {
            SiiotUtils.openActivity(this, SearchActivity::class.java)
        }
        mainNotification.setOnClickListener {

        }

        var mAdapter = MainRecyclerViewAdapter(itemList)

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
                    nextPageNum = response.body()!!.next
                    mAdapter = MainRecyclerViewAdapter(itemList)
                    mAdapter.setOnMainItemClick(object : MainRecyclerViewAdapter.OnMainItemClick{
                        override fun onMainItemClick(pos: Int) {
                            if(itemList[pos].isOwner){
                                SiiotUtils.openActivity(this@MainActivity, DetailOwnerActivity::class.java){
                                    putInt("id", itemList[pos].id)
                                }
                            }else{
                                SiiotUtils.openActivity(this@MainActivity, DetailActivity::class.java){
                                    putInt("id", itemList[pos].id)
                                }
                            }
                        }
                    })
                    mainRecyclerView.apply {
                        adapter = mAdapter
                        layoutManager = GridLayoutManager(this@MainActivity, 2, GridLayoutManager.VERTICAL, false)
                        addItemDecoration(MarginItemDecoration(resources.displayMetrics.density))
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
                                            if (!onSending) {
                                                onSending = true
                                                HttpCore.service.getMainList(Token.token, nextPageNum!!).enqueue(object :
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

        mainSwipeRefreshLayout.setOnRefreshListener {
            if(categoryId != null && colorId != null){
                HttpCore.service.getMainList(Token.token).enqueue(object : retrofit2.Callback<MainRootObject>{
                    override fun onFailure(call: Call<MainRootObject>, t: Throwable) {
                        t.printStackTrace()
                        SiiotUtils.makeToast(this@MainActivity, "다시 시도해주세요")
                    }

                    override fun onResponse(
                        call: Call<MainRootObject>,
                        response: Response<MainRootObject>
                    ) {
                        if(response.isSuccessful){
                            itemList = response.body()!!.results
                            nextPageNum = response.body()!!.next
                            mAdapter = MainRecyclerViewAdapter(itemList)
                            mAdapter.setOnMainItemClick(object : MainRecyclerViewAdapter.OnMainItemClick{
                                override fun onMainItemClick(pos: Int) {
                                    if(itemList[pos].isOwner){
                                        SiiotUtils.openActivity(this@MainActivity, DetailOwnerActivity::class.java){
                                            putInt("id", itemList[pos].id)
                                        }
                                    }else{
                                        SiiotUtils.openActivity(this@MainActivity, DetailActivity::class.java){
                                            putInt("id", itemList[pos].id)
                                        }
                                    }
                                }
                            })

                            mainRecyclerView.adapter = mAdapter
                            mainSwipeRefreshLayout.isRefreshing = false
                        }
                    }
                })
            }else{
                HttpCore.service.getMainFilteredItem(Token.token, categoryId, colorId).enqueue(object : retrofit2.Callback<MainRootObject>{
                    override fun onFailure(call: Call<MainRootObject>, t: Throwable) {
                        t.printStackTrace()
                        SiiotUtils.makeToast(this@MainActivity, "다시 시도해주세요")
                    }

                    override fun onResponse(
                        call: Call<MainRootObject>,
                        response: Response<MainRootObject>
                    ) {
                        if(response.isSuccessful){
                            val tempData = response.body()!!.results
                            nextPageNum = response.body()!!.next
                            itemList.clear()
                            if(tempData.size != 0){
                                for(i in 0 until tempData.size){
                                    itemList.add(tempData[i])
                                }
                                mainRecyclerView.adapter!!.notifyDataSetChanged()
                            }
                            mainSwipeRefreshLayout.isRefreshing = false
                        }
                    }
                })
            }
        }

        HttpCore.service.getBanner(Token.token).enqueue(object : retrofit2.Callback<ArrayList<BannerClass>>{
            override fun onFailure(call: Call<ArrayList<BannerClass>>, t: Throwable) {
                t.printStackTrace()
            }

            override fun onResponse(call: Call<ArrayList<BannerClass>>, response: Response<ArrayList<BannerClass>>) {
                if(response.isSuccessful){
                    Glide.with(this@MainActivity)
                        .load(response.body()!![0].imageUrl)
                        .override(resources.displayMetrics.widthPixels)
                        .into(mainBanner)
                    mainBanner.setOnClickListener {
                        val intent = Intent(Intent.ACTION_VIEW)
                        val uri = Uri.parse("https://forms.gle/t3XGw5wDudbUmzbb6")
                        intent.data = uri
                        startActivity(intent)
                    }
                }
            }
        })

        mainFilterColor.setOnClickListener {
            val colorDialog = BottomSheetDialog(this@MainActivity, R.style.AppBottomSheetDialogTheme)
            val colorDialogView = layoutInflater.inflate(R.layout.layout_bottomsheet_bank_picker, null)
            colorDialogView.bottomSheetListTitle.text = "어떤 색상을 찾으세요?"
            HttpCore.service.getColorList(Token.token).enqueue(object : retrofit2.Callback<ArrayList<ColorClass>>{
                override fun onFailure(call: Call<ArrayList<ColorClass>>, t: Throwable) {
                    t.printStackTrace()
                }

                override fun onResponse(
                    call: Call<ArrayList<ColorClass>>,
                    response: Response<ArrayList<ColorClass>>
                ) {
                    if(response.isSuccessful){
                        colorList = response.body()!!
                        colorList.add(ColorClass(9999, "선택안함", "#ffffff"))
                        val colorAdapter = ColorBottomSheetRecyclerView(colorList)
                        colorAdapter.setOnColorClick(object : ColorBottomSheetRecyclerView.OnColorClick{
                                override fun onCategorykClick(position: Int) {
                                    colorId = colorList[position].id
                                    if(colorId == 9999){
                                        colorId = null
                                    }
                                    colorName = colorList[position].color
                                    if(colorId == null){
                                        colorName = "칼라"
                                    }
                                    HttpCore.service.getMainFilteredItem(Token.token, categoryId, colorId).enqueue(object : retrofit2.Callback<MainRootObject>{
                                        override fun onFailure(
                                            call: Call<MainRootObject>,
                                            t: Throwable
                                        ) {
                                            t.printStackTrace()
                                            SiiotUtils.makeToast(this@MainActivity, "실패 ㅠ")
                                        }

                                        override fun onResponse(
                                            call: Call<MainRootObject>,
                                            response: Response<MainRootObject>
                                        ) {
                                            if(response.isSuccessful){
                                                itemList = response.body()!!.results
                                                nextPageNum = response.body()!!.next
                                                mAdapter = MainRecyclerViewAdapter(itemList)
                                                mAdapter.setOnMainItemClick(object : MainRecyclerViewAdapter.OnMainItemClick{
                                                    override fun onMainItemClick(pos: Int) {
                                                        if(itemList[pos].isOwner){
                                                            SiiotUtils.openActivity(this@MainActivity, DetailOwnerActivity::class.java){
                                                                putInt("id", itemList[pos].id)
                                                            }
                                                        }else{
                                                            SiiotUtils.openActivity(this@MainActivity, DetailActivity::class.java){
                                                                putInt("id", itemList[pos].id)
                                                            }
                                                        }
                                                    }
                                                })
                                                mainRecyclerView.adapter = mAdapter
                                                colorName?.let {
                                                    mainFilterColor.text = it
                                                }
                                                colorDialog.dismiss()
                                            }
                                        }
                                    })
                                }
                            })
                        colorDialogView.bottomSheetListRecyclerview.apply {
                            layoutManager = LinearLayoutManager(this@MainActivity, LinearLayoutManager.VERTICAL, false)
                            adapter = colorAdapter
                        }
                        colorDialog.setContentView(colorDialogView)
                        colorDialog.show()
                    }
                }
            })
        }

        mainFilterCategory.setOnClickListener {
            val firstCategoryDialog = BottomSheetDialog(this, R.style.AppBottomSheetDialogTheme)
            val view = layoutInflater.inflate(R.layout.layout_bottomsheet_category, null)

            view.bottomSheetListTitle.text = "어떤 옷을 찾으세요?"
            view.bottomSheetFirstCategory.visibility = View.GONE
            HttpCore.service.getFirstCategory(Token.token).enqueue(object : retrofit2.Callback<ArrayList<CategoryClass>>{
                override fun onFailure(call: Call<ArrayList<CategoryClass>>, t: Throwable) {
                    t.printStackTrace()
                }

                override fun onResponse(
                    call: Call<ArrayList<CategoryClass>>,
                    response: Response<ArrayList<CategoryClass>>
                ) {
                    if(response.isSuccessful){
                        firstCategoryList = response.body()!!
                        firstCategoryList.add(CategoryClass(9999, "선택안함", true))
                        val mAdapterCategory = CategoryBottomSheetRecyclerView(firstCategoryList)
                        mAdapterCategory.setOnCategoryClick(object : CategoryBottomSheetRecyclerView.OnCategoryClick{
                            override fun onCategorykClick(position: Int) {
                                categoryId = firstCategoryList[position].id
                                if(categoryId == 9999){
                                    categoryId = null
                                }
                                categoryName = firstCategoryList[position].name
                                if(categoryId == null){
                                    categoryName = "카테고리"
                                }
                                HttpCore.service.getMainFilteredItem(Token.token, categoryId, colorId).enqueue(object : retrofit2.Callback<MainRootObject>{
                                    override fun onFailure(
                                        call: Call<MainRootObject>,
                                        t: Throwable
                                    ) {
                                        t.printStackTrace()
                                        SiiotUtils.makeToast(this@MainActivity, "실패 ㅠ")
                                    }

                                    override fun onResponse(
                                        call: Call<MainRootObject>,
                                        response: Response<MainRootObject>
                                    ) {
                                        if(response.isSuccessful){
                                            itemList = response.body()!!.results
                                            nextPageNum = response.body()!!.next
                                            mAdapter = MainRecyclerViewAdapter(itemList)
                                            mAdapter.setOnMainItemClick(object : MainRecyclerViewAdapter.OnMainItemClick{
                                                override fun onMainItemClick(pos: Int) {
                                                    if(itemList[pos].isOwner){
                                                        SiiotUtils.openActivity(this@MainActivity, DetailOwnerActivity::class.java){
                                                            putInt("id", itemList[pos].id)
                                                        }
                                                    }else{
                                                        SiiotUtils.openActivity(this@MainActivity, DetailActivity::class.java){
                                                            putInt("id", itemList[pos].id)
                                                        }
                                                    }
                                                }
                                            })
                                            mainRecyclerView.adapter = mAdapter
                                            categoryName?.let {
                                                mainFilterCategory.text = it
                                            }
                                            firstCategoryDialog.dismiss()
                                        }
                                    }
                                })
                            }
                        })
                        view.bottomSheetListRecyclerview.apply {
                            layoutManager = LinearLayoutManager(this@MainActivity, LinearLayoutManager.VERTICAL, false)
                            adapter = mAdapterCategory
                        }
                        firstCategoryDialog.apply {
                            setContentView(view)
                            show()
                        }
                    }
                }
            })
        }
    }
}
