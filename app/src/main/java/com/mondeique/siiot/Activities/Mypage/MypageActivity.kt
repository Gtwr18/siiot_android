package com.mondeique.siiot.Activities.Mypage

import android.annotation.SuppressLint
import android.app.Activity
import android.content.ContentUris
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.database.Cursor
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.DocumentsContract
import android.provider.MediaStore
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.gun0912.tedpermission.PermissionListener
import com.gun0912.tedpermission.TedPermission
import com.mondeique.siiot.Activities.CommonPage.StoreActivity
import com.mondeique.siiot.Activities.Mypage.Deal.Purchased.PurchasedPageActivity
import com.mondeique.siiot.Activities.Mypage.Deal.Sale.SalePageActivity
import com.mondeique.siiot.Activities.Mypage.Wallet.WalletActivity
import com.mondeique.siiot.Activities.SignInAndUp.LoginActivity
import com.mondeique.siiot.Activities.SignInAndUp.SetNickNameActivity
import com.mondeique.siiot.R
import com.mondeique.siiot.Util.BottomNavigationViewExHelper
import com.mondeique.siiot.Util.SiiotUtils
import com.mondeique.siiot.Util.Token
import com.mondeique.siiot.data.domain.SellerClass
import com.mondeique.siiot.data.network.HttpCore
import kotlinx.android.synthetic.main.activity_mypage.*
import kotlinx.android.synthetic.main.bottom_navigation_view.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.Response
import java.io.*
import java.util.*

class MypageActivity : AppCompatActivity() {

    //closing app control
    var time :Long = 0
    override fun onBackPressed() {
        if(System.currentTimeMillis()-time>=2000){
            time = System.currentTimeMillis()
            Toast.makeText(this,"뒤로버튼을 한번 더 누르시면 종료됩니다.", Toast.LENGTH_LONG).show()
        }else if (System.currentTimeMillis()-time<2000){
            val a = Intent(Intent.ACTION_MAIN)
            a.addCategory(Intent.CATEGORY_HOME)
            a.flags = Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(a)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mypage)

        //setup bottom navigation view
        val bottomNavigationViewExHelper = BottomNavigationViewExHelper()
        bottomNavigationViewExHelper.setUpBottomNavigationViewEx(bottomNavigationView)
        bottomNavigationViewExHelper.enableNavigation(this,bottomNavigationView)
        val menuItem = bottomNavigationView.menu.getItem(4)
        menuItem.setChecked(true)

        mypagePurchasedItems.setOnClickListener {
            SiiotUtils.openActivity(this, PurchasedPageActivity::class.java)
        }
        mypageSoldItems.setOnClickListener {
            SiiotUtils.openActivity(this, SalePageActivity::class.java)
        }
        mypageWallet.setOnClickListener {
            if(Token.sellerRegistered){
                SiiotUtils.openActivity(this, WalletActivity::class.java)
            }else{
                SiiotUtils.youNeedToSign(this)
            }

//            SiiotUtils.showSorryBottomSheetDialog2(this)
        }
        mypageAnnouncement.setOnClickListener {
            SiiotUtils.openActivity(this, NoticeActivity::class.java)
        }
        mypageCall.setOnClickListener {
            val dialog = android.app.AlertDialog.Builder(this)
            dialog.setTitle("카카오톡 오픈채팅으로 연결됩니다.")
            dialog.setPositiveButton("예"){_,_ ->
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("http://pf.kakao.com/_xbjYMxb/chat"))
                startActivity(intent)
            }
            dialog.setNegativeButton("아니오"){
                    _,_ ->
            }
            dialog.show()
        }
        mypageEditProfile.setOnClickListener {
            tedPermission()
        }
        mypageProfile.setOnClickListener {
            if(Token.LoggedIn){
                tedPermission()
            }
        }
        mypageStoreBtn.setOnClickListener {
            SiiotUtils.openActivity(this, StoreActivity::class.java){
                putInt("id", Token.id)
            }
        }
        mypageLoginBtn.setOnClickListener {
            SiiotUtils.openActivity(this, LoginActivity::class.java)
        }
        mypageSetting.setOnClickListener {
            SiiotUtils.openActivity(this, SettingActivity::class.java)
        }


