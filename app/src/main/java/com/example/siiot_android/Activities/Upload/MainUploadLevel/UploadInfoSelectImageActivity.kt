package com.example.siiot_android.Activities.Upload.MainUploadLevel

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.MediaStore
import android.text.TextUtils
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.siiot_android.R
import com.example.siiot_android.Util.FourRowRecyclerViewItemDecoration
import com.example.siiot_android.Util.SelectPictureRecyclerViewAdapter
import com.example.siiot_android.Util.SiiotUtils
import com.gun0912.tedpermission.PermissionListener
import com.gun0912.tedpermission.TedPermission
import kotlinx.android.synthetic.main.activity_upload_info_select_image.*

class UploadInfoSelectImageActivity : AppCompatActivity() {
    private val RANGE = 50
    var mAbsolutePath = arrayListOf<String>()
    var mFilesMarginF = arrayListOf<Float>()
    var mOffset = 0
    var onLoad:Boolean = false
    var yDelta:Float? = null
//    var onFocus = arrayListOf<Int>(0)
    var selectedFiles = arrayListOf<String>()
    var mData = arrayListOf<String>()
    var floatPosition = arrayListOf<Float>()



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_upload_info_select_image)

//        ImagePicker.create(this)
//            .start()

        tedPermission()

        uploadSelectImgTopTab.setNavigationOnClickListener {
            SiiotUtils.onBackPressed(this)
        }

    }
    fun fetchMedia(){
        getImageFromGallery()
        if (mAbsolutePath.size > 0) {
            getRangePets()
//            Glide.with(this@UploadInfoSelectImageActivity)
//                .load(mData.get(0))
////                .override(resources.displayMetrics.widthPixels, resources.displayMetrics.heightPixels)
////                .centerCrop()
//                .into(selectPreview)
            var mAdapter = SelectPictureRecyclerViewAdapter(mData, selectedFiles)
            mAdapter.setOnClickListener(object : SelectPictureRecyclerViewAdapter.OnClickListener{
                override fun onClickListener(v: View, pos: Int) {
                    if(selectedFiles.contains(mData[pos])){
                        selectedFiles.remove(mData[pos])
                    }else{
                        if(selectedFiles.size<8){
                            selectedFiles.add(mData[pos])
                        }else{
                            Toast.makeText(this@UploadInfoSelectImageActivity,"사진은 최대 8장 입니다.", Toast.LENGTH_LONG).show()
                        }
                    }
                    mAdapter.notifyDataSetChanged()
                }
            })
            uploadSelectRecyclerView.adapter = mAdapter
            uploadSelectRecyclerView.layoutManager = GridLayoutManager(this@UploadInfoSelectImageActivity, 4, RecyclerView.VERTICAL,false)
            uploadSelectRecyclerView.addItemDecoration(FourRowRecyclerViewItemDecoration(resources.displayMetrics.density))
        }
    }

    @SuppressLint("Recycle")
    private fun getImageFromGallery() {
        val sortOrderDESC = MediaStore.Images.Media._ID + " COLLATE LOCALIZED DESC"
        val imageProjection = arrayOf(MediaStore.Images.Media._ID, MediaStore.Images.Media.DATA)
        val imageCursor = contentResolver.query(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI, imageProjection, null, null, sortOrderDESC
        )
        val columnIndex = imageCursor!!.getColumnIndexOrThrow(MediaStore.MediaColumns.DATA)
        while (imageCursor.moveToNext())
        {
            var absolutePathOfImage = imageCursor.getString(columnIndex)

            if (!TextUtils.isEmpty(absolutePathOfImage))
            {
                mAbsolutePath.add(absolutePathOfImage)
            }
        }
    }
    private fun getRangePets(){
        if (mOffset < mAbsolutePath.size) {
            if (mOffset + RANGE < mAbsolutePath.size) {
                for(i in 0 until RANGE){
                    mFilesMarginF.add(0F)
                    mData.add(mAbsolutePath[mOffset + i])
                }
                mOffset = mData.size
            } else if (mOffset + RANGE >= mAbsolutePath.size) {
                for(i in 0 until mAbsolutePath.size - mOffset){
                    mFilesMarginF.add(0F)
                    mData.add(mAbsolutePath[i + mOffset])
                }
                mOffset = mData.size
            } else {
            }
        } else {
        }
    }
    private fun tedPermission(){
        TedPermission.with(this)
            .setPermissionListener(object : PermissionListener {
                override fun onPermissionGranted() {
                    uploadSelectRecyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener(){
                        override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                            if(!onLoad){
                                onLoad = true
                                if(!recyclerView.canScrollVertically(1)){
                                    if(mData.size<mAbsolutePath.size){
                                        getRangePets()
                                        uploadSelectRecyclerView.adapter!!.notifyDataSetChanged()
                                    }
                                }
                                onLoad = false
                            }
                        }
                    })
                    fetchMedia()
                    uploadSelectNextBtn.setOnClickListener{1
                        val intent = Intent()
                        intent.putExtra("fileArray", selectedFiles)
                        setResult(Activity.RESULT_OK, intent)
                        finish()
                    }
                }

                override fun onPermissionDenied(deniedPermissions: ArrayList<String>?) {
                    SiiotUtils.onBackPressed(this@UploadInfoSelectImageActivity)
                }
            })
            .setDeniedMessage("접근 허용을 하셔야 사진을 올릴 수 있습니다.")
            .setPermissions(android.Manifest.permission.READ_EXTERNAL_STORAGE,android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
            .check()
    }
}
