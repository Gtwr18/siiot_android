package com.mondeique.siiot.data.ForEren

import com.google.gson.JsonObject
import com.mondeique.siiot.data.domain.ChatMsgRootObject
import com.mondeique.siiot.data.domain.ChatRoomId
import com.mondeique.siiot.data.domain.ChatRoomItem
import retrofit2.http.*

interface ChatService {
    @HTTP(method = "POST", path = "/chat/{roomId}/message/", hasBody = true)
    fun send(@Header("Authorization") token : String, @Path("roomId") roomId : Int, @Body message: JsonObject) : retrofit2.Call<Unit>

    @GET("chatroom/")
    fun getChatRooms(@Header("Authorization") token : String) : retrofit2.Call<ArrayList<ChatRoomItem>>

    @HTTP(method = "POST", path = "chatroom/", hasBody = true)
    fun findChatRoomId(@Header("Authorization") token : String, @Body message: JsonObject) : retrofit2.Call<ChatRoomId>

    @GET("chat/{roomId}/deliver/")
    fun getMsgList(@Header("Authorization") token : String, @Path("roomId") roomId : Int,@Query("page") page : Int = 1) : retrofit2.Call<ChatMsgRootObject>
}