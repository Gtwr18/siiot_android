package com.mondeique.siiot.Activities.Chat

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.mondeique.siiot.R
import com.mondeique.siiot.Util.BottomNavigationViewExHelper
import kotlinx.android.synthetic.main.bottom_navigation_view.*

class ChatActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat)

        val bottomNavigationViewExHelper = BottomNavigationViewExHelper()
        bottomNavigationViewExHelper.setUpBottomNavigationViewEx(bottomNavigationView)
        bottomNavigationViewExHelper.enableNavigation(this,bottomNavigationView)
        val menuItem = bottomNavigationView.menu.getItem(3)
        menuItem.setChecked(true)


        
    }
}
