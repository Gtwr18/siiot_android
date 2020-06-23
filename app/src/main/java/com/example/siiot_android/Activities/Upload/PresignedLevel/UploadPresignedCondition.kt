package com.example.siiot_android.Activities.Upload.PresignedLevel

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.Fragment
import com.example.siiot_android.R

class UploadPresignedCondition : Fragment() {
    private var listener: OnConditionSelected? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val v=  inflater.inflate(R.layout.fragment_upload_presigned_condition, container, false)

        v.findViewById<ConstraintLayout>(R.id.presignedCondition1).setOnClickListener {
            listener!!.onConditionSelected(1)
            activity!!.supportFragmentManager.beginTransaction().let{
                it.setCustomAnimations(R.anim.rightin_activity, R.anim.leftout_activity)
                it.replace(R.id.uploadPresignFrame, UploadPresignedSelectMall()).commit()
            }
        }
        v.findViewById<ConstraintLayout>(R.id.presignedCondition2).setOnClickListener {
            listener!!.onConditionSelected(2)
            activity!!.supportFragmentManager.beginTransaction().let{
                it.setCustomAnimations(R.anim.rightin_activity, R.anim.leftout_activity)
                it.replace(R.id.uploadPresignFrame, UploadPresignedSelectMall()).commit()
            }
        }
        v.findViewById<ConstraintLayout>(R.id.presignedCondition3).setOnClickListener {
            listener!!.onConditionSelected(3)
            activity!!.supportFragmentManager.beginTransaction().let{
                it.setCustomAnimations(R.anim.rightin_activity, R.anim.leftout_activity)
                it.replace(R.id.uploadPresignFrame, UploadPresignedSelectMall()).commit()
            }
        }


        return v
    }
    override fun onAttach(context: Context) {
        super.onAttach(context)
            listener = context as OnConditionSelected
    }

    override fun onDetach() {
        super.onDetach()
        listener = null
    }

    interface OnConditionSelected {
        fun onConditionSelected(mCondition : Int)
    }
}
