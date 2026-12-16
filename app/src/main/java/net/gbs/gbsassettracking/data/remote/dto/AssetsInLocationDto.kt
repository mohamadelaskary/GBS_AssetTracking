package net.gbs.gbsassettracking.data.remote.dto

import com.google.gson.annotations.SerializedName

data class AssetsInLocationDto (
    @SerializedName("assetId"          ) var assetId          : Int?     = null,
    @SerializedName("assetCode"        ) var assetCode        : String?  = null,
    @SerializedName("assetName"        ) var assetName        : String?  = null,
    @SerializedName("assetDescription" ) var assetDescription : String?  = null,
    @SerializedName("isScanned"        ) var isScanned        : Boolean? = null
)