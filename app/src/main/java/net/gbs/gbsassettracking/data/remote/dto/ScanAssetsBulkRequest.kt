package net.gbs.gbsassettracking.data.remote.dto

import com.google.gson.annotations.SerializedName
import net.gbs.gbsassettracking.domain.model.ScannedAsset

data class ScanAssetsBulkRequest (
    @SerializedName("existingAssets" ) var existingAssets : List<ScannedAssetDto> = arrayListOf(),
    @SerializedName("newAssets"      ) var newAssets      : List<NewAssetDto>      = arrayListOf()
)


data class ScannedAssetDto (

    @SerializedName("assetTag"           ) var assetTag           : String,
    @SerializedName("inventoryOrderId"   ) var inventoryOrderId   : Int,
    @SerializedName("userId"             ) var userId             : String,
    @SerializedName("locationId"         ) var locationId         : Int,
    @SerializedName("deviceSerialNumber" ) var deviceSerialNumber : String

)

data class NewAssetDto (

    @SerializedName("inventoryOrderId"   ) var inventoryOrderId   : Int?    = null,
    @SerializedName("userId"             ) var userId             : String? = null,
    @SerializedName("assetName"          ) var assetName          : String? = null,
    @SerializedName("assetDescription"   ) var assetDescription   : String? = null,
    @SerializedName("locationId"         ) var locationId         : Int?    = null,
    @SerializedName("conditionId"        ) var conditionId        : Int?    = null,
    @SerializedName("imageUrl"           ) var imageUrl           : String? = null,
    @SerializedName("deviceSerialNumber" ) var deviceSerialNumber : String? = null

)
