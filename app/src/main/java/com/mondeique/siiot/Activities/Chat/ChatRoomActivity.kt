package com.mondeique.siiot.Activities.Chat

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.JsonObject
import com.mondeique.siiot.R
import com.mondeique.siiot.Util.SiiotUtils
import com.mondeique.siiot.Util.Token
import com.mondeique.siiot.data.ForEren.Chatcore
import com.mondeique.siiot.data.domain.ChatMsgClass
import com.mondeique.siiot.data.domain.ChatMsgRootObject
import kotlinx.android.synthetic.main.activity_chat_room.*
import okhttp3.*
import okio.ByteString
import org.json.JSONObject
import retrofit2.Call
import java.util.concurrent.TimeUnit

class ChatRoomActivity : AppCompatActivity() {
    private var webSocket : WebSocket? = null
    var itemList = arrayListOf<Any>()
    val myId = Token.id
    var otherPartyImg : String? = null
    var otherPartyName : String? = null
    var onSending = false
    var nextPageNum : Int? = null

    override fun onBackPressed() {
        SiiotUtils.backToActivity(this, ChatActivity::class.java)
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat_room)

        val chatRoomId = intent.getIntExtra("chatRoomId", -1)
        otherPartyImg = intent.getStringExtra("otherPartyImg")
        otherPartyName = intent.getStringExtra("otherPartyName")

        chatRoomTopTab.apply {
            setNavigationIcon(R.drawable.ic_back)
            setNavigationOnClickListener {
                onBackPressed()
            }
        }
        chatRoomTopText.text = otherPartyName


        fun start(){
            val client = OkHttpClient.Builder()
                .readTimeout(30, TimeUnit.SECONDS)
                .build()
            val request = Request.Builder()
                .url("ws://13.124.198.139:8000/ws/chat/${chatRoomId}/")
                .build()
            webSocket = client.newWebSocket(request, object : WebSocketListener(){
                private val NORMAL_CLOSURE_STATUS = 1000
                override fun onOpen(webSocket: WebSocket, response: Response) {
//        webSocket.send("{\"message\": \"hihi\"}")
//        webSocket.send("What's up ?")
                }

                override fun onMessage(webSocket: WebSocket, text: String) {
                    output(text)
//        SiiotUtils.makeToast(context, text)
                }

                override fun onMessage(webSocket: WebSocket, bytes: ByteString) {
//        SiiotUtils.makeToast(context, bytes.toString())
                }

                override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                    webSocket!!.close(NORMAL_CLOSURE_STATUS, null)
                    start()
                }

                override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                    t.printStackTrace()
                }
            })

            client.dispatcher.executorService.shutdown()
        }

        start()

        Chatcore.service.getMsgList(Token.token!!, chatRoomId).enqueue(object : retrofit2.Callback<ChatMsgRootObject>{
            override fun onFailure(call: Call<ChatMsgRootObject>, t: Throwable) {
                t.printStackTrace()
            }

            override fun onResponse(
                call: Call<ChatMsgRootObject>,
                response: retrofit2.Response<ChatMsgRootObject>
            ) {
                if(response.isSuccessful){
                    val rawData = response.body()!!.results
                    addItem(rawData)
                    nextPageNum = response.body()!!.nextPageNum

                    val mAdapter = MessageRecyclerViewAdapter(itemList)
                    messageListRecyclerView.apply {
                        adapter = mAdapter
                        layoutManager = LinearLayoutManager(this@ChatRoomActivity, LinearLayoutManager.VERTICAL, true)
                        scrollToPosition(0)
                        addOnScrollListener(object : RecyclerView.OnScrollListener(){
                            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                                nextPageNum?.let {
                                    val lastVisibleItem = (recyclerView.layoutManager as LinearLayoutManager).findLastVisibleItemPosition()
                                    if(!onSending){
                                        if(lastVisibleItem > recyclerView.adapter!!.itemCount - 3){
                                            onSending = true
                                            Chatcore.service.getMsgList(Token.token!!, chatRoomId, it).enqueue(object : retrofit2.Callback<ChatMsgRootObject>{
                                                override fun onFailure(call: Call<ChatMsgRootObject>, t: Throwable) {
                                                    t.printStackTrace()
                                                    onSending = false
                                                }

                                                override fun onResponse(
                                                    call: Call<ChatMsgRootObject>,
                                                    response: retrofit2.Response<ChatMsgRootObject>
                                                ) {
                                                    if(response.isSuccessful){
                                                        var resData = response.body()!!.results
                                                        addItem(resData)
                                                        nextPageNum = response.body()!!.nextPageNum
                                                        messageListRecyclerView.adapter!!.notifyDataSetChanged()
                                                    }
                                                    onSending = false
                                                }
                                            })
                                        }
                                    }
                                }
                            }
                        })
                    }
                }
            }
        })

        chatRoomSend.setOnClickListener {
            if(chatRoomText.text.toString() != ""){
                val msg = JsonObject()
                msg.addProperty("message_type", 1)
                msg.addProperty("text", chatRoomText.text.toString())
                Chatcore.service.send(Token.token!!, chatRoomId, msg).enqueue(object : retrofit2.Callback<Unit>{
                    override fun onFailure(call: Call<Unit>, t: Throwable) {
                        t.printStackTrace()
                        SiiotUtils.makeToast(this@ChatRoomActivity, "전송에 실패하였습니다..")
                    }

                    override fun onResponse(call: Call<Unit>, response: retrofit2.Response<Unit>) {
                        chatRoomText.setText("")
                    }
                })
            }
        }


