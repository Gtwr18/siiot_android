package com.mondeique.siiot.Util

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.view.MenuItem
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.ittianyu.bottomnavigationviewex.BottomNavigationViewEx
import com.mondeique.siiot.Activities.Chat.ChatActivity
import com.mondeique.siiot.Activities.Favorite.FavoriteActivity
import com.mondeique.siiot.Activities.Main.MainActivity
import com.mondeique.siiot.Activities.Mypage.MypageActivity
import com.mondeique.siiot.Activities.Upload.PresignedLevel.UploadPresignedActivity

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
                        if(!menu.getItem(0).isChecked){
                            menu.getItem(0).setChecked(true)
                            val intent = Intent(context , MainActivity::class.java)
                            intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION)
                            context.startActivity(intent)
                        }else{
                            if(context !is MainActivity){
                                val intent = Intent(context , MainActivity::class.java)
                                intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION)
                                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                                context.startActivity(intent)
                            }
                        }
                    }
                    "like"->{
                        if(!menu.getItem(1).isChecked){
                            if(!Token.LoggedIn){
                                SiiotUtils.youNeedToSign(context as Activity)
                            }else{
                                menu.getItem(1).setChecked(true)
                                val intent = Intent(context , FavoriteActivity::class.java)
                                intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION)
                                context.startActivity(intent)
                            }

                        }
                    }
                    "sell"->{
                        if(!menu.getItem(2).isChecked){
                            if(!Token.LoggedIn){
                                SiiotUtils.youNeedToSign(context as Activity)
                            }else{
                                SiiotUtils.openActivity((context as Activity), UploadPresignedActivity::class.java)
                            }
                        }
                    }
                    "message"->{
                        if(!menu.getItem(3).isChecked){
                            if(!Token.LoggedIn){
                                SiiotUtils.youNeedToSign(context as Activity)
                            }else{
                                menu.getItem(3).setChecked(true)
                                val intent = Intent(context , ChatActivity::class.java)
                                intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION)
                                context.startActivity(intent)
                            }
                        }
                    }
                    "my"->{
                        if(!menu.getItem(4).isChecked){
                            menu.getItem(4).setChecked(true)
                            val intent = Intent(context , MypageActivity::class.java)
                            intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION)
                            context.startActivity(intent)
                        }
                    }
                }
                return false
            }
        }
    }
}