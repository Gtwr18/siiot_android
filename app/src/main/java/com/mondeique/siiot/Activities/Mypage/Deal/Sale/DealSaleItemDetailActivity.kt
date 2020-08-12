package com.mondeique.siiot.Activities.Mypage.Deal.Sale

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.mondeique.siiot.Activities.CommonPage.WaybillActivity
import com.mondeique.siiot.Activities.Mypage.Deal.DealCancelActivity
import com.mondeique.siiot.Activities.Mypage.Deal.DealRejectActivity
import com.mondeique.siiot.R
import com.mondeique.siiot.Util.SiiotUtils
import com.mondeique.siiot.Util.Token
import com.mondeique.siiot.data.domain.DealItemDetailClass
import com.mondeique.siiot.data.network.HttpCore
import kotlinx.android.synthetic.main.activity_deal_purchased_item_detail.dealItemBottomBtn
import kotlinx.android.synthetic.main.activity_deal_purchased_item_detail.dealItemDetailTop
import kotlinx.android.synthetic.main.activity_deal_sale_item_detail.*
import kotlinx.android.synthetic.main.layout_deal_item_detail_middle.*
import retrofit2.Call
import retrofit2.Response

class DealSaleItemDetailActivity : AppCompatActivity() {
    var isChanged = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_deal_sale_item_detail)

        dealItemDetailTop.tabBackBtn.setOnClickListener {
            SiiotUtils.onBackPressed(this)
        }

        val tradeId = intent.getIntExtra("tradeId", -1)

        Token.token?.let {
            HttpCore.service.getSellerDetail(Token.token!!, tradeId).enqueue(object : retrofit2.Callback<DealItemDetailClass>{
                override fun onFailure(call: Call<DealItemDetailClass>, t: Throwable) {
                    t.printStackTrace()
                }

                override fun onResponse(
                    call: Call<DealItemDetailClass>,
                    response: Response<DealItemDetailClass>
                ) {
                    if(response.isSuccessful){
                        val tempData = response.body()!!
                        Glide.with(this@DealSaleItemDetailActivity)
                            .load(tempData.products[0].thumbnailImageUrl)
                            .into(dealItemImg)
                        dealItemDate.text = tempData.products[0].createdAt
                        dealItemName.text = tempData.products[0].name
                        dealItemPrice.text = SiiotUtils.changePriceFormat(tempData.products[0].price)
                        if(!tempData.cancelBtnActive){
                            dealItemCancelBtn.visibility = View.GONE
                        }else{
                            dealItemCancelBtn.visibility = View.VISIBLE
                        }
                        dealItemCancelBtn.setOnClickListener {
                            SiiotUtils.showSelectBottomSheetDialog(this@DealSaleItemDetailActivity, "거래 취소", "거래를 취소하시겠어요?","닫기", "취소하기",  object : SiiotUtils.SelectBottomSheetDialogOnClickYes{
                                override fun onClickYes(dialog: BottomSheetDialog) {
                                    SiiotUtils.openActivityForResult(this@DealSaleItemDetailActivity, DealCancelActivity::class.java, 1997){
                                        putInt("tradeId", tempData.tradeId)
                                    }
                                    dialog.dismiss()
                                }
                            })
                        }
                        Glide.with(this@DealSaleItemDetailActivity)
                            .load(tempData.otherParty.profileImg)
                            .into(dealItemOtherPartyImg)
                        dealItemOtherPartyName.text = tempData.otherParty.name

                        dealItemCreditInfo.setOnClickListener {
                            if(dealItemCreditInfoBox.visibility == View.GONE){
                                dealItemCreditInfoBox.visibility = View.VISIBLE
                            }else{
                                dealItemCreditInfoBox.visibility = View.GONE
                            }
                        }

                        dealItemProductPrice.text = SiiotUtils.changePriceFormat(tempData.paymentInfo.totalProductPrice)
                        dealItemDeliveryPrice.text = SiiotUtils.changePriceFormat(tempData.paymentInfo.deliveryCharge)
                        dealItemTotalPrice.text = SiiotUtils.changePriceFormat(tempData.paymentInfo.totalPrice)

                        dealItemPaidTime.setOnClickListener {
                            if(dealItemPaidTimeBox.visibility == View.GONE){
                                dealItemPaidTimeBox.visibility = View.VISIBLE
                            }else{
                                dealItemPaidTimeBox.visibility = View.GONE
                            }
                        }

                        dealItemCreatedAt.text = tempData.paymentTime.createdAt
                        tempData.paymentTime.canceledAt?.let {
                            textView37.visibility = View.VISIBLE
                            dealItemCanceledAt.visibility = View.VISIBLE
                            dealItemCanceledAt.text = tempData.paymentTime.canceledAt
                        }

                        dealItemAddressInfo.setOnClickListener {
                            if(dealItemAddressInfoBox.visibility == View.GONE){
                                dealItemAddressInfoBox.visibility = View.VISIBLE
                            }else{
                                dealItemAddressInfoBox.visibility = View.GONE
                            }
                        }

                        dealItemDeliveryName.text = tempData.address.name
                        dealItemDeliveryAddress.text = tempData.address.address

                        dealItemWaybill.setOnClickListener {
                            if(dealItemWayBillBox.visibility == View.GONE){
                                dealItemWayBillBox.visibility = View.VISIBLE
                            }else{
                                dealItemWayBillBox.visibility = View.GONE
                            }
                        }
                        dealItemWaybillEdit.setOnClickListener {
                            SiiotUtils.openActivityForResult(this@DealSaleItemDetailActivity, WaybillActivity::class.java, 1919)
                        }
                        tempData.waybill?.let {
                            dealItemWaybill.visibility = View.VISIBLE
                            dealItemWayBillBox.visibility = View.VISIBLE
                            dealItemWaybillCourier.text = tempData.waybill.code
                            dealItemWaybillNumber.text = tempData.waybill.number
                        }

                        when(tempData.status){
                            1->{
                                dealItemBottomBtn.visibility = View.GONE
                                dealItemBottomBtn2.visibility = View.VISIBLE
                                dealItemProductNotReady.setOnClickListener {
                                    SiiotUtils.showSelectBottomSheetDialog(this@DealSaleItemDetailActivity, "판매 거절", "현재 상품을 판매 할 수 없나요?\n상품 판매를 거절할까요?","닫기", "거절하기",  object :
                                        SiiotUtils.SelectBottomSheetDialogOnClickYes {
                                        override fun onClickYes(dialog: BottomSheetDialog) {
                                            SiiotUtils.openActivityForResult(this@DealSaleItemDetailActivity, DealRejectActivity::class.java, 1997){
                                                putInt("tradeId", tempData.tradeId)
                                            }
                                            dialog.dismiss()
                                        }
                                    })
                                }
                                dealItemProductOnReady.setOnClickListener {
                                    HttpCore.service.approveDeal(Token.token!!, tempData.tradeId, true).enqueue(object : retrofit2.Callback<Unit>{
                                        override fun onFailure(call: Call<Unit>, t: Throwable) {
                                            t.printStackTrace()
                                            SiiotUtils.makeToast(this@DealSaleItemDetailActivity, "잠시 후 다시 시도해주세요")
                                        }

                                        override fun onResponse(
                                            call: Call<Unit>,
                                            response: Response<Unit>
                                        ) {
                                            if(response.isSuccessful){
                                                SiiotUtils.setResultTrue(this@DealSaleItemDetailActivity)
                                                SiiotUtils.makeToast(this@DealSaleItemDetailActivity, "판매 승인되었습니다")
                                            }else{

                                                SiiotUtils.makeToast(this@DealSaleItemDetailActivity, "잘못된 요청입니다.")
                                            }
                                        }
                                    })
                                }
                            }
                            2 -> {
                                dealItemBottomBtn.visibility = View.VISIBLE
                                dealItemBottomBtn2.visibility = View.GONE
                                dealItemBottomBtn.setOnClickListener {
                                    //운송장 입력
                                }
                            }
                            3->{
                                dealItemBottomBtn.apply {
                                    setColorGray()
                                    changeText("구매확정 대기중")
                                    isClickable = false
                                    visibility = View.VISIBLE
                                }
                                dealItemBottomBtn2.visibility = View.GONE
                            }
                            4 -> {
                                dealItemBottomBtn.apply {
                                    setColorGray()
                                    changeText("구매확정 대기중")
                                    isClickable = false
                                    visibility = View.VISIBLE
                                }
                                dealItemBottomBtn2.visibility = View.GONE
                            }
                            5 -> {
                                dealItemBottomBtn.apply {
                                    setColorGray()
                                    isClickable = false
                                    changeText("완료된 거래입니다.")
                                    visibility = View.VISIBLE
                                }
                                dealItemBottomBtn2.visibility = View.GONE
                            }
                            -1, -2, -3 ->{
                                dealItemBottomBtn.apply {
                                    setColorGray()
                                    isClickable = false
                                    changeText("취소된 거래입니다.")
                                    visibility = View.VISIBLE
                                }
                                dealItemBottomBtn2.visibility = View.GONE
                            }

                        }
                    }
                }
            })
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if(requestCode == 1997){
            if(resultCode == Activity.RESULT_OK){
                SiiotUtils.setResultTrue(this)
            }
        }
    }
}
