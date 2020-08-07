package com.mondeique.siiot.Activities.Mypage.Deal.Purchased

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentStatePagerAdapter
import androidx.viewpager.widget.PagerAdapter

class PurchasedPageAdapter (fm : FragmentManager, sellerId : Int) : FragmentStatePagerAdapter(fm){
    val itemList = arrayListOf<String>("구매중", "구매 확정")
    val tempId = sellerId
    override fun getItemPosition(`object`: Any): Int {
        return PagerAdapter.POSITION_NONE
    }

    override fun getItem(position: Int): Fragment {
        when(position){
            0 -> {
                return PurchasedPageOnProcessFragment.newInstance(
                    tempId
                )
            }
            else ->{
                return PurchasedPageCompletedFragment.newInstance(
                    tempId
                )
            }
        }
    }

    override fun getCount(): Int {
        return itemList.size
    }

    override fun getPageTitle(position: Int): CharSequence? {
        return itemList[position]
    }
}