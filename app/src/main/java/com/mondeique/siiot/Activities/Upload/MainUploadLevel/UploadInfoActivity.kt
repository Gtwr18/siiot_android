package com.mondeique.siiot.Activities.Upload.MainUploadLevel

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.os.AsyncTask
import android.os.Bundle
import android.os.Handler
import android.os.Message
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.WindowManager
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.mondeique.siiot.Activities.CommonPage.DetailOwnerActivity
import com.mondeique.siiot.Activities.Main.MainActivity
import com.mondeique.siiot.R
import com.mondeique.siiot.Util.*
import com.mondeique.siiot.data.domain.CategoryClass
import com.mondeique.siiot.data.domain.ColorClass
import com.mondeique.siiot.data.domain.S3PresignedUrl
import com.mondeique.siiot.data.domain.SizeClass
import com.mondeique.siiot.data.network.HttpCore
import com.mondeique.siiot.data.network.S3Core
import kotlinx.android.synthetic.main.activity_upload_info.*
import kotlinx.android.synthetic.main.layout_bottomsheet_bank_picker.view.bottomSheetListTitle
import kotlinx.android.synthetic.main.layout_bottomsheet_category.view.*
import kotlinx.android.synthetic.main.layout_bottomsheet_category.view.bottomSheetListRecyclerview
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.Response
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.OutputStream
import java.net.URL
import java.text.DecimalFormat
import java.util.*
import kotlin.concurrent.thread

class UploadInfoActivity : AppCompatActivity() {
    var imgList : java.util.ArrayList<Bitmap> = arrayListOf<Bitmap>()
    var nameOK = false
    var priceOK = false
    var yearOK = false
    var monthOK = false
    var categoryOK = false
    var colorOK = false
    var sizeOK = false
    var ChargeAdded = true
    var selectedCategory = -1
    var selectedColor = -1
    var selectedSize = -1

    var firstCategoryList = arrayListOf<CategoryClass>()
    var secondCategoryList = arrayListOf<CategoryClass>()
    var colorList = arrayListOf<ColorClass>()
    var sizeList = arrayListOf<SizeClass>()

    val NO_CONTENT = -1

    var thumbnailImg : String? = null

    var onEdit = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_upload_info)

