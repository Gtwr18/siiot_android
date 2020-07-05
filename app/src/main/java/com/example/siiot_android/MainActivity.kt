package com.example.siiot_android

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.siiot_android.Activities.Chat.ChatRoomActivity
import com.example.siiot_android.Activities.Upload.PresignedLevel.UploadPresignedActivity
import com.example.siiot_android.Util.SiiotUtils
import kotlinx.android.synthetic.main.activity_main.*

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        textView26.setOnClickListener {
            SiiotUtils.openActivity(this, UploadPresignedActivity::class.java)
        }

        textView37.setOnClickListener {
            SiiotUtils.openActivity(this, ChatRoomActivity::class.java)
        }
    }
}
