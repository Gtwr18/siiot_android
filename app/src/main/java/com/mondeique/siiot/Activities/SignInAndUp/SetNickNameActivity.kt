package com.mondeique.siiot.Activities.SignInAndUp

import android.os.Bundle
import android.text.Editable
import android.text.InputFilter
import android.text.TextWatcher
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.JsonObject
import com.mondeique.siiot.Activities.Main.MainActivity
import com.mondeique.siiot.Util.SiiotUtils
import com.mondeique.siiot.Util.Token
import com.mondeique.siiot.data.domain.NicknameClass
import com.mondeique.siiot.data.network.HttpCore
import kotlinx.android.synthetic.main.activity_set_nick_name.*
import retrofit2.Call
import retrofit2.Response
import java.util.regex.Pattern



class SetNickNameActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(com.mondeique.siiot.R.layout.activity_set_nick_name)

        val nickname = intent.getStringExtra("nickname")
        val onEdit = intent.getBooleanExtra("onEdit", false)
        nickname?.let {
            setNickNameEditText.setText(nickname)
        }

        setNickNameTop.tabCloseBtn.setOnClickListener {
            SiiotUtils.onBackPressed(this)
        }

        setNickNameRandom.setOnClickListener {
            HttpCore.service.randomNickName(Token.token!!).enqueue(object : retrofit2.Callback<NicknameClass>{
                override fun onFailure(call: Call<NicknameClass>, t: Throwable) {
                    t.printStackTrace()
                }

                override fun onResponse(
                    call: Call<NicknameClass>,
                    response: Response<NicknameClass>
                ) {
                    if(response.isSuccessful){
                        val item = response.body()!!.nickname
                        setNickNameEditText.setText(item)
                    }
                }
            })
        }

        val filterKoEnNum = InputFilter { source, start, end, dest, dstart, dend ->
            val ps = Pattern.compile("^[a-zA-Z0-9ㄱ-ㅎ가-힣]+$")

            if (!ps.matcher(source).matches()) {
                ""
            } else null
        }

        val filterLength = InputFilter.LengthFilter(14)


        setNickNameEditText.filters = arrayOf(filterKoEnNum, filterLength)
        setNickNameEditText.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(p0: Editable?) {
                if(setNickNameAlert.visibility == View.VISIBLE){
                    setNickNameAlert.visibility = View.GONE
                }
                if(setNickNameEditText.text.toString().length > 2){
                    setNickNameBottom.setColorActionBlue()
                    setNickNameBottom.isClickable = true
                }else{
                    setNickNameBottom.setColorGray()
                    setNickNameBottom.isClickable = false
                }
            }

            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
            }

            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
            }
        })

        setNickNameBottom.setOnClickListener {
            val data = JsonObject()
            data.addProperty("nickname", setNickNameEditText.text.toString())
            HttpCore.service.setNickName(Token.token!!, data).enqueue(object : retrofit2.Callback<Unit>{
                override fun onFailure(call: Call<Unit>, t: Throwable) {
                    t.printStackTrace()
                    SiiotUtils.makeToast(this@SetNickNameActivity, "닉네임 설정 실패")
                }

                override fun onResponse(call: Call<Unit>, response: Response<Unit>) {
                    if(response.isSuccessful){
                        if(onEdit){
                            SiiotUtils.setResultTrue(this@SetNickNameActivity)
                        }else{
                            SiiotUtils.openActivity(this@SetNickNameActivity, MainActivity::class.java)
                        }
                    }else{
                        setNickNameAlert.visibility = View.VISIBLE
                    }
                }
            })
        }
    }

    fun isNickNameValid(tempNick : String): Boolean {
//        val reg1 = Regex("[0-9|a-z|A-Z|ㄱ-ㅎ|ㅏ-ㅣ|가-힣|\\_]")
        var pattern1 = Pattern.compile("[^a-zA-z0-9ㄱ-ㅎㅏ-ㅣ가-힣\\_]")
        return pattern1.matcher(tempNick).find()
    }
}
