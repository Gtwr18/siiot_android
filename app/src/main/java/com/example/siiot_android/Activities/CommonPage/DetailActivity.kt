package com.example.siiot_android.Activities.CommonPage

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.siiot_android.R
import com.example.siiot_android.data.domain.ProductClass
import com.example.siiot_android.data.network.HttpCore
import retrofit2.Call
import retrofit2.Response

class DetailActivity : AppCompatActivity() {
    val NO_ID = -100

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)
        val id = intent.getIntExtra("id", NO_ID)
        if(id != NO_ID){
            HttpCore.service.getProductDetail(id).enqueue(object : retrofit2.Callback<ProductClass>{
                override fun onFailure(call: Call<ProductClass>, t: Throwable) {
                    t.printStackTrace()
                }

                override fun onResponse(
                    call: Call<ProductClass>,
                    response: Response<ProductClass>
                ) {
                    if(response.isSuccessful){
                        val data = response.body()!!
//                        Glide.with(this@DetailActivity)
//                            .load(data)
                    }
                }
            })
        }

    }
}
