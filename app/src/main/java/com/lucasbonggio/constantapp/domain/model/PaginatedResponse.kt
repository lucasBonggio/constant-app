package com.lucasbonggio.constantapp.domain.model

import com.google.gson.annotations.SerializedName

data class PaginatedResponse<T>(
    @SerializedName("_embedded")
    val embedded: Embedded<T>? = null,
    @SerializedName("page")
    val page: PageInfo
)

data class Embedded<T>(
    @SerializedName("recordDTOList")
    val records: List<T>? = null
)

data class PageInfo(
    val size: Int,
    val totalElements: Int,
    val totalPages: Int,
    val number: Int
)