        if(Token.LoggedIn){
            if(Token.id != -1){
                HttpCore.service.getProfile(Token.id).enqueue(object : retrofit2.Callback<SellerClass>{
                    override fun onFailure(call: Call<SellerClass>, t: Throwable) {
                        t.printStackTrace()
                        hideForVisitor()
                    }

                    override fun onResponse(
                        call: Call<SellerClass>,
                        response: Response<SellerClass>
                    ) {
                        if(response.isSuccessful){
                            val tempData = response.body()!!
                            Glide.with(this@MypageActivity)
                                .load(tempData.profileImg)
                                .into(mypageProfile)
                            mypageName.text = tempData.name
                            mypageEditNickname.setOnClickListener {
                                SiiotUtils.openActivityForResult(this@MypageActivity, SetNickNameActivity::class.java, 1212){
                                    putString("nickname", tempData.name)
                                    putBoolean("onEdit", true)
                                }
                            }
                        }
                    }
                })
            }
        }else{
            hideForVisitor()
        }
    }
    fun hideForVisitor(){
        mypagePurchasedItems.visibility = View.GONE
        mypageSoldItems.visibility = View.GONE
        mypageWallet.visibility = View.GONE
        mypageName.text = "로그인 후 이용해주세요"
        mypageEditProfile.visibility = View.GONE
        mypageEditNickname.visibility = View.GONE
        mypageStoreBtn.visibility = View.GONE
        mypageLoginBtn.visibility = View.VISIBLE
        mypageSetting.visibility = View.GONE
        mypageProfile.setImageResource(R.drawable.ic_img_nonprofile)
    }

    private fun tedPermission(){
        TedPermission.with(this)
            .setPermissionListener(object : PermissionListener {
                override fun onPermissionGranted() {
                    val intent = Intent()
                    intent.type = "image/*"
                    intent.action = Intent.ACTION_GET_CONTENT
                    startActivityForResult(intent, 4000)
                    overridePendingTransition(R.anim.rightin_activity, R.anim.leftout_activity)
                }

                override fun onPermissionDenied(deniedPermissions: ArrayList<String>?) {
                    onBackPressed()
                }
            })
            .setDeniedMessage("접근 허용을 하셔야 사진을 올릴 수 있습니다.")
            .setPermissions(android.Manifest.permission.READ_EXTERNAL_STORAGE,android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
            .check()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if(requestCode == 4000){
            if(resultCode == Activity.RESULT_OK){
                try {
                    val imageUri = data!!.data
                    val path = getRealPath(imageUri!!, this)
                    if(path != ""){
                        var croppedBitmap : Bitmap? = null
                        if(Build.VERSION.SDK_INT >= 29){
                            var ins = getContentResolver().openInputStream(imageUri);//src

                            var extension = path.substring(path.lastIndexOf("."));
                            var localImgFile = File(applicationContext.getFilesDir(), "localImgFile"+extension);

                            if(ins != null) {
                                try {
                                    var out = FileOutputStream(localImgFile);//dst
                                    try {
                                        // Transfer bytes from in to out
                                        var buf = byteArrayOf(1024.toByte())
                                        var len = ins.read(buf)
                                        while (len > 0) {
                                            out.write(buf, 0, len)
                                            len = ins.read(buf)
                                        }
                                    } finally {
                                        out.close()
                                    }
                                } finally {
                                    ins.close()
                                }
                                croppedBitmap = getCorrectImg(localImgFile.path)


                                Glide.with(this)
                                    .load(croppedBitmap)
                                    .into(mypageProfile)
                            }
                        }else{
                            croppedBitmap = getCorrectImg(path)


                            Glide.with(this)
                                .load(croppedBitmap)
                                .into(mypageProfile)
                        }
                        val newjpeg = bitmapToFile(croppedBitmap!!)
                        var builder = MultipartBody.Builder().setType(MultipartBody.FORM)
                        builder.addFormDataPart("profile_img", newjpeg.name, RequestBody.create(MultipartBody.FORM, newjpeg))

                        HttpCore.service.setProfileImage(Token.token!!, builder.build()).enqueue(object : retrofit2.Callback<Unit>{
                            override fun onFailure(call: Call<Unit>, t: Throwable) {
                                t.printStackTrace()
                                SiiotUtils.makeToast(this@MypageActivity, "실패")
                            }

                            override fun onResponse(call: Call<Unit>, response: Response<Unit>) {
                                if(response.isSuccessful){
                                    SiiotUtils.makeToast(this@MypageActivity, "성공")
                                }else{
                                    SiiotUtils.makeToast(this@MypageActivity, "실패")
                                }
                            }
                        })


                    }
//                val imageStream = contentResolver.openInputStream(imageUri!!)
                }catch (e: FileNotFoundException) {
                    e.printStackTrace()
                    Toast.makeText(this, "Something went wrong", Toast.LENGTH_LONG).show()
                }
            }
        }else if(requestCode == 3000){
            if(resultCode == Activity.RESULT_OK){
                val byteArray = data!!.getByteArrayExtra("byteArray")
                val croppedBitmap = BitmapFactory.decodeByteArray(byteArray,0,byteArray!!.size)


                //set Profile Image
                Glide.with(this)
                    .load(croppedBitmap)
                    .into(mypageProfile)
            }
        }else if(requestCode == 1212){
            if(Token.LoggedIn){
                if(Token.id != -1){
                    HttpCore.service.getProfile(Token.id).enqueue(object : retrofit2.Callback<SellerClass>{
                        override fun onFailure(call: Call<SellerClass>, t: Throwable) {
                            t.printStackTrace()
                            hideForVisitor()
                        }

                        override fun onResponse(
                            call: Call<SellerClass>,
                            response: Response<SellerClass>
                        ) {
                            if(response.isSuccessful){
                                val tempData = response.body()!!
                                Glide.with(this@MypageActivity)
                                    .load(tempData.profileImg)
                                    .into(mypageProfile)
                                mypageName.text = tempData.name
                            }
                        }
                    })
                }
            }else{
                hideForVisitor()
            }
        }


    }

    private fun bitmapToFile(bitmap:Bitmap): File {
        // Get the context wrapper
        val wrapper = ContextWrapper(applicationContext)

        // Initialize a new file instance to save bitmap object
        var file = wrapper.getDir("Images", Context.MODE_PRIVATE)
        file = File(file,"${UUID.randomUUID()}.jpg")

        try{
            // Compress the bitmap and save in jpg format
            val stream: OutputStream = FileOutputStream(file)
            if(bitmap.width>3500 || bitmap.height > 3500){
                bitmap.compress(Bitmap.CompressFormat.JPEG,60,stream)
            }else{
                bitmap.compress(Bitmap.CompressFormat.JPEG,80,stream)
            }
            stream.flush()
            stream.close()
        }catch (e: IOException){
            e.printStackTrace()
        }

        // Return the saved bitmap uri
        return file
    }


    @SuppressLint("Recycle")
    fun getRealPath(uri : Uri, context : Context): String {
//         DocumentProvider

        if ( Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT && DocumentsContract.isDocumentUri(context, uri)) {
            // ExternalStorageProvider
            if (isExternalStorageDocument(uri)) {
                val docId = DocumentsContract.getDocumentId(uri)
                val split = docId.split(":")
                val type = split[0]

                if ("primary".equals(type, ignoreCase = true)) {
                    return Environment.getExternalStorageDirectory().toString() + "/" + split[1]
                }else{
                    Toast.makeText(context, "Could not get file path. Please try again", Toast.LENGTH_SHORT).show();
                }
            }
            // DownloadsProvider
            else if (isDownloadsDocument(uri)) {

                var id = DocumentsContract.getDocumentId(uri)
                var contentUri = ContentUris.withAppendedId(
                    Uri.parse("content://downloads/public_downloads"), id.toLong())

                return getDataColumn(context, contentUri, null, null)
            }
            // MediaProvider
            else if (isMediaDocument(uri)) {
                var docId = DocumentsContract.getDocumentId(uri)
                var split = docId.split(":")
                var type = split[0]

                val wholeID = DocumentsContract.getDocumentId(uri)
                val id = wholeID.split(":".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()[1]

                // where id is equal to

                var contentUri : Uri? = null
                if ("image".equals(type)) {
                    contentUri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
                } else if ("video".equals(type)) {
                    contentUri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                } else if ("audio".equals(type)) {
                    contentUri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
                } else {
                    contentUri = MediaStore.Files.getContentUri("external")
                }

                var selection = "_id=?"
                var selectionArgs = arrayOf(split[1])

                return getDataColumn(context, contentUri, selection, arrayOf(id))
            }
        }
        // MediaStore (and general)
        else if ("content".equals(uri.scheme, ignoreCase = true)) {
            return getDataColumn(context, uri, null, null);
        }
        // File
        else if ("file".equals(uri.scheme, ignoreCase = true)) {
            return uri.path!!
        }

        return ""
    }

    fun getCorrectImg(path : String): Bitmap {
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
    fun isExternalStorageDocument(uri : Uri) : Boolean{
        return "com.android.externalstorage.documents" == uri.authority
    }

    fun isDownloadsDocument(uri : Uri) : Boolean{
        return "com.android.providers.downloads.documents" == uri.authority
    }

    fun isMediaDocument(uri : Uri) : Boolean{
        return "com.android.providers.media.documents" == uri.authority
    }

    fun getDataColumn( context : Context, uri : Uri, selection : String?, selectionArgs : Array<String>?) : String {
        var cursor : Cursor? = null
        val column = MediaStore.Images.Media.DATA
        val projection = arrayOf(column)
        try { cursor = context.contentResolver.query(uri, projection, selection, selectionArgs, null);
            if (cursor != null) {
//                val columnIndex = cursor.getColumnIndexOrThrow(column)
                val columnIndex = cursor!!.getColumnIndex(projection[0])
                if (cursor.moveToFirst()) {
                    return cursor.getString(columnIndex)
                }
//                cursor.moveToFirst()
//                Log.d("sss", cursor.getStringOrNull(0).toString())
//                return cursor.getString(columnIndex)



            }
        } finally {
            cursor?.close()
        }
        return ""
    }
}
