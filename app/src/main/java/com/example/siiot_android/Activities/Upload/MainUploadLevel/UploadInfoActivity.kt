package com.example.siiot_android.Activities.Upload.MainUploadLevel

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.WindowManager
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.siiot_android.MainActivity
import com.example.siiot_android.R
import com.example.siiot_android.Util.*
import com.example.siiot_android.data.domain.CategoryClass
import com.example.siiot_android.data.domain.ColorClass
import com.example.siiot_android.data.domain.SizeClass
import com.example.siiot_android.data.network.HttpCore
import com.google.android.material.bottomsheet.BottomSheetDialog
import kotlinx.android.synthetic.main.activity_upload_info.*
import kotlinx.android.synthetic.main.layout_bottomsheet_bank_picker.view.*
import kotlinx.android.synthetic.main.layout_bottomsheet_bank_picker.view.bottomSheetListTitle
import kotlinx.android.synthetic.main.layout_bottomsheet_category.view.*
import kotlinx.android.synthetic.main.layout_bottomsheet_category.view.bottomSheetListRecyclerview
import retrofit2.Call
import retrofit2.Response
import java.text.DecimalFormat

class UploadInfoActivity : AppCompatActivity() {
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
            onBackPressed()
        }
        uploadInfoTop.tabCloseBtn.setOnClickListener {
            SiiotUtils.backToActivity(this, MainActivity::class.java)
        }

        val id = intent.getIntExtra("productId", NO_CONTENT)
        val receiptImgUrl = intent.getStringExtra("receiptImgUrl")
        val thumbnailImg = intent.getStringExtra("thumbnailImg")
        val productName = intent.getStringExtra("productName")
        val price : Int = intent.getIntExtra("price", NO_CONTENT)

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
            }
        }
        if(price != NO_CONTENT){
            uploadInfoListPrice.text = DecimalFormat("###,###").format(price).toString() + "원"
        }

        uploadInfoAddImgBtn.setOnClickListener {
            val intent = Intent(this, UploadInfoSelectImageActivity::class.java)
            startActivityForResult(intent, 2000)
            overridePendingTransition(R.anim.rightin_activity, R.anim.leftout_activity)
        }

        getWindow().setSoftInputMode(
            WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN
        )
        SiiotUtils.changePriceFormatOnFocusLos(uploadInfoProductPrice)
        SiiotUtils.hideKeyboardOnClickOutside(uploadInfoBox, this)
        uploadInfoProductName.let {
            it.addTextChangedListener(UploadTextWatcher(it))
        }
        uploadInfoProductPrice.let {
            it.addTextChangedListener(UploadTextWatcher(it))
        }
        uploadInfoYear.let {
            it.addTextChangedListener(UploadTextWatcher(it))
        }
        uploadInfoMonth.let {
            it.addTextChangedListener(UploadTextWatcher(it))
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
                                                        selectedCategory = secondCategoryList[position].id
                                                        categoryOK = true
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
                sizeDialogView.bottomSheetListTitle.text = "색상"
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

    }
    fun okToSend():Boolean{
        return nameOK &&priceOK && yearOK && monthOK && categoryOK && colorOK && sizeOK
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
}
