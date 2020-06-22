package com.example.siiot_android.Activities.SignInAndUp

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.siiot_android.MainActivity
import com.example.siiot_android.R
import com.example.siiot_android.Util.SiiotUtils
import kotlinx.android.synthetic.main.activity_entry_point.*

class EntryPointActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_entry_point)

        val valid = intent.getBooleanExtra("valid", false)
        if( valid){
            entryPointGoBtn.apply {
                text = "내 계정으로 시작하기"
                setOnClickListener {
                    SiiotUtils.openActivity(this@EntryPointActivity, LoginActivity::class.java)
                }
            }
        }else{
            entryPointGoBtn.apply {
                setOnClickListener {
                    SiiotUtils.openActivity(this@EntryPointActivity, PhoneConfirmActivity::class.java)
                }
            }
        }

        entryPointVisitor.setOnClickListener {
            SiiotUtils.openActivity(this, MainActivity::class.java)
        }
    }
}
