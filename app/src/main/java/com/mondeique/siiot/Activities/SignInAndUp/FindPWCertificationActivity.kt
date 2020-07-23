package com.mondeique.siiot.Activities.SignInAndUp

import android.graphics.Point
import android.os.Bundle
import android.os.CountDownTimer
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.JsonObject
import com.mondeique.siiot.R
import com.mondeique.siiot.Util.SiiotUtils
import com.mondeique.siiot.data.domain.ConfirmSMSClass
import com.mondeique.siiot.data.network.HttpCore
import kotlinx.android.synthetic.main.activity_smscertification.*
import retrofit2.Call
import retrofit2.Response

class FindPWCertificationActivity : AppCompatActivity() {
    private var okToSubmit = arrayListOf<Boolean>(false, false, false, false)
    private val RESEND_SUCCESS = 200
    private val NO_TEMPKEY = 400
    private val INVALID_TEMPKEY = 404
    private val CONFIRM_SUCCESS = 200
    private val CONFIRM_FAILED = 404
    private val ALREADY_CONFIRMED =400
    var timer : CountDownTimer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_smscertification)
        val tempKey = intent.getStringExtra("tempKey")
        val phone = intent.getStringExtra("phone")



        setDigitBox()
        SiiotUtils.hideKeyboardOnClickOutside(certificationBox, this)
        certificationTopTab.tabCloseBtn.setOnClickListener {
            SiiotUtils.backToActivity(this, LoginActivity::class.java)
        }



        //timer
        timer = object : CountDownTimer(60000,1000) {
            override fun onFinish() {
                certificationResendBtn.apply {
                    text = "코드 재전송"
                    isClickable = true
                    setTextColor(resources.getColor(R.color.actionBlue))
                }
                SiiotUtils.makeToast(this@FindPWCertificationActivity, "시간이 만료되었습니다. 인증 번호를 재요청 해주세요.")
            }

            override fun onTick(p0: Long) {
                var countLeft = p0 / 1000
                certificationResendBtn.text = "코드 재전송 ${countLeft%60}s"
            }
        }
        timer?.start()

        certificationResendBtn.setOnClickListener {
            //전송
            val data = JsonObject()
            data.addProperty("temp_key", tempKey!!)
            HttpCore.service.resendSMS(data).enqueue(object : retrofit2.Callback<Unit>{
                override fun onFailure(call: Call<Unit>, t: Throwable) {
                    t.printStackTrace()
                }

                override fun onResponse(call: Call<Unit>, response: Response<Unit>) {
                    when(response.code()){
                        RESEND_SUCCESS -> {
                            certificationResendBtn.apply {
                                setTextColor(resources.getColor(R.color.gray300))
                                isClickable = false
                            }
                            timer?.start()
                        }
                        NO_TEMPKEY -> {
                            SiiotUtils.makeToast(this@FindPWCertificationActivity, "처음부터 다시 시도해주세요")
                            SiiotUtils.onBackPressed(this@FindPWCertificationActivity)
                        }
                        INVALID_TEMPKEY -> {
                            SiiotUtils.makeToast(this@FindPWCertificationActivity, "처음부터 다시 시도해주세요")
                            SiiotUtils.onBackPressed(this@FindPWCertificationActivity)
                        }
                        else ->{

                        }
                    }
                }
            })
        }

        certificationSubmit.setOnClickListener {
            if(!okToSubmit.contains(false)){
                val data = JsonObject()
                data.addProperty("phone", phone!!)
                val key = certificationNum1.text.toString() + certificationNum2.text.toString() + certificationNum3.text.toString() + certificationNum4.text.toString()
                data.addProperty("key", key!!)
                HttpCore.service.confirmSMS(data).enqueue(object : retrofit2.Callback<ConfirmSMSClass>{
                    override fun onFailure(call: Call<ConfirmSMSClass>, t: Throwable) {
                        t.printStackTrace()
                    }

                    override fun onResponse(
                        call: Call<ConfirmSMSClass>,
                        response: Response<ConfirmSMSClass>
                    ) {
                        when(response.code()){
                            CONFIRM_SUCCESS -> {
                                SiiotUtils.openActivity(this@FindPWCertificationActivity, ResetPWActivity::class.java){
                                    putString("phone", phone)
                                    putString("tempKey", tempKey)
                                }
                            }
                            ALREADY_CONFIRMED -> {
                                SiiotUtils.openActivity(this@FindPWCertificationActivity, ResetPWActivity::class.java){
                                    putString("phone", phone)
                                    putString("tempKey", tempKey)
                                }
                            }
                            CONFIRM_FAILED -> {
                                certificationNum1.requestFocus()
                                certificationBox.requestFocus()
                                certificationAlert.visibility = View.VISIBLE
                            }
                            else -> {
                                SiiotUtils.makeToast(this@FindPWCertificationActivity, "처음부터 다시 시도해주세요")
                                SiiotUtils.onBackPressed(this@FindPWCertificationActivity)
                            }
                        }
                    }
                })
            }
        }
    }
    fun setDigitBox(){
        val digits = arrayListOf<EditText>(certificationNum1, certificationNum2, certificationNum3, certificationNum4)
        val size = Point()
        windowManager.defaultDisplay.getSize(size)
        for(i in 0 until digits.size){
            digits[i].let {
                val layoutParams = it.layoutParams
                layoutParams.height = size.x /4
                it.layoutParams = layoutParams

                it.setOnFocusChangeListener { _, hasFocus ->
                    if(hasFocus){
                        certificationAlert.visibility = View.GONE
                        for(j in i until digits.size){
                            okToSubmit[j] = false
                            digits[j].setText("")
                            certificationSubmit.let{
                                it.setColorGray()
                                it.isClickable = false
                            }
                        }
                    }
                }
                it.addTextChangedListener(GenericTextWatcher(it))
            }
        }
    }
    inner class GenericTextWatcher(view : View) : TextWatcher {
        private val v = view
        override fun afterTextChanged(p0: Editable?) {
            val text = p0.toString()
            when (v.id) {
                R.id.certificationNum1 -> {
                    if (text.length == 1){
                        okToSubmit[0]=true
                        certificationNum2.requestFocus()
                    }
                }
                R.id.certificationNum2 -> {
                    if (text.length == 1){
                        okToSubmit[1]=true
                        certificationNum3.requestFocus()
                    }
                }
                R.id.certificationNum3 -> {
                    if (text.length == 1){
                        okToSubmit[2] = true
                        certificationNum4.requestFocus()
                    }
                }
                R.id.certificationNum4 -> {
                    if(text.length == 1){
                        okToSubmit[3] = true
                        if(!okToSubmit.contains(false)){
                            certificationSubmit.let{
                                it.setColorActionBlue()
                                it.isClickable = true
                            }
                        }
                    }else{
                        okToSubmit[3] = false
                        certificationSubmit.let{
                            it.setColorGray()
                            it.isClickable = false
                        }
                    }
                }
            }
        }

        override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
        }

        override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
        }
    }

    override fun onPause() {
        timer?.cancel()
        super.onPause()
    }
}