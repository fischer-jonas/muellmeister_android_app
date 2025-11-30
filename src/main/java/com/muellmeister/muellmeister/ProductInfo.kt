package com.muellmeister.muellmeister

data class ProductInfo(
    val error: Int,
    val asin: String,
    val name: String,
    val detailName: String,
    val vendor: String,
    val mainCategory: String,
    val subCategory: String,
    val mainCategoryNumber: Int,
    val subCategoryNumber: Int,
    val contents: Int,
    val pack: Int,
    val origin: String,
    val description: String,
    val nameEn: String,
    val detailNameEn: String,
    val descriptionEn: String,
    val validated: String
)

data class PackagingInfo(
    val plastic: Boolean,
    val composite: Boolean,
    val paper: Boolean,
    val glass: Boolean,
    val metal: Boolean,
    val unpacked: Boolean,
    val plasticFree: Boolean,
    val overlyPackaged: Boolean,
    val appropriatelyPackaged: Boolean,
    val reusablePackaging: Boolean
)
