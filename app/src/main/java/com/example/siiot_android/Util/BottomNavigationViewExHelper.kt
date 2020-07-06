package com.example.siiot_android.Util

import android.content.Context
import android.view.MenuItem
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.ittianyu.bottomnavigationviewex.BottomNavigationViewEx

class BottomNavigationViewExHelper(){

    fun setUpBottomNavigationViewEx(bottomNavigationViewEx: BottomNavigationViewEx){
        bottomNavigationViewEx.enableAnimation(false)
        bottomNavigationViewEx.enableShiftingMode(false)
        bottomNavigationViewEx.enableAnimation(false)
        bottomNavigationViewEx.setTextVisibility(false)
    }
    fun enableNavigation(context : Context, bottomNavigationViewEx: BottomNavigationViewEx){
        bottomNavigationViewEx.onNavigationItemSelectedListener = object : BottomNavigationView.OnNavigationItemSelectedListener{
            override fun onNavigationItemSelected(item: MenuItem): Boolean {
                val menu = bottomNavigationViewEx.menu
                when(item.title){
                    "home"->{
//                        if(!menu.getItem(0).isChecked){
//                            menu.getItem(0).setChecked(true)
//                            val intent = Intent(context , MainActivity::class.java)
//                            intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION)
//                            context.startActivity(intent)
//                        }else{
//                            if(context !is MainActivity){
//                                val intent = Intent(context , MainActivity::class.java)
//                                intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION)
//                                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
//                                context.startActivity(intent)
//                            }
//                        }
                    }
                    "follow"->{
                        if(!menu.getItem(1).isChecked){
//                            menu.getItem(1).setChecked(true)
//                            val intent = Intent(context , FollowActivity::class.java)
//                            intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION)
//                            context.startActivity(intent)
                        }
                    }
                    "sell"->{
//                        if(!menu.getItem(2).isChecked){
//                            if(((context as Activity).application as GlobalApplication).tokenController.sellerRegistered!!){
//
//                                val intent = Intent(context , SelectPictureActivity::class.java)
//                                intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION)
//                                context.startActivity(intent)
//                            }else{
//                                val intent = Intent(context , SellerRegisterActivity::class.java)
//                                intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION)
//                                context.startActivity(intent)
//                            }
//                        }
                    }
                    "notification"->{
//                        if(!menu.getItem(3).isChecked){
//                            menu.getItem(3).setChecked(true)
//                            val intent = Intent(context , NotificationActivity::class.java)
//                            intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION)
//                            context.startActivity(intent)
//                        }
                    }
                    "my"->{
//                        if(!menu.getItem(4).isChecked){
//                            menu.getItem(4).setChecked(true)
//                            val intent = Intent(context , MypageActivity::class.java)
//                            intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION)
//                            context.startActivity(intent)
//                        }
                    }
                }
                return false
            }
        }
    }
}