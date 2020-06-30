package com.example.siiot_android.Activities.Upload.PresignedLevel

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.siiot_android.R
import com.example.siiot_android.Util.CustomView.CustomBottomBtn
import com.example.siiot_android.Util.CustomView.CustomPickerBtn
import com.example.siiot_android.Util.ListBottomSheetRecyclerView
import com.example.siiot_android.Util.SiiotUtils
import com.example.siiot_android.Util.Token
import com.example.siiot_android.data.domain.BankClass
import com.example.siiot_android.data.network.HttpCore
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.gson.JsonObject
import kotlinx.android.synthetic.main.layout_bottomsheet_bank_picker.view.*
import retrofit2.Call
import retrofit2.Response

class UploadPresignedRegister : Fragment() {
    private var listener: OnRegisteredSuccess? = null
    private var itemList = arrayListOf<BankClass>()
    private var bankId : Int? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val v = inflater.inflate(R.layout.fragment_upload_presigned_register, container, false)

        val bankPicker = v.findViewById<CustomPickerBtn>(R.id.registerBankPicker)
        val bankAccount = v.findViewById<EditText>(R.id.registerBankAccount)
        val submitBtn = v.findViewById<CustomBottomBtn>(R.id.registerNextBtn)
        val bankHolder = v.findViewById<EditText>(R.id.registerBankAccount)
        val box = v.findViewById<ConstraintLayout>(R.id.registerBox)
        SiiotUtils.hideKeyboardOnClickOutside(box, context!!)


        bankPicker.setOnClickListener {
            val dialog =  BottomSheetDialog(context!!, R.style.AppBottomSheetDialogTheme)
            val view = (context as Activity).layoutInflater.inflate(R.layout.layout_bottomsheet_bank_picker, null)
            view.bottomSheetListTitle.text = "은행을 선택해주세요"

            HttpCore.service.getBankList(Token.token!!).enqueue(object : retrofit2.Callback<ArrayList<BankClass>>{
                override fun onFailure(call: Call<ArrayList<BankClass>>, t: Throwable) {
                    t.printStackTrace()
                }

                override fun onResponse(
                    call: Call<ArrayList<BankClass>>,
                    response: Response<ArrayList<BankClass>>
                ) {
                    if(response.isSuccessful){
                        itemList = response.body()!!
                        val mAdapter = ListBottomSheetRecyclerView(itemList)
                        mAdapter.setOnBankClick(object : ListBottomSheetRecyclerView.OnBankClick{
                            override fun onBankClick(position: Int) {
                                bankId = itemList[position].id
                                bankPicker.pickerText.text = itemList[position].bankName
                                bankPicker.pickerText.setTextColor(resources.getColor(R.color.gray700))
                                dialog.dismiss()
                            }
                        })
                        view.bottomSheetListRecyclerview.let {
                            it.layoutManager = LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)
                            it.adapter = mAdapter
                        }

                        dialog.setContentView(view)
                        dialog.show()
                    }
                }
            })
        }

        bankAccount.let{
            it.addTextChangedListener(object : TextWatcher{
                override fun afterTextChanged(p0: Editable?) {
                    if (bankId != null && bankHolder.text.toString() != "" && it.text.toString() != ""){
                        submitBtn.setColorActionBlue()
                        submitBtn.isClickable = true
                    }else{
                        submitBtn.setColorGray()
                        submitBtn.isClickable = false
                    }
                }

                override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
                }

                override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
                }
            })
        }

        bankHolder.let{
            it.addTextChangedListener(object : TextWatcher{
                override fun afterTextChanged(p0: Editable?) {
                    if (bankId != null && bankAccount.text.toString() != "" && it.text.toString() != ""){
                        submitBtn.setColorActionBlue()
                        submitBtn.isClickable = true
                    }else{
                        submitBtn.setColorGray()
                        submitBtn.isClickable = false
                    }
                }

                override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
                }

                override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
                }
            })
        }

        submitBtn.setOnClickListener {
            var data = JsonObject()
            data.apply {
                addProperty("bank", bankId)
                addProperty("bank_accounts", bankAccount.text.toString())
                addProperty("accounts_holder", bankHolder.text.toString())
            }
            HttpCore.service.registerSeller(Token.token!!, data).enqueue(object : retrofit2.Callback<Unit>{
                override fun onFailure(call: Call<Unit>, t: Throwable) {
                    t.printStackTrace()
                }

                override fun onResponse(call: Call<Unit>, response: Response<Unit>) {
                    if(response.isSuccessful){
                        Token.sellerRegistered = true
                        listener!!.onRegisteredSuccess()
                    }else{
                        SiiotUtils.makeToast(context!!, "다시 시도해주세요!")
                    }
                }
            })
        }

        return v
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is OnRegisteredSuccess) {
            listener = context
        } else {
            throw RuntimeException(context.toString() + " must implement OnFragmentInteractionListener")
        }
    }

    override fun onDetach() {
        super.onDetach()
        listener = null
    }
    interface OnRegisteredSuccess {
        fun onRegisteredSuccess()
    }
}
