package com.mondeique.siiot.data.domain

import com.google.gson.annotations.SerializedName

data class TokenClass(
    @SerializedName("token") val token : String,
    @SerializedName("seller_registered") val sellerRegistered : Boolean = false,
    @SerializedName("id") val id : Int,
    @SerializedName("nickname") val nickname : String
)
data class CheckInfoClass(
    @SerializedName("seller_registered") val sellerRegistered: Boolean = false,
    @SerializedName("id") val id : Int
)

data class TempKeyClass(
    @SerializedName("temp_key") var tempKey: String
)

data class ConfirmSMSClass(
    @SerializedName("phone") val phone : String,
    @SerializedName("temp_key") val tempKey : String
)

data class ShoppingMallItem(
    @SerializedName("id") val id : Int,
    @SerializedName("image") val mallImg : String = "https://lh3.googleusercontent.com/proxy/A3lPsBgPUnoSLTiEmHyU2dzUCsx0E0TzWSvougRM9OC1NP8AeyOrPGxJcBaKwPj-sfd9mVK4jyIUaV2dlqyUcRl1_vomEOSLo42xQeC3weTSMhB8TlYOrzyRYG0osCfNrrzCj1MV2pcxRGlGVvvgXH0UGhBksqJurfpkWLo7dXy2Ctu44cmVuh7IKAlxxASIPUgFm3Wzmv4_uliOEk87iOfqq88udFQiu3soLarWC9OfXIQa67Wl8HI2tXBokXoMNGZa4IJdPEbaC1pRACZ368NTGlLzjEJIsTD_QbOisiI0XoBfb0Lsbm1GOIgRJWzKld_b8qcgVuvhb853myXmQ2pWi3cUqQUbMg",
    @SerializedName("name") val name : String,
    @SerializedName("domain") val domain : String? = null,
    var isSelected : Boolean = false
)

data class tempUploadCompleted(
    @SerializedName("id") val id : Int,
    @SerializedName("receipt_image_url") val receiptImgUrl : String? = null,
    @SerializedName("crawl_data") val crawlData : CrawlData
)

data class BannerClass(
    @SerializedName("id") val id : Int,
    @SerializedName("image_url") var imageUrl: String,
    @SerializedName("order") var order : Int
)

data class CrawlData(
    @SerializedName("thumbnail_image_url") val imageUrl : String?,
    @SerializedName("product_name") val name : String?,
    @SerializedName("int_price") val price : Int?
)

data class BankClass(
    @SerializedName("id") val id : Int,
    @SerializedName("bank") val bankName : String
)

data class CategoryClass(
    @SerializedName("id") val id : Int,
    @SerializedName("name") val name : String,
    @SerializedName("child") var child : Boolean = false
)

data class ColorClass(
    @SerializedName("id") val id : Int,
    @SerializedName("color") var color : String,
    @SerializedName("color_code") var colorCode : String
)

data class SizeClass(
    @SerializedName("id") var id : Int,
    @SerializedName("name") var name : String
)

data class S3PresignedUrl(
    @SerializedName("url") var url : String,
    @SerializedName("image_key") var imageKey : String,
    @SerializedName("content_type") var contentType : String,
    @SerializedName("key") var key : String
)
data class ImageUrl(
    @SerializedName("image_url") val image : String
)


data class ProductClass(
    @SerializedName("id") val id : Int,
    @SerializedName("possible_upload") val possibleUpload : Boolean,
    @SerializedName("sold") var sold : Boolean,
    @SerializedName("is_liked") var isLiked : Boolean,
    @SerializedName("thumbnail_image_url") val thumbnailImageUrl : String,
    @SerializedName("int_price") val listPrice: Int?,
    @SerializedName("valid_url") val validUrl : Boolean,
    @SerializedName("age") val age : String,
    @SerializedName("views") val views : Int,
    @SerializedName("like_count") val heartCount: Int,
    @SerializedName("is_receipt") val isReceipt : Boolean,
    @SerializedName("shopping_mall") val shoppingMall : ShoppingMallItem,
    @SerializedName("name") val name : String,
    @SerializedName("price") val price : Int,
    @SerializedName("discount_rate") val discountRate : Float? = null,
    @SerializedName("free_delivery") val freeDelivery : Boolean,
    @SerializedName("content") val description : String,
    @SerializedName("images") val images : ArrayList<ImageUrl>,
    @SerializedName("crawled_images") val crawlImages : ArrayList<ImageUrl>,
    @SerializedName("first_category") val firstCategory : CategoryClass,
    @SerializedName("second_category") val secondCategory : CategoryClass,
    @SerializedName("size") val size : SizeClass,
    @SerializedName("color") val color : ColorClass,
    @SerializedName("purchased_year") val purchasedYear : Int,
    @SerializedName("purchased_month") val purchasedMonth : Int,
    @SerializedName("replies") val replies : ReplyClass?,
    @SerializedName("product_url") val productUrl : String,
    @SerializedName("delivery_policy") val deliveryPolicy : DeliveryClass,
    @SerializedName("seller") val seller : SellerClass,
    @SerializedName("condition") val condition : Int
)

