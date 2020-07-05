package com.example.siiot_android.Activities.Chat

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.siiot_android.R
import com.example.siiot_android.Util.SiiotUtils
import kotlinx.android.synthetic.main.activity_chat_room.*
import okhttp3.*
import okio.ByteString
import java.util.concurrent.TimeUnit

class ChatRoomActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat_room)

        val client = OkHttpClient.Builder()
            .readTimeout(30, TimeUnit.SECONDS)
            .build()
        val request = Request.Builder()
            .url("ws://3.34.169.192:8000/ws/chat/lobby/")
            .build()
        val wsListener = EchoWebSocketListener(this)
        val webSocket = client.newWebSocket(request, wsListener)


        textView39.setOnClickListener {
            webSocket.send("{\"message\": \"hihi\"}")
        }




    }

}

private class EchoWebSocketListener(context: Context): WebSocketListener() {

    private val context = context

    override fun onOpen(webSocket: WebSocket, response: Response) {
        webSocket.send("{\"message\": \"hihi\"}")
//        webSocket.send("What's up ?")
    }

    override fun onMessage(webSocket: WebSocket, text: String) {
        output("Receiving : " + text!!)
        SiiotUtils.makeToast(context, text)
    }

    override fun onMessage(webSocket: WebSocket, bytes: ByteString) {
        output("Receiving bytes : " + bytes!!.hex())
        SiiotUtils.makeToast(context, bytes.toString())
    }

    override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
        webSocket!!.close(NORMAL_CLOSURE_STATUS, null)
        output("Closing : $code / $reason")
    }

    override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
        output("Error : " + t.message)
    }

    companion object {
        private val NORMAL_CLOSURE_STATUS = 1000
    }

    private fun output(txt: String) {
        Log.v("WSS", txt)
    }
}