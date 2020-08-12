package com.mondeique.siiot.Activities.Chat

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.mondeique.siiot.R
import com.mondeique.siiot.Util.BottomNavigationViewExHelper
import com.mondeique.siiot.Util.DealItemItemDecoration
import com.mondeique.siiot.Util.SiiotUtils
import com.mondeique.siiot.Util.Token
import com.mondeique.siiot.data.ForEren.Chatcore
import com.mondeique.siiot.data.domain.ChatRoomItem
import kotlinx.android.synthetic.main.activity_chat.*
import kotlinx.android.synthetic.main.bottom_navigation_view.*
import retrofit2.Call
import retrofit2.Response

class ChatActivity : AppCompatActivity() {
    var itemList = arrayListOf<ChatRoomItem>()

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
        setContentView(R.layout.activity_chat)

        val bottomNavigationViewExHelper = BottomNavigationViewExHelper()
        bottomNavigationViewExHelper.setUpBottomNavigationViewEx(bottomNavigationView)
        bottomNavigationViewExHelper.enableNavigation(this,bottomNavigationView)
        val menuItem = bottomNavigationView.menu.getItem(3)
        menuItem.setChecked(true)


        Chatcore.service.getChatRooms(Token.token!!).enqueue(object : retrofit2.Callback<ArrayList<ChatRoomItem>>{
            override fun onFailure(call: Call<ArrayList<ChatRoomItem>>, t: Throwable) {
                t.printStackTrace()
            }

            override fun onResponse(
                call: Call<ArrayList<ChatRoomItem>>,
                response: Response<ArrayList<ChatRoomItem>>
            ) {
                if(response.isSuccessful){
                    itemList = response.body()!!
                    if(itemList.size == 0){
                        chatRecyclerView.visibility = View.GONE
                        chatNoMsg.visibility = View.VISIBLE
                    }else{
                        chatRecyclerView.visibility = View.VISIBLE
                        chatNoMsg.visibility = View.GONE

                        val mAdapter = ChatRoomRecyclerViewAdapter(itemList)
                        mAdapter.setChatRoomItemClick(object : ChatRoomRecyclerViewAdapter.ChatRoomItemClick{
                            override fun onChackRoomItemClick(position: Int) {
                                SiiotUtils.openActivityForResult(this@ChatActivity, ChatRoomActivity::class.java, 2020){
                                    putString("productImg", itemList[position].product.imageUrl)
                                    putString("productName", itemList[position].product.name)
                                    putInt("price", itemList[position].product.price)
                                    putInt("detailId", itemList[position].product.id)
                                    putInt("chatRoomId", itemList[position].id)
                                    if(itemList[position].seller.id == Token.id){
                                        putString("otherPartyImg", itemList[position].buyer.profileImg)
                                        putString("otherPartyName", itemList[position].buyer.name)
                                    }else{
                                        putString("otherPartyImg", itemList[position].seller.profileImg)
                                        putString("otherPartyName", itemList[position].seller.name)
                                    }
                                }
                            }
                        })

                        chatRecyclerView.apply {
                            adapter = mAdapter
                            layoutManager = LinearLayoutManager(this@ChatActivity, LinearLayoutManager.VERTICAL, false)
                            addItemDecoration(DealItemItemDecoration(resources.displayMetrics.density))
                        }
                    }
                }else{
                    chatRecyclerView.visibility = View.GONE
                    chatNoMsg.visibility = View.VISIBLE
                }
            }
        })

        chatRoomRefreshLayout.setOnRefreshListener {
            Chatcore.service.getChatRooms(Token.token!!).enqueue(object : retrofit2.Callback<ArrayList<ChatRoomItem>>{
                override fun onFailure(call: Call<ArrayList<ChatRoomItem>>, t: Throwable) {
                    t.printStackTrace()
                    chatRoomRefreshLayout.isRefreshing = false
                }

                override fun onResponse(
                    call: Call<ArrayList<ChatRoomItem>>,
                    response: Response<ArrayList<ChatRoomItem>>
                ) {
                    if(response.isSuccessful){
                        itemList = response.body()!!
                        if(itemList.size == 0){
                            chatRecyclerView.visibility = View.GONE
                            chatNoMsg.visibility = View.VISIBLE
                        }else{
                            chatRecyclerView.visibility = View.VISIBLE
                            chatNoMsg.visibility = View.GONE

                            chatRecyclerView.adapter!!.notifyDataSetChanged()
                        }
                    }else{
                        chatRecyclerView.visibility = View.GONE
                        chatNoMsg.visibility = View.VISIBLE
                    }
                    chatRoomRefreshLayout.isRefreshing = false
                }
            })
        }
    }
}
