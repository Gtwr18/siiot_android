package com.example.siiot_android.Activities.Upload.PresignedLevel

import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.Fragment
import com.example.siiot_android.R
import com.example.siiot_android.Util.CustomView.CustomBottomBtn
import com.example.siiot_android.Util.SiiotUtils
import com.example.siiot_android.Util.Token
import com.example.siiot_android.data.network.HttpCore
import com.google.gson.JsonObject
import retrofit2.Call
import retrofit2.Response

class UploadPresignedCheckLink : Fragment() {
    private var listener: OnLinkValidEvent? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val v = inflater.inflate(R.layout.fragment_upload_presigned_check_link, container, false)

        val linkText = v.findViewById<EditText>(R.id.checkLink)
        val alertMsg = v.findViewById<TextView>(R.id.checkLinkAlert)
        val box = v.findViewById<ConstraintLayout>(R.id.checkLinkBox)
        val submitBtn = v.findViewById<CustomBottomBtn>(R.id.checkLinkSubmitBtn)

        SiiotUtils.hideKeyboardOnClickOutside(box, context!!)

        linkText.addTextChangedListener(object : TextWatcher{
            override fun afterTextChanged(p0: Editable?) {
                alertMsg.visibility = View.GONE
                if(linkText.text.toString() != ""){
                    submitBtn.apply {
                        setColorActionBlue()
                        isClickable = true
                    }
                }else{
                    submitBtn.apply {
                        setColorGray()
                        isClickable = false
                    }
                }
            }
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
            }
            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
            }
        })

        submitBtn.setOnClickListener {
            var data = JsonObject()
            data.addProperty("product_url", linkText.text.toString())
            HttpCore.service.checkUrlValid(Token.token!!, data).enqueue(object : retrofit2.Callback<Unit>{
                override fun onFailure(call: Call<Unit>, t: Throwable) {
                    t.printStackTrace()
                }

                override fun onResponse(call: Call<Unit>, response: Response<Unit>) {
                    if(response.code() == 200){
                        listener!!.onLinkValidEvent(linkText.text.toString())
                    }else if(response.code() == 204){
                        alertMsg.visibility = View.VISIBLE
                    }else{

                    }
                }
            })
        }

        return v
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
            listener = context as OnLinkValidEvent
    }

    override fun onDetach() {
        super.onDetach()
        listener = null
    }
    interface OnLinkValidEvent {
        fun onLinkValidEvent(url: String)
    }
}
