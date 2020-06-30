package com.example.siiot_android.Activities.Upload.PresignedLevel

import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.widget.NestedScrollView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.siiot_android.R
import com.example.siiot_android.Util.CustomView.CustomBottomBtn
import com.example.siiot_android.Util.SiiotUtils
import com.example.siiot_android.Util.Token
import com.example.siiot_android.data.domain.ShoppingMallItem
import com.example.siiot_android.data.network.HttpCore
import com.google.gson.JsonObject
import kotlinx.android.synthetic.main.fragment_upload_presigned_select_mall.*
import retrofit2.Call
import retrofit2.Response


/**
 * A simple [Fragment] subclass.
 * Activities that contain this fragment must implement the
 * [UploadPresignedSelectMall.OnFragmentInteractionListener] interface
 * to handle interaction events.
 * Use the [UploadPresignedSelectMall.newInstance] factory method to
 * create an instance of this fragment.
 */
class UploadPresignedSelectMall : Fragment() {
    private var listener: OnSelectMallBtnClick? = null
    var itemList : ArrayList<ShoppingMallItem>? = null
    var mallId : Int? = null


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val v = inflater.inflate(R.layout.fragment_upload_presigned_select_mall, container, false)

        val nestedScrollView = v.findViewById<NestedScrollView>(R.id.presignedSelectMallNSV)
        val nocontent = v.findViewById<ConstraintLayout>(R.id.selectMallNoContent)
        val recyclerView = v.findViewById<RecyclerView>(R.id.presignedSelectMallRecyclerView)
        val toolbar = v.findViewById<androidx.appcompat.widget.Toolbar>(R.id.selectMallToolbar)
        val button = v.findViewById<CustomBottomBtn>(R.id.presignedSelectMallBtn)

        button.setOnClickListener {
            mallId?.let {
                listener!!.onSelectMallBtnClick(mallId!!)
                activity!!.supportFragmentManager.beginTransaction().let{
                    it.setCustomAnimations(R.anim.rightin_activity, R.anim.leftout_activity)
                    it.replace(R.id.uploadPresignFrame, UploadPresignedCheckLink()).commit()
                }
            }
        }
        nocontent.visibility = View.GONE

        SiiotUtils.hideKeyboardOnClickOutside(recyclerView, context!!)
        SiiotUtils.hideKeyboardOnClickOutside(nocontent, context!!)
        SiiotUtils.hideKeyboardOnClickOutside(toolbar, context!!)

        //토큰 있는지 없는지 먼저 확인
        HttpCore.service.getShoppingMallList(Token.token!!).enqueue(object : retrofit2.Callback<ArrayList<ShoppingMallItem>>{
            override fun onFailure(call: Call<ArrayList<ShoppingMallItem>>, t: Throwable) {
                t.printStackTrace()
            }

            override fun onResponse(
                call: Call<ArrayList<ShoppingMallItem>>,
                response: Response<ArrayList<ShoppingMallItem>>
            ) {
                if(response.isSuccessful){
                    itemList = response.body()!!
                    var mAdapter = MallRecyclerViewAdapter(itemList!!)
                    mAdapter.setOnMallClick(object : MallRecyclerViewAdapter.OnMallClick{
                        override fun onMallClick(position: Int) {
                            if(mallId == null){
                                mallId = itemList!![position].id
                                itemList!![position].isSelected = true
                            }else{
                                if(mallId == itemList!![position].id){
                                    mallId = null
                                    itemList!![position].isSelected = false
                                }else{
                                    for(i in 0 until itemList!!.size){
                                        itemList!![i].isSelected = false
                                    }
                                    itemList!![position].isSelected = true
                                    mallId = itemList!![position].id
                                }
                            }
                            mAdapter.notifyDataSetChanged()
                            if(mallId != null){
                                presignedSelectMallBtn.apply {
                                    setColorActionBlue()
                                    isClickable = true
                                }
                            }else{
                                presignedSelectMallBtn.apply {
                                    setColorGray()
                                    isClickable = false
                                }
                            }
                        }
                    })
                    presignedSelectMallRecyclerView.let {
                        it.adapter = mAdapter
                        it.layoutManager = LinearLayoutManager(context, RecyclerView.VERTICAL, false)
                    }
                }
            }
        })