//        putInt("productId", productId!!)
//        putString("receiptImgUrl", receiptImgUrl)
//        putString("thumbnailImg", thumbnailImg)
//        putString("productName", productName)
//        price?.let {
//            putInt("price", it)
//        }

        uploadInfoTop.tabBackBtn.setOnClickListener {
            SiiotUtils.onBackPressed(this)
        }
        uploadInfoTop.tabCloseBtn.setOnClickListener {
            SiiotUtils.backToActivity(this, MainActivity::class.java)
        }
        onEdit = intent.getBooleanExtra("edit", false)
        val id = intent.getIntExtra("productId", NO_CONTENT)
        val receiptImgUrl = intent.getStringExtra("receiptImgUrl")
        thumbnailImg = intent.getStringExtra("thumbnailImg")
        val productName = intent.getStringExtra("productName")
        val price : Int = intent.getIntExtra("price", NO_CONTENT)
        if(thumbnailImg == null || productName == null || price == -1){
            SiiotUtils.makeToast(this, "불러오지 못한 정보가 있어요! 다음에는 꼭 채워드릴게요")
        }

        val density = resources.displayMetrics.density

        thumbnailImg?.let {
            val firstImageView = ImageView(this)
            LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).let {
                it.width = (density*134).toInt()
                it.height = (density*134).toInt()
                it.setMargins((density*4).toInt(),(density*16).toInt(),(density*4).toInt(),(density*16).toInt())
                firstImageView.layoutParams = it
            }
            Glide.with(this)
                .load(it)
                .transform(RoundedCorners((density * 5).toInt()))
                .into(firstImageView)
            uploadInfoImgBox.addView(firstImageView,0)
        }
        productName?.let {
            uploadInfoProductName.apply {
                setText(it)
                setBackgroundResource(R.drawable.actionblue_roundcorner_5_stroke)
                nameOK = true
            }
        }
        if(price != NO_CONTENT){
            uploadInfoListPrice.text = DecimalFormat("###,###").format(price).toString() + "원"
        }

        uploadInfoAddImgBtn.setOnClickListener {
//
            SiiotUtils.setSiiotActionWithString(this, "upload_5_add_image", null)
            //insta 같은 image picker를 만들 수 있을 때 하겠다...
            val intent = Intent(this, UploadInfoSelectImageActivity::class.java)
            startActivityForResult(intent, 2000)
            overridePendingTransition(R.anim.rightin_activity, R.anim.leftout_activity)
        }

        getWindow().setSoftInputMode(
            WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN
        )
        SiiotUtils.changePriceFormatOnFocusLos(uploadInfoProductPrice)
        SiiotUtils.hideKeyboardOnClickOutside(uploadInfoBox, this)
        checkYear(uploadInfoYear)
        checkMonth(uploadInfoMonth)
        uploadInfoProductName.let {
            it.addTextChangedListener(UploadTextWatcher(it))
            it.setOnClickListener {
                it.setBackgroundResource(R.drawable.actionblue_roundcorner_5_stroke)
            }
        }
        uploadInfoProductPrice.let {
            it.addTextChangedListener(UploadTextWatcher(it))
            it.setOnClickListener {
                it.setBackgroundResource(R.drawable.actionblue_roundcorner_5_stroke)
            }
        }
        uploadInfoYear.let {
            it.addTextChangedListener(UploadTextWatcher(it))
            it.setOnClickListener {
                it.setBackgroundResource(R.drawable.actionblue_roundcorner_5_stroke)
            }
        }
        uploadInfoMonth.let {
            it.addTextChangedListener(UploadTextWatcher(it))
            it.setOnClickListener {
                it.setBackgroundResource(R.drawable.actionblue_roundcorner_5_stroke)
            }
        }

        //set On Edit
        if(onEdit){
            uploadInfoProductPrice.setText(SiiotUtils.changePriceFormat(intent.getIntExtra("productPrice", NO_CONTENT)))
            SiiotUtils.changePriceFormatOnFocusLos(uploadInfoProductPrice)
            priceOK = true
            uploadInfoProductName.setText(intent.getStringExtra("productName"))
            nameOK = true
            uploadInfoCategory.pickerText.setText(intent.getStringExtra("productSecondCategory"))
            uploadInfoCategory.setColorActionBlue()
            selectedCategory = intent.getIntExtra("productCategoryId",NO_CONTENT)
            categoryOK = true
            uploadInfoColor.pickerText.setText(intent.getStringExtra("productColor"))
            uploadInfoColor.setColorActionBlue()
            selectedColor = intent.getIntExtra("productColorId", NO_CONTENT)
            colorOK = true
            uploadInfoSize.pickerText.setText(intent.getStringExtra("productSize"))
            uploadInfoSize.setColorActionBlue()
            selectedSize = intent.getIntExtra("productSizeId",NO_CONTENT)
            sizeOK = true

            uploadInfoYear.setText(intent.getStringExtra("year"))
            yearOK = true

            uploadInfoMonth.setText(intent.getStringExtra("month"))
            monthOK = true

            intent.getStringExtra("content")?.let {
                uploadInfoDescription.setText(it)
            }

            if(intent.getBooleanExtra("chargeAdded", true)){
                uploadInfoDeliveryChargeOff.let {
                    it.setBackgroundResource(R.drawable.gray200_roundcorner_stroke)
                    it.setTextColor(resources.getColor(R.color.gray300))
                }
                uploadInfoDeliveryChargeOn.let{
                    it.setBackgroundResource(R.drawable.actionblue_roundcorner_5_stroke)
                    it.setTextColor(resources.getColor(R.color.actionBlue))
                }
                ChargeAdded = true
            }else{
                uploadInfoDeliveryChargeOn.let {
                    it.setBackgroundResource(R.drawable.gray200_roundcorner_stroke)
                    it.setTextColor(resources.getColor(R.color.gray300))
                }
                uploadInfoDeliveryChargeOff.let{
                    it.setBackgroundResource(R.drawable.actionblue_roundcorner_5_stroke)
                    it.setTextColor(resources.getColor(R.color.actionBlue))
                }
                ChargeAdded = false
            }

            intent.getSerializableExtra("imageList")?.let {
                setImgForEdit(it as ArrayList<String>, thumbnailImg)
            }
        }

        uploadInfoCategory.setOnClickListener {
            val firstCategoryDialog = BottomSheetDialog(this, R.style.AppBottomSheetDialogTheme)
            val view = layoutInflater.inflate(R.layout.layout_bottomsheet_category, null)

            view.bottomSheetListTitle.text = "어떤 종류의 옷인가요?"
            view.bottomSheetFirstCategory.visibility = View.GONE
            HttpCore.service.getFirstCategory(Token.token!!).enqueue(object : retrofit2.Callback<ArrayList<CategoryClass>>{
                override fun onFailure(call: Call<ArrayList<CategoryClass>>, t: Throwable) {
                    t.printStackTrace()
                }

                override fun onResponse(
                    call: Call<ArrayList<CategoryClass>>,
                    response: Response<ArrayList<CategoryClass>>
                ) {
                    if(response.isSuccessful){
                        firstCategoryList = response.body()!!
                        val mAdapter = CategoryBottomSheetRecyclerView(firstCategoryList)
                        mAdapter.setOnCategoryClick(object : CategoryBottomSheetRecyclerView.OnCategoryClick{
                            override fun onCategorykClick(position: Int) {
                                if(firstCategoryList[position].child){
                                    HttpCore.service.getSecondCategory(Token.token!!, firstCategoryList[position].id).enqueue(object : retrofit2.Callback<ArrayList<CategoryClass>>{
                                        override fun onFailure(
                                            call: Call<ArrayList<CategoryClass>>,
                                            t: Throwable
                                        ) {
                                            t.printStackTrace()
                                        }

                                        override fun onResponse(
                                            call: Call<ArrayList<CategoryClass>>,
                                            response: Response<ArrayList<CategoryClass>>
                                        ) {
                                            if(response.isSuccessful){
                                                firstCategoryDialog.hide()
                                                val secondCategoryDialog = BottomSheetDialog(this@UploadInfoActivity, R.style.AppBottomSheetDialogTheme)
                                                val secondView = layoutInflater.inflate(R.layout.layout_bottomsheet_category, null)

                                                secondView.bottomSheetListTitle.text = "어떤 종류의 옷인가요?"
                                                secondView.bottomSheetFirstCategory.text = firstCategoryList[position].name

                                                secondCategoryList = response.body()!!
                                                val secondAdapter = CategoryBottomSheetRecyclerView(secondCategoryList)
                                                secondAdapter.setOnCategoryClick(object : CategoryBottomSheetRecyclerView.OnCategoryClick{
                                                    override fun onCategorykClick(p: Int) {
                                                        uploadInfoCategory.let{
                                                            it.pickerText.text = secondCategoryList[p].name
                                                            it.setColorActionBlue()
                                                        }
                                                        selectedCategory = secondCategoryList[p].id
                                                        sizeOK = false
                                                        selectedSize = -1
                                                        uploadInfoSize.apply {
                                                            pickerText.text = "사이즈"
                                                        }
                                                        uploadInfoSize.setColorGray()
                                                        categoryOK = true
                                                        if(okToSend()){
                                                            uploadInfoSubmitBtn.apply {
                                                                setColorActionBlue()
                                                                isClickable = true
                                                            }
                                                        }else{
                                                            uploadInfoSubmitBtn.apply {
                                                                setColorGray()
                                                                isClickable = false
                                                            }
                                                        }

                                                        firstCategoryDialog.dismiss()
                                                        secondCategoryDialog.dismiss()
                                                    }
                                                })
                                                secondView.let {
                                                    it.bottomSheetFirstCategory.setOnClickListener {
                                                        secondCategoryDialog.dismiss()
                                                        firstCategoryDialog.show()
                                                    }
                                                    it.bottomSheetListRecyclerview.apply {
                                                        layoutManager = LinearLayoutManager(this@UploadInfoActivity, LinearLayoutManager.VERTICAL, false)
                                                        adapter = secondAdapter
                                                    }
                                                }
                                                secondCategoryDialog.apply {
                                                    setContentView(secondView)
                                                    show()
                                                }
                                            }
                                        }
                                    })
                                }else{
                                    firstCategoryDialog.dismiss()
                                    uploadInfoCategory.let{
                                        it.pickerText.text = firstCategoryList[position].name
                                        it.setColorActionBlue()
                                    }
                                    selectedCategory = firstCategoryList[position].id
                                    categoryOK = true
                                    if(okToSend()){
                                        uploadInfoSubmitBtn.apply {
                                            setColorActionBlue()
                                            isClickable = true
                                        }
                                    }else{
                                        uploadInfoSubmitBtn.apply {
                                            setColorGray()
                                            isClickable = false
                                        }
                                    }
                                }
                            }
                        })
                        view.bottomSheetListRecyclerview.apply {
                            layoutManager = LinearLayoutManager(this@UploadInfoActivity, LinearLayoutManager.VERTICAL, false)
                            adapter = mAdapter
                        }
                        firstCategoryDialog.apply {
                            setContentView(view)
                            show()
                        }
                    }
                }
            })
        }

        uploadInfoColor.setOnClickListener {
            val colorDialog = BottomSheetDialog(this@UploadInfoActivity, R.style.AppBottomSheetDialogTheme)
            val colorDialogView = layoutInflater.inflate(R.layout.layout_bottomsheet_bank_picker, null)
            colorDialogView.bottomSheetListTitle.text = "색상"
            HttpCore.service.getColorList(Token.token!!).enqueue(object : retrofit2.Callback<ArrayList<ColorClass>>{
                override fun onFailure(call: Call<ArrayList<ColorClass>>, t: Throwable) {
                    t.printStackTrace()
                }

                override fun onResponse(
                    call: Call<ArrayList<ColorClass>>,
                    response: Response<ArrayList<ColorClass>>
                ) {
                    if(response.isSuccessful){
                        colorList = response.body()!!
                        val colorAdapter = ColorBottomSheetRecyclerView(colorList)
                        colorAdapter.let {
                            it.setOnColorClick(object : ColorBottomSheetRecyclerView.OnColorClick{
                                override fun onCategorykClick(position: Int) {
                                    colorDialog.dismiss()
                                    selectedColor = colorList[position].id
                                    uploadInfoColor.pickerText.text = colorList[position].color
                                    uploadInfoColor.setColorActionBlue()
                                    colorOK = true
                                    if(okToSend()){
                                        uploadInfoSubmitBtn.apply {
                                            setColorActionBlue()
                                            isClickable = true
                                        }
                                    }else{
                                        uploadInfoSubmitBtn.apply {
                                            setColorGray()
                                            isClickable = false
                                        }
                                    }
                                }
                            })
                        }
                        colorDialogView.bottomSheetListRecyclerview.apply {
                            layoutManager = LinearLayoutManager(this@UploadInfoActivity, LinearLayoutManager.VERTICAL, false)
                            adapter = colorAdapter
                        }
                        colorDialog.setContentView(colorDialogView)
                        colorDialog.show()
                    }
                }
            })
        }

        uploadInfoSize.setOnClickListener {
            if(selectedCategory == -1){
                SiiotUtils.makeToast(this, "카테고리를 먼저 선택해주세요.")
                uploadInfoCategory.callOnClick()
            }else{
                val sizeDialog = BottomSheetDialog(this@UploadInfoActivity, R.style.AppBottomSheetDialogTheme)
                val sizeDialogView = layoutInflater.inflate(R.layout.layout_bottomsheet_bank_picker, null)
                sizeDialogView.bottomSheetListTitle.text = "사이즈"
                HttpCore.service.getSizeList(Token.token!!, selectedCategory).enqueue(object : retrofit2.Callback<ArrayList<SizeClass>>{
                    override fun onFailure(call: Call<ArrayList<SizeClass>>, t: Throwable) {
                        t.printStackTrace()
                    }

                    override fun onResponse(
                        call: Call<ArrayList<SizeClass>>,
                        response: Response<ArrayList<SizeClass>>
                    ) {
                        if(response.isSuccessful){
                            sizeList = response.body()!!
                            val sizeAdapter = SizeBottomSheetRecyclerView(sizeList)
                            sizeAdapter.let {
                                it.setOnSizeClick(object : SizeBottomSheetRecyclerView.OnSizeClick{
                                    override fun onSizekClick(position: Int) {
                                        sizeDialog.dismiss()
                                        selectedSize = sizeList[position].id
                                        uploadInfoSize.pickerText.text = sizeList[position].name
                                        uploadInfoSize.setColorActionBlue()
                                        sizeOK = true
                                        if(okToSend()){
                                            uploadInfoSubmitBtn.apply {
                                                setColorActionBlue()
                                                isClickable = true
                                            }
                                        }else{
                                            uploadInfoSubmitBtn.apply {
                                                setColorGray()
                                                isClickable = false
                                            }
                                        }
                                    }
                                })
                            }
                            sizeDialogView.bottomSheetListRecyclerview.apply {
                                layoutManager = LinearLayoutManager(this@UploadInfoActivity, LinearLayoutManager.VERTICAL, false)
                                adapter = sizeAdapter
                            }
                            sizeDialog.setContentView(sizeDialogView)
                            sizeDialog.show()
                        }
                    }
                })
            }
        }

        uploadInfoDeliveryChargeOn.setOnClickListener {
            if(!ChargeAdded){
                ChargeAdded = true
                uploadInfoDeliveryChargeOff.let {
                    it.setBackgroundResource(R.drawable.gray200_roundcorner_stroke)
                    it.setTextColor(resources.getColor(R.color.gray300))
                }
                uploadInfoDeliveryChargeOn.let{
                    it.setBackgroundResource(R.drawable.actionblue_roundcorner_5_stroke)
                    it.setTextColor(resources.getColor(R.color.actionBlue))
                }
            }
        }
        uploadInfoDeliveryChargeOff.setOnClickListener {
            if(ChargeAdded){
                ChargeAdded = false
                uploadInfoDeliveryChargeOn.let {
                    it.setBackgroundResource(R.drawable.gray200_roundcorner_stroke)
                    it.setTextColor(resources.getColor(R.color.gray300))
                }
                uploadInfoDeliveryChargeOff.let{
                    it.setBackgroundResource(R.drawable.actionblue_roundcorner_5_stroke)
                    it.setTextColor(resources.getColor(R.color.actionBlue))
                }
            }
        }




        //보내기

        uploadInfoSubmitBtn.setOnClickListener {
            @SuppressLint("HandlerLeak")
            val mHandler = object : Handler() {
                override fun handleMessage(msg: Message) {
                    var urlList = msg.data.getStringArrayList("urlList")!!
                    var sendingData = JsonObject()
                    sendingData.apply {
                        val imageArray = JsonArray()
                        for (i in 0 until urlList.size) {
                            imageArray.add(urlList[i])
                        }
                        add("image_key", imageArray)
                        addProperty("name", uploadInfoProductName.text.toString())
                        val priceStr = uploadInfoProductPrice.text.toString()
                        if(priceStr.contains("원")){
                            priceStr.substring(0, priceStr.length - 1).let {
                                addProperty("price", it.replace(",", "").toInt())
                            }
                        }else{
                            addProperty("price", priceStr.toInt())
                        }


                        addProperty("content", uploadInfoDescription.text.toString())
                        addProperty("free_delivery", ChargeAdded)
                        addProperty("category", selectedCategory)
                        addProperty("size", selectedSize)
                        addProperty("color", selectedColor)
                        addProperty("purchased_year", uploadInfoYear.text.toString().toInt())
                        addProperty("purchased_month", uploadInfoMonth.text.toString().toInt())
                    }
                    if(onEdit){
                        HttpCore.service.uploadDataEdit(
                            Token.token!!,id,
                            sendingData
                        ).enqueue(object : retrofit2.Callback<Unit> {
                            override fun onFailure(call: Call<Unit>, t: Throwable) {
                                t.printStackTrace()
                            }

                            override fun onResponse(call: Call<Unit>, response: Response<Unit>) {
                                uploadLoading.visibility = View.GONE
                                if (response.isSuccessful) {
                                    val intent = Intent(this@UploadInfoActivity, DetailOwnerActivity::class.java)
                                    intent.putExtra("id", id)
                                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                                    startActivity(intent)
                                }
                            }
                        })
                    }else{
                        HttpCore.service.uploadDataComplete(
                            Token.token!!,id,
                            sendingData
                        ).enqueue(object : retrofit2.Callback<Unit> {
                            override fun onFailure(call: Call<Unit>, t: Throwable) {
                                t.printStackTrace()
                            }

                            override fun onResponse(call: Call<Unit>, response: Response<Unit>) {
                                uploadLoading.visibility = View.GONE
                                if (response.isSuccessful) {
                                    val intent = Intent(this@UploadInfoActivity, MainActivity::class.java)
                                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                                    startActivity(intent)
                                }
                            }
                        })
                    }
                }
            }
            if(okToSend()&&(imgList.size>=1)){
                uploadLoading.visibility = View.VISIBLE
                SiiotUtils.setSiiotActionWithString(this, "upload_5_upload_product", null)
                thread {
                    var urlList = arrayListOf<String>()
                    var count = 0
                    var imgCount = JsonObject()
                    imgCount.addProperty("count",imgList.size)
                    HttpCore.service.getPresignedUrlList(Token.token!!, imgCount).enqueue(object : retrofit2.Callback<ArrayList<S3PresignedUrl>>{
                        override fun onFailure(call: Call<ArrayList<S3PresignedUrl>>, t: Throwable) {
                            //계속 시도하기

                            t.printStackTrace()
                        }

                        override fun onResponse(call: Call<ArrayList<S3PresignedUrl>>, response: Response<ArrayList<S3PresignedUrl>>) {
                            if(response.isSuccessful){
                                var data  = response.body()!!
                                for(i in 0 until data.size){
                                    urlList.add(data[i].key)
                                    var newjpeg = bitmapToFile(imgList[i])
                                    var builder = MultipartBody.Builder().setType(MultipartBody.FORM)
                                    builder.addFormDataPart("Content-Type", data[i].contentType)
                                        .addFormDataPart("success_action_status","201")
                                        .addFormDataPart("key",data[i].imageKey)
                                        .addFormDataPart("file", newjpeg.name, RequestBody.create(
                                            MultipartBody.FORM, newjpeg))
                                    S3Core.service.uploadImgToS3(builder.build()).enqueue(object : retrofit2.Callback<Unit>{
                                        override fun onFailure(call: Call<Unit>, t: Throwable) {
                                            //계속시도하기
                                            t.printStackTrace()
                                        }

                                        override fun onResponse(call: Call<Unit>, response: Response<Unit>) {
                                            if(response.isSuccessful){
                                                count += 1
                                                if(count == imgList.size) {
                                                    Bundle().let {
                                                        it.putStringArrayList("urlList", urlList)
                                                        val msg = Message()
                                                        msg.data = it
                                                        mHandler.sendMessage(msg)
                                                    }
                                                }
                                            }
                                        }
                                    })
                                }
                            }
                        }
                    })
                }
            }else{
                Toast.makeText(this, "모든 항목을 입력해주세요",Toast.LENGTH_LONG).show()
            }
            if(okToSend() && moreThanOneImage()){

                }
        }
    }

    fun setImg(fileArray : ArrayList<String>, thumbnailImg : String?) {
        uploadInfoImgBox.let {
            if(imgList.size != 0){
                for(j in 0 until imgList.size){
                    if(thumbnailImg == null){
                        it.removeViewAt(0)
                    }else{
                        it.removeViewAt(1)
                    }
                }
                imgList.clear()
            }
            for (i in 0 until fileArray!!.size) {
                var imageView = ImageView(this)
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).let {
                    it.width = (resources.displayMetrics.density * 134).toInt()
                    it.height = (resources.displayMetrics.density * 134).toInt()
                    it.setMargins((resources.displayMetrics.density * 4).toInt(),(resources.displayMetrics.density * 16).toInt(),(resources.displayMetrics.density * 4).toInt(),(resources.displayMetrics.density * 16).toInt())
                    imageView.layoutParams = it
                }
                val newImg = getCorrectImg(fileArray!![i])

                Glide.with(this)
                    .load(newImg)
                    .transform(RoundedCorners((resources.displayMetrics.density * 5).toInt()))
                    .centerCrop()
                    .into(imageView)
                if (thumbnailImg  ==null){
                    it.addView(imageView,i)
                }else{
                    it.addView(imageView,i+1)
                }
                imageView.setOnClickListener {
                    //cropper
                    val intent = Intent(this@UploadInfoActivity, UploadInfoImageCropActivity::class.java)
                    intent.putExtra("image", fileArray!![i])
                    if(thumbnailImg == null){
                        intent.putExtra("index", i)
                        intent.putExtra("thumbnailExist", false)
                    }else{
                        intent.putExtra("index", i+1)
                        intent.putExtra("thumbnailExist", true)
                    }
                    startActivityForResult(intent, 3000)
                    overridePendingTransition(R.anim.rightin_activity, R.anim.leftout_activity)
                }
                imgList.add(newImg)
            }
        }
    }

    fun setImgForEdit(fileArray : ArrayList<String>, thumbnailImg : String?) {
        uploadInfoImgBox.let {
            if(imgList.size != 0){
                for(j in 0 until imgList.size){
                    if(thumbnailImg == null){
                        it.removeViewAt(0)
                    }else{
                        it.removeViewAt(1)
                    }
                }
                imgList.clear()
            }
            for (i in 0 until fileArray!!.size) {
                var imageView = ImageView(this)
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).let {
                    it.width = (resources.displayMetrics.density * 134).toInt()
                    it.height = (resources.displayMetrics.density * 134).toInt()
                    it.setMargins((resources.displayMetrics.density * 4).toInt(),(resources.displayMetrics.density * 16).toInt(),(resources.displayMetrics.density * 4).toInt(),(resources.displayMetrics.density * 16).toInt())
                    imageView.layoutParams = it
                }
                val imageTask = URLtoBitmapTask().apply {
                    url = URL(fileArray[i])
                }
                val newImg = imageTask.execute().get()
                newImg?.let {
                    Glide.with(this)
                        .load(newImg)
                        .transform(RoundedCorners((resources.displayMetrics.density * 5).toInt()))
                        .centerCrop()
                        .into(imageView)
                    if (thumbnailImg  ==null){
                        uploadInfoImgBox.addView(imageView,i)
                    }else{
                        uploadInfoImgBox.addView(imageView,i+1)
                    }
                    imageView.setOnClickListener {
                        //cropper
                        val intent = Intent(this@UploadInfoActivity, UploadInfoImageCropActivity::class.java)
                        intent.putExtra("image", fileArray!![i])
                        intent.putExtra("onEdit", true)
                        if(thumbnailImg == null){
                            intent.putExtra("index", i)
                            intent.putExtra("thumbnailExist", false)
                        }else{
                            intent.putExtra("index", i+1)
                            intent.putExtra("thumbnailExist", true)
                        }
                        startActivityForResult(intent, 3000)
                        overridePendingTransition(R.anim.rightin_activity, R.anim.leftout_activity)
                    }
                    imgList.add(newImg)
                }
            }
        }
    }

    class URLtoBitmapTask() : AsyncTask<Void, Void, Bitmap>() {
        //액티비티에서 설정해줌
        lateinit var url:URL
        override fun doInBackground(vararg params: Void?): Bitmap {
            val bitmap = BitmapFactory.decodeStream(url.openStream())
            return bitmap
        }
        override fun onPreExecute() {
            super.onPreExecute()

        }
        override fun onPostExecute(result: Bitmap) {
            super.onPostExecute(result)
        }
    }

    // Method to save an bitmap to a file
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

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if(requestCode == 2000){
            if(resultCode == Activity.RESULT_OK){
                val fileArray = data!!.getSerializableExtra("fileArray") as ArrayList<String>
                setImg(fileArray, thumbnailImg)
            }
        }else if (requestCode == 3000){
            if(resultCode == Activity.RESULT_OK){
                var byteArray = data!!.getByteArrayExtra("byteArray")
                var croppedBitmap = BitmapFactory.decodeByteArray(byteArray,0,byteArray!!.size)
                val index = data!!.getIntExtra("index", -1)
                val thumbnailExist = data!!.getBooleanExtra("thumbnailExist", true)

                Glide.with(this)
                    .load(croppedBitmap)
                    .transform(RoundedCorners((resources.displayMetrics.density * 5).toInt()))
                    .centerCrop()
                    .into((uploadInfoImgBox.getChildAt(index) as ImageView))
                if(thumbnailExist){
                    imgList[index-1] = croppedBitmap
                }else{
                    imgList[index] = croppedBitmap
                }

            }
        }
    }
    fun okToSend():Boolean{
        return nameOK &&priceOK && yearOK && monthOK && categoryOK && colorOK && sizeOK
    }
    fun moreThanOneImage() : Boolean{
        return  (imgList.size >= 1)
    }
    inner class UploadTextWatcher(view : EditText):TextWatcher{
        val v = view
        override fun afterTextChanged(p0: Editable?) {
            if(v.text.toString() == ""){
                v.setBackgroundResource(R.drawable.gray200_roundcorner_stroke)
                when(v.id){
                    R.id.uploadInfoProductName -> nameOK = false
                    R.id.uploadInfoProductPrice -> priceOK = false
                    R.id.uploadInfoYear -> yearOK = false
                    R.id.uploadInfoMonth -> monthOK = false
                }
                if(okToSend()){
                    uploadInfoSubmitBtn.setColorActionBlue()
                    uploadInfoSubmitBtn.isClickable = true
                }else{
                    uploadInfoSubmitBtn.setColorGray()
                    uploadInfoSubmitBtn.isClickable = false
                }
            }else{
                v.setBackgroundResource(R.drawable.actionblue_roundcorner_5_stroke)
                when(v.id){
                    R.id.uploadInfoProductName -> nameOK = true
                    R.id.uploadInfoProductPrice -> priceOK = true
                    R.id.uploadInfoYear -> yearOK = true
                    R.id.uploadInfoMonth -> monthOK = true
                }
                if(okToSend()){
                    uploadInfoSubmitBtn.setColorActionBlue()
                    uploadInfoSubmitBtn.isClickable = true
                }else{
                    uploadInfoSubmitBtn.setColorGray()
                    uploadInfoSubmitBtn.isClickable = false
                }
            }
        }

        override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
        }

        override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
        }
    }

    fun checkYear(editText: EditText){
        editText.setOnFocusChangeListener(object : View.OnFocusChangeListener{
            override fun onFocusChange(v: View?, hasFocus: Boolean) {
                if(!hasFocus){
                    if(editText.text.toString() != ""){
                        if(!(editText.text.toString().toInt() > 2000 && editText.text.toString().toInt() <= 2030)){
                            editText.setText("")
                            SiiotUtils.makeToast(this@UploadInfoActivity, "구매년도를 입력해주세요!")
                        }
                    }
                }else{
                    editText.setText("")
                }
            }
        })
    }
    fun checkMonth(editText: EditText){
        editText.setOnFocusChangeListener(object : View.OnFocusChangeListener{
            override fun onFocusChange(v: View?, hasFocus: Boolean) {
                if(!hasFocus){
                    if(editText.text.toString() != ""){
                        if(!(editText.text.toString().toInt() > 0 && editText.text.toString().toInt() <= 12)){
                            editText.setText("")
                            SiiotUtils.makeToast(this@UploadInfoActivity, "1월 부터 12월입니다!")
                        }
                    }
                }else{
                    editText.setText("")
                }
            }
        })
    }
}
