package com.example.siiot_android.Activities.Upload.PresignedLevel

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.siiot_android.R
import kotlinx.android.synthetic.main.activity_upload_presign.*

class UploadPresignedActivity : AppCompatActivity(), UploadPresignedCondition.OnConditionSelected,
    UploadPresignedSelectMall.OnSelectMallBtnClick {
    var condition : Int? = null
    var mallId : Int? = null

    override fun onSelectMallBtnClick(mMallId: Int) {
        mallId = mMallId
    }

    override fun onConditionSelected(mCondition: Int) {
        condition = mCondition
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_upload_presign)

        uploadPresignTopTab.tabCloseBtn.setOnClickListener {
            onBackPressed()
        }

        val transaction = supportFragmentManager.beginTransaction()
        transaction.replace(R.id.uploadPresignFrame, UploadPresignedAlertFragment()).commit()
    }
}
