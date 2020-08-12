package com.mondeique.siiot.Activities.Mypage.Wallet

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.mondeique.siiot.R
import com.mondeique.siiot.Util.MarginItemDecoration
import com.mondeique.siiot.Util.SiiotUtils
import com.mondeique.siiot.Util.Token
import com.mondeique.siiot.data.domain.WalletItemClass
import com.mondeique.siiot.data.domain.WalletSimpleAccount
import com.mondeique.siiot.data.network.HttpCore
import kotlinx.android.synthetic.main.activity_wallet.*
import retrofit2.Call
import retrofit2.Response

class WalletActivity : AppCompatActivity() {
    var itemList = arrayListOf<WalletItemClass>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_wallet)

        walletTop.tabBackBtn.setOnClickListener {
            SiiotUtils.onBackPressed(this)
        }

        HttpCore.service.getWalletItems(Token.token!!).enqueue(object : retrofit2.Callback<ArrayList<WalletItemClass>>{
            override fun onFailure(call: Call<ArrayList<WalletItemClass>>, t: Throwable) {
                t.printStackTrace()
            }

            override fun onResponse(
                call: Call<ArrayList<WalletItemClass>>,
                response: Response<ArrayList<WalletItemClass>>
            ) {
                if(response.isSuccessful){
                    itemList = response.body()!!
                    var mAdapter = WalletRecyclerViewAdapter(itemList)
//                    mAdapter.setOnWalletItemClickListener(object : WalletRecyclerViewAdapter.OnWalletItemClick{
//                        override fun onWalletItemClick(position: Int) {
//                            SiiotUtils.openActivity(this@WalletActivity, DealSaleItemDetailActivity::class.java){
//                                putInt("tradeId", itemList[position].)
//                            }
//                        }
//                    })
                    walletRecyclerView.apply{
                        adapter = mAdapter
                        layoutManager = LinearLayoutManager(this@WalletActivity, LinearLayoutManager.VERTICAL, false)
                        addItemDecoration(MarginItemDecoration(resources.displayMetrics.density))
                    }
                }
            }
        })

        HttpCore.service.getWalletSimpleAccount(Token.token!!).enqueue(object : retrofit2.Callback<WalletSimpleAccount>{
            override fun onFailure(call: Call<WalletSimpleAccount>, t: Throwable) {
                t.printStackTrace()
            }

            override fun onResponse(
                call: Call<WalletSimpleAccount>,
                response: Response<WalletSimpleAccount>
            ) {
                if(response.isSuccessful){
                    walletBankAccount.text = response.body()!!.accounts
                    walletBankAccountEditBtn.setOnClickListener {
                        SiiotUtils.showSelectBottomSheetDialog(this@WalletActivity, "계좌를 수정할까요?", "정산 받을 계좌를 수정할까요?\n현재 계좌 : ${response.body()!!.accounts}", "닫기", "수정하기", object : SiiotUtils.SelectBottomSheetDialogOnClickYes{
                            override fun onClickYes(dialog: BottomSheetDialog) {
                                SiiotUtils.openActivityForResult(this@WalletActivity, WalletEditBankAccountActivity::class.java, 2020){
                                    putInt("id", response.body()!!.id)
                                }
                                dialog.dismiss()
                            }
                        })
                    }
                }
            }
        })
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if(resultCode == Activity.RESULT_OK){
            data!!.getStringExtra("account")?.let {
                walletBankAccount.text = it
            }
        }
    }
}