//        textView39.setOnClickListener {
//            var message = JsonObject()
//            message.addProperty("text", "hihihihihihi")
//            Chatcore.service.send(Token.token!!, chatRoomId, message).enqueue(object : retrofit2.Callback<Unit>{
//                override fun onFailure(call: Call<Unit>, t: Throwable) {
//                    t.printStackTrace()
//                    SiiotUtils.makeToast(this@ChatRoomActivity, "전송실패!!, onFail")
//                }
//
//                override fun onResponse(call: Call<Unit>, response: retrofit2.Response<Unit>) {
//                    if(response.isSuccessful){
//                        SiiotUtils.makeToast(this@ChatRoomActivity, "전송 성공!!")
//                    }else{
//                        SiiotUtils.makeToast(this@ChatRoomActivity, "실패! 통신은 성공!")
//                    }
//                }
//            })
//        }
    }
    private fun output(txt : String){
        runOnUiThread(object : Runnable{
            override fun run() {
                val txtObject = JSONObject(txt)
                if(txtObject.getInt("owner") == Token.id!!){
                    itemList.add(0, MessageMineClass(txtObject.getString("message"), 1, null, txtObject.getString("created_at")))
                    messageListRecyclerView.adapter?.notifyDataSetChanged()
                }else{
                    itemList.add(0, MessageOthersClass(txtObject.getString("message"), 1, null, txtObject.getString("created_at"), otherPartyName!!, otherPartyImg!!))
                    messageListRecyclerView.adapter?.notifyDataSetChanged()
                }
            }
        })
    }

    override fun onPause(){
        webSocket!!.close(1001, "getout")
        super.onPause()
    }

    fun addItem(rawData : ArrayList<ChatMsgClass>){
        for(i in 0 until rawData.size){
            if(i != rawData.size -1){
                if(rawData[i].createdAt == rawData[i+1].createdAt){
                    itemList.add(MessageDateClass(rawData[i].createdAt))
                }
            }

            if(rawData[i].owner == myId){
                itemList.add(MessageMineClass(rawData[i].text, rawData[i].type, rawData[i].messageImageUrl, rawData[i].createdAt))
            }else{
                itemList.add(MessageOthersClass(rawData[i].text, rawData[i].type, rawData[i].messageImageUrl, rawData[i].createdAt, otherPartyName!!, otherPartyImg!!))
            }
        }
    }

}
