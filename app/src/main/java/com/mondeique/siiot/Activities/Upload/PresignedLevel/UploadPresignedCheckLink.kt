package com.mondeique.siiot.Activities.Upload.PresignedLevel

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
import com.google.gson.JsonObject
import com.mondeique.siiot.R
import com.mondeique.siiot.Util.CustomView.CustomBottomBtn
import com.mondeique.siiot.Util.SiiotUtils
import com.mondeique.siiot.data.network.HttpCore
import retrofit2.Call
import retrofit2.Response

class UploadPresignedCheckLink : Fragment() {
    private var listener: OnLinkValidEvent? = null
    private var showLoadingPageListener : ShowLoadingPage? = null
    private var hideLoadingPageListener : HideLoadingPage? = null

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
            it.isClickable = false
            showLoadingPageListener!!.showLoadingPage()
            var data = JsonObject()
            var productUrl = linkText.text.toString()
            productUrl = productUrl.replace(" ","")
            data.addProperty("product_url", productUrl)
            HttpCore.service.checkUrlValid(data).enqueue(object : retrofit2.Callback<Unit>{
                override fun onFailure(call: Call<Unit>, t: Throwable) {
                    t.printStackTrace()
                    it.isClickable = true
                }

                override fun onResponse(call: Call<Unit>, response: Response<Unit>) {
                    if(response.code() == 200){
                        listener!!.onLinkValidEvent(linkText.text.toString(), it)
                    }else if(response.code() == 204){
                        alertMsg.visibility = View.VISIBLE
                        hideLoadingPageListener!!.hideLoadingPage()
                        it.isClickable = true
                    }else{
                        alertMsg.visibility = View.VISIBLE
                        hideLoadingPageListener!!.hideLoadingPage()
                        it.isClickable = true
                    }
                }
            })
        }

        return v
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
            listener = context as OnLinkValidEvent
        showLoadingPageListener = context as ShowLoadingPage
        hideLoadingPageListener = context as HideLoadingPage
    }

    override fun onDetach() {
        super.onDetach()
        listener = null
        showLoadingPageListener = null
        hideLoadingPageListener = null
    }
    interface OnLinkValidEvent {
        fun onLinkValidEvent(url: String, btn : View)
    }
    interface HideLoadingPage{
        fun hideLoadingPage()
    }
    interface ShowLoadingPage{
        fun showLoadingPage()
    }
}
