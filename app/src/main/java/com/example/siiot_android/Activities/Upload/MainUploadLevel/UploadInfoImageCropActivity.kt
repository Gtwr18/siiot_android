package com.example.siiot_android.Activities.Upload.MainUploadLevel

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.siiot_android.R
import com.example.siiot_android.Util.SiiotUtils
import kotlinx.android.synthetic.main.activity_upload_info_image_crop.*
import java.io.ByteArrayOutputStream
import java.net.URL

class UploadInfoImageCropActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_upload_info_image_crop)

        cropImageTopTab.apply {
            setNavigationIcon(R.drawable.ic_close)
            setNavigationOnClickListener {
                SiiotUtils.onBackPressed(this@UploadInfoImageCropActivity)
            }
        }

        val path = intent.getStringExtra("image")
        val index = intent.getIntExtra("index", -1)
        val thumbnailExist = intent.getBooleanExtra("thumbnailExist", true)
        val isOnEdit = intent.getBooleanExtra("onEdit", false)


        var img : Bitmap? = null
        if(isOnEdit){
            val imageTask = UploadInfoActivity.URLtoBitmapTask().apply {
                url = URL(path)
            }
            img = imageTask.execute().get()
        }else{
            img = getCorrectImg(path)
        }

        cropImageView.setImageBitmap(img)

        cropImageCropBtn.setOnClickListener {
            val intent = Intent()
            cropImageView.croppedImage.let {
                val bs = ByteArrayOutputStream()
                it.compress(Bitmap.CompressFormat.JPEG, 50, bs)
                intent.apply {
                    putExtra("byteArray", bs.toByteArray())
                    putExtra("index", index)
                    putExtra("thumbnailExist", thumbnailExist)
                }
                setResult(Activity.RESULT_OK, intent)
                finish()
            }
        }
    }

    fun getCorrectImg(path : String):Bitmap{
        val img = BitmapFactory.decodeFile(path, BitmapFactory.Options())
        val exif = ExifInterface(path)
        val orientString = exif.getAttribute(ExifInterface.TAG_ORIENTATION)
        var orientation = ExifInterface.ORIENTATION_NORMAL
        orientString?.let {
            orientation = Integer.parseInt(orientString)
        }
        var rotationAngle = 0F
        when(orientation){
            ExifInterface.ORIENTATION_ROTATE_90 -> rotationAngle = 90F
            ExifInterface.ORIENTATION_ROTATE_180 -> rotationAngle =180F
            ExifInterface.ORIENTATION_ROTATE_270 -> rotationAngle = 270F
        }

        val matrix = Matrix()
        matrix.setRotate(rotationAngle, (img.width.toFloat())/2, (img.height.toFloat())/2)
        val bounds = BitmapFactory.Options()
        bounds.inJustDecodeBounds = true
        BitmapFactory.decodeFile(path, bounds)
        return Bitmap.createBitmap(img, 0, 0,bounds.outWidth, bounds.outHeight, matrix, true)
    }
}