data class ReplyClass(
    @SerializedName("id") val id : Int,
    @SerializedName("nickname") val nickname : String,
    @SerializedName("profile_img") val profileImg : String,
    @SerializedName("age") val age : String,
    @SerializedName("product") val productId : Int,
    @SerializedName("text") val text : String,
    @SerializedName("edit_possible") val editPossible : Boolean,
    @SerializedName("answers") val answer : AnswerClass?
)

data class AnswerClass(
    @SerializedName("id") val id : Int,
    @SerializedName("nickname") val nickname : String,
    @SerializedName("question") val questionId : Int,
    @SerializedName("text") val text : String,
    @SerializedName("age") val age : String
)

data class DeliveryClass(
    @SerializedName("general") val general : Int,
    @SerializedName("mountain") val mountain : Int
)

data class SellerClass(
    @SerializedName("id") val id : Int,
    @SerializedName("profile_img") val profileImg : String,
    @SerializedName("nickname") val name : String,
    @SerializedName("star_rating") val rating : Float
)

data class MainProductClass(
    @SerializedName("id") val id : Int,
    @SerializedName("name") val name : String,
    @SerializedName("thumbnail_image_url") val thumbnailImageUrl: String,
    @SerializedName("price") val price : Int,
    @SerializedName("int_price") val intPrice : Int?,
    @SerializedName("has_receipt") val hasReceipt : Boolean,
    @SerializedName("sold") val sold : Boolean,
    @SerializedName("is_owner") val isOwner : Boolean,
    var onEdit : Boolean = false
)

data class MainRootObject(
    @SerializedName("count") val count : Int,
    @SerializedName("next") val next : Int?,
    @SerializedName("previous") val prev : Int?,
    @SerializedName("results") val results : ArrayList<MainProductClass>
)

data class SearchCategoryClass(
    @SerializedName("name") val name : String,
    @SerializedName("id") val id : Int,
    @SerializedName("count") val count : Int
)

data class SearchMallClass(
    @SerializedName("id") val id : Int,
    @SerializedName("name") val name : String,
    @SerializedName("domain") val domain : String?,
    @SerializedName("image") val image : String,
    @SerializedName("count") val count : Int
)

data class SearchRootObject(
    @SerializedName("shopping_mall_result") val shoppingMallResult : ArrayList<SearchMallClass>,
    @SerializedName("category_result") val categoryResult : ArrayList<SearchCategoryClass>,
    @SerializedName("product_result") val productResult : Int
)

data class StoreItemClass(
    @SerializedName("id") val id : Int,
    @SerializedName("name") val name : String,
    @SerializedName("price") val price : Int,
    @SerializedName("thumbnail_image_url") val thumbnailImageUrl: String,
    @SerializedName("view_count") val viewCount : Int,
    @SerializedName("like_count") val heartCount : Int,
    @SerializedName("sold") val isSold : Boolean,
    @SerializedName("uploaded_at") val uploadedAt : String,
    @SerializedName("is_owner") val isOwner: Boolean
)

data class NoticeListClass(
    @SerializedName("id") val id : Int,
    @SerializedName("title") val title : String,
    @SerializedName("uploaded_at") val uploadedAt: String
)

data class NoticeDetailClass(
    @SerializedName("id") val id : Int,
    @SerializedName("title") val title : String,
    @SerializedName("uploaded_at") val uploadedAt: String,
    @SerializedName("content") val content : String
)

data class NicknameClass(
    @SerializedName("nickname") val nickname: String
)



