package com.example.siiot_android.Activities.Main

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.siiot_android.R
import com.example.siiot_android.data.domain.SearchCategoryClass
import com.example.siiot_android.data.domain.SearchMallClass
import de.hdodenhof.circleimageview.CircleImageView
import kotlinx.android.synthetic.main.layout_recyclerview_search_category.view.*
import kotlinx.android.synthetic.main.layout_recyclerview_search_devider.view.*
import kotlinx.android.synthetic.main.layout_recyclerview_search_mall.view.*
import kotlinx.android.synthetic.main.layout_recyclerview_search_product.view.*

class SearchRecyclerViewAdapter (itemList : ArrayList<Any>) : RecyclerView.Adapter<SearchRecyclerViewAdapter.SearchBaseViewHolder>(){
    var mData = itemList
    private val DEVIDER = 0
    private val CATEGORY = 1
    private val MALL = 2
    private val PRODUCT = 3

    interface CategoryClickListener{
        fun categoryClickListener(position: Int)
    }
    var mCategoryClickListener : CategoryClickListener? = null
    fun setCategoryClickListener(listener : CategoryClickListener){
        mCategoryClickListener = listener
    }

    interface MallClickListener{
        fun mallClickListener(position: Int)
    }
    var mMallClickListener : MallClickListener? = null
    fun setMallClickListener(listener : MallClickListener){
        mMallClickListener = listener
    }

    interface ProductClickListener{
        fun productClickListener(position: Int)
    }
    var mProductClickListener : ProductClickListener? = null
    fun setProductClickListener(listener : ProductClickListener){
        mProductClickListener = listener
    }


    abstract class SearchBaseViewHolder(view: View) : RecyclerView.ViewHolder(view){

    }

    class SearchDeviderViewHolder(view: View) : SearchBaseViewHolder(view){
        var deviderText = view.searchDevider as TextView
    }

    class SearchCategoryViewHolder(view : View, mListener : CategoryClickListener) : SearchBaseViewHolder(view){
        var categoryText = view.searchCategoryText as TextView
        var box = view.searchCategoryItem as ConstraintLayout
        init {
            box.setOnClickListener {
                mListener.categoryClickListener(adapterPosition)
            }
        }
    }

    class SearchProducViewHolder(view : View, mListener : ProductClickListener) : SearchBaseViewHolder(view){
        var productText = view.searchProductText as TextView
        var productBox = view.searchProductItem as ConstraintLayout
        init {
            productBox.setOnClickListener {
                mListener.productClickListener(adapterPosition)
            }
        }
    }

    class SearchMallViewHolder(view : View, mListener : MallClickListener) : SearchBaseViewHolder(view){
        var searchMallImg = view.searchMallImg as CircleImageView
        var searchMallText = view.searchMallText as TextView
        var searchMallBox = view.searchMallItem as ConstraintLayout
        init {
            searchMallBox.setOnClickListener {
                mListener.mallClickListener(adapterPosition)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SearchBaseViewHolder {
        when(viewType){
            DEVIDER -> {
                val view = LayoutInflater.from(parent.context).inflate(R.layout.layout_recyclerview_search_devider, parent, false)
                return SearchDeviderViewHolder(view)
            }
            CATEGORY -> {
                val view = LayoutInflater.from(parent.context).inflate(R.layout.layout_recyclerview_search_category, parent, false)
                return SearchCategoryViewHolder(view, mCategoryClickListener!!)
            }
            MALL -> {
                val view = LayoutInflater.from(parent.context).inflate(R.layout.layout_recyclerview_search_mall, parent, false)
                return SearchMallViewHolder(view, mMallClickListener!!)
            }
            else -> {
                val view = LayoutInflater.from(parent.context).inflate(R.layout.layout_recyclerview_search_product, parent, false)
                return SearchProducViewHolder(view, mProductClickListener!!)
            }
        }
    }

    override fun getItemCount(): Int {
        return mData.size
    }

    override fun onBindViewHolder(holder: SearchBaseViewHolder, position: Int) {
        val tempData = mData[position]
        when(tempData){
            is SearchDeviderClass -> {
                val baseHolder = holder as SearchDeviderViewHolder
                baseHolder.deviderText.text = tempData.deviderText
            }
            is SearchCategoryClass -> {
                val baseHolder = holder as SearchCategoryViewHolder
                baseHolder.categoryText.text = "${tempData.name}(${tempData.count}개)"
            }
            is SearchMallClass -> {
                val baseHolder = holder as SearchMallViewHolder
                baseHolder.searchMallText.text = "${tempData.name}(${tempData.count}개)"
                Glide.with(baseHolder.searchMallBox)
                    .load(tempData.image)
                    .centerCrop()
                    .into(baseHolder.searchMallImg)
            }
            is SearchProductClass -> {
                val baseHolder = holder as SearchProducViewHolder
                baseHolder.productText.text = "'${tempData.keyword}' 이름의 상품 ${tempData.count}개"
            }
            else -> {

            }
        }
    }

    override fun getItemViewType(position: Int): Int {
        return when(mData[position]){
            is SearchDeviderClass -> DEVIDER
            is SearchCategoryClass -> CATEGORY
            is SearchMallClass -> MALL
            is SearchProductClass -> PRODUCT
            else -> PRODUCT
        }
    }
}

class SearchDeviderClass(text : String){
    val deviderText = text
}

class SearchProductClass(keyword : String, count : Int){
    val keyword = keyword
    val count = count
}