        v.findViewById<EditText>(R.id.presignedSelectMallSearch).addTextChangedListener(object : TextWatcher{
            override fun afterTextChanged(p0: Editable?) {
                if(presignedSelectMallSearch.text.toString() == ""){
                    mallId = null
                    presignedSelectMallBtn.apply {
                        setColorGray()
                        isClickable = false
                    }
                    HttpCore.service.getShoppingMallList(Token.token!!).enqueue(object : retrofit2.Callback<ArrayList<ShoppingMallItem>>{
                        override fun onFailure(call: Call<ArrayList<ShoppingMallItem>>, t: Throwable) {
                            t.printStackTrace()
                        }

                        override fun onResponse(
                            call: Call<ArrayList<ShoppingMallItem>>,
                            response: Response<ArrayList<ShoppingMallItem>>
                        ) {
                            if(response.isSuccessful){
                                nestedScrollView.visibility = View.VISIBLE
                                nocontent.visibility = View.GONE
                                itemList = response.body()!!
                                var mAdapter = MallRecyclerViewAdapter(itemList!!)
                                mAdapter.setOnMallClick(object : MallRecyclerViewAdapter.OnMallClick{
                                    override fun onMallClick(position: Int) {
                                        if(mallId == null){
                                            mallId = itemList!![position].id
                                            itemList!![position].isSelected = true
                                        }else{
                                            if(mallId == itemList!![position].id){
                                                mallId = null
                                                itemList!![position].isSelected = false
                                            }else{
                                                for(i in 0 until itemList!!.size){
                                                    itemList!![i].isSelected = false
                                                }
                                                itemList!![position].isSelected = true
                                                mallId = itemList!![position].id
                                            }
                                        }
                                        mAdapter.notifyDataSetChanged()
                                        if(mallId != null){
                                            presignedSelectMallBtn.apply {
                                                setColorActionBlue()
                                                isClickable = true
                                            }
                                        }else{
                                            presignedSelectMallBtn.apply {
                                                setColorGray()
                                                isClickable = false
                                            }
                                        }
                                    }
                                })
                                presignedSelectMallRecyclerView.let {
                                    it.adapter = mAdapter
                                    it.layoutManager = LinearLayoutManager(context, RecyclerView.VERTICAL, false)
                                }
                            }
                        }
                    })
                }else{
                    mallId = null
                    presignedSelectMallBtn.apply {
                        setColorGray()
                        isClickable = false
                    }
                    var data = JsonObject()
                    data.addProperty("keyword", presignedSelectMallSearch.text.toString())
                    HttpCore.service.searchShoppingMallList(Token.token!!, data).enqueue(object : retrofit2.Callback<ArrayList<ShoppingMallItem>>{
                        override fun onFailure(
                            call: Call<ArrayList<ShoppingMallItem>>,
                            t: Throwable
                        ) {
                            t.printStackTrace()
                        }

                        override fun onResponse(
                            call: Call<ArrayList<ShoppingMallItem>>,
                            response: Response<ArrayList<ShoppingMallItem>>
                        ) {
                            if(response.isSuccessful){
                                itemList = response.body()!!
                                if(itemList!!.size == 0){
                                    nestedScrollView.visibility = View.GONE
                                    nocontent.visibility = View.VISIBLE
                                }else{
                                    nestedScrollView.visibility = View.VISIBLE
                                    nocontent.visibility = View.GONE
                                    var mAdapter = MallRecyclerViewAdapter(itemList!!)
                                    mAdapter.setOnMallClick(object : MallRecyclerViewAdapter.OnMallClick{
                                        override fun onMallClick(position: Int) {
                                            if(mallId == null){
                                                mallId = itemList!![position].id
                                                itemList!![position].isSelected = true
                                            }else{
                                                if(mallId == itemList!![position].id){
                                                    mallId = null
                                                    itemList!![position].isSelected = false
                                                }else{
                                                    for(i in 0 until itemList!!.size){
                                                        itemList!![i].isSelected = false
                                                    }
                                                    itemList!![position].isSelected = true
                                                    mallId = itemList!![position].id
                                                }
                                            }
                                            mAdapter.notifyDataSetChanged()
                                            if(mallId != null){
                                                presignedSelectMallBtn.apply {
                                                    setColorActionBlue()
                                                    isClickable = true
                                                }
                                            }else{
                                                presignedSelectMallBtn.apply {
                                                    setColorGray()
                                                    isClickable = false
                                                }
                                            }
                                        }
                                    })
                                    presignedSelectMallRecyclerView.let {
                                        it.adapter = mAdapter
                                        it.layoutManager = LinearLayoutManager(context, RecyclerView.VERTICAL, false)
                                    }
                                }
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
        //

        return v
    }


    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is OnSelectMallBtnClick) {
            listener = context
        } else {
            throw RuntimeException(context.toString() + " must implement OnFragmentInteractionListener")
        }
    }

    override fun onDetach() {
        super.onDetach()
        listener = null
    }
    interface OnSelectMallBtnClick {
        fun onSelectMallBtnClick(mallId: Int)
    }
}
