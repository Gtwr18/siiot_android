package com.mondeique.siiot.Activities.Mypage.Wallet

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.gson.JsonObject
import com.mondeique.siiot.R
import com.mondeique.siiot.Util.ListBottomSheetRecyclerView
import com.mondeique.siiot.Util.SiiotUtils
import com.mondeique.siiot.Util.Token
import com.mondeique.siiot.data.domain.BankClass
import com.mondeique.siiot.data.network.HttpCore
import kotlinx.android.synthetic.main.fragment_upload_presigned_register.*
import kotlinx.android.synthetic.main.layout_bottomsheet_bank_picker.view.*
import retrofit2.Call
import retrofit2.Response

class WalletEditBankAccountActivity : AppCompatActivity() {
    private var itemList = arrayListOf<BankClass>()
    private var bankId : Int? = null
    private var bankName : String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_wallet_edit_bank_account)

        SiiotUtils.hideKeyboardOnClickOutside(registerBox, this)

        registerBankPicker.setOnClickListener {
            val dialog =  BottomSheetDialog(this, R.style.AppBottomSheetDialogTheme)
            val view = layoutInflater.inflate(R.layout.layout_bottomsheet_bank_picker, null)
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
                                bankName = itemList[position].bankName
                                registerBankPicker.pickerText.text = itemList[position].bankName
                                registerBankPicker.pickerText.setTextColor(resources.getColor(R.color.gray700))
                                dialog.dismiss()
                            }
                        })
                        view.bottomSheetListRecyclerview.let {
                            it.layoutManager = LinearLayoutManager(this@WalletEditBankAccountActivity, LinearLayoutManager.VERTICAL, false)
                            it.adapter = mAdapter
                        }

                        dialog.setContentView(view)
                        dialog.show()
                    }
                }
            })
        }

        registerBankAccount.let{
            it.addTextChangedListener(object : TextWatcher {
                override fun afterTextChanged(p0: Editable?) {
                    if (bankId != null && registerBankHolder.text.toString() != "" && it.text.toString() != ""){
                        registerNextBtn.setColorActionBlue()
                        registerNextBtn.isClickable = true
                    }else{
                        registerNextBtn.setColorGray()
                        registerNextBtn.isClickable = false
                    }
                }

                override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
                }

                override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
                }
            })
        }

        registerBankHolder.let{
            it.addTextChangedListener(object : TextWatcher{
                override fun afterTextChanged(p0: Editable?) {
                    if (bankId != null && registerBankAccount.text.toString() != "" && it.text.toString() != ""){
                        registerNextBtn.setColorActionBlue()
                        registerNextBtn.isClickable = true
                    }else{
                        registerNextBtn.setColorGray()
                        registerNextBtn.isClickable = false
                    }
                }

                override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
                }

                override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
                }
            })
        }

        registerNextBtn.setOnClickListener {
            var data = JsonObject()
            data.apply {
                addProperty("bank", bankId)
                addProperty("bank_accounts", registerBankAccount.text.toString())
                addProperty("accounts_holder", registerBankHolder.text.toString())
            }
            HttpCore.service.registerSeller(Token.token!!, data).enqueue(object : retrofit2.Callback<Unit>{
                override fun onFailure(call: Call<Unit>, t: Throwable) {
                    t.printStackTrace()
                }

                override fun onResponse(call: Call<Unit>, response: Response<Unit>) {
                    if(response.isSuccessful){
                        SiiotUtils.makeToast(this@WalletEditBankAccountActivity, "성공적으로 변경되었습니다.")
                        SiiotUtils.setResultTrue(this@WalletEditBankAccountActivity){
                            putString("account", "$bankName ${registerBankAccount.text.toString()}")
                        }
                    }else{
                        SiiotUtils.makeToast(this@WalletEditBankAccountActivity, "다시 시도해주세요!")
                    }
                }
            })
        }
    }
}
