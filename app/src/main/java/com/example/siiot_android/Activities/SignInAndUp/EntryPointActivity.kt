package com.example.siiot_android.Activities.SignInAndUp

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.siiot_android.Activities.Main.MainActivity
import com.example.siiot_android.R
import com.example.siiot_android.Util.SiiotUtils
import com.example.siiot_android.Util.Token
import kotlinx.android.synthetic.main.activity_entry_point.*

class EntryPointActivity : AppCompatActivity() {
    //exit on double touch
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
        setContentView(R.layout.activity_entry_point)

        if(Token.hasLoggedIn){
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
            Token.getRidOfSiiotToken(this)
            SiiotUtils.openActivity(this, MainActivity::class.java)
        }
    }
}
