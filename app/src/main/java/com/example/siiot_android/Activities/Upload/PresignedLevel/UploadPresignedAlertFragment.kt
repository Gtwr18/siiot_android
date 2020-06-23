package com.example.siiot_android.Activities.Upload.PresignedLevel

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.siiot_android.R
import com.example.siiot_android.Util.CustomView.CustomBottomBtn

class UploadPresignedAlertFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val v = inflater.inflate(R.layout.fragment_upload_presigned_alert, container, false)
        val nextBtn = v.findViewById<CustomBottomBtn>(R.id.uploadEntryBottom)
        nextBtn.setOnClickListener {
            activity!!.supportFragmentManager.beginTransaction().let {
                it.setCustomAnimations(R.anim.rightin_activity, R.anim.leftout_activity)
                it.replace(R.id.uploadPresignFrame, UploadPresignedCondition()).commit()
            }
        }
        return v
    }
}
