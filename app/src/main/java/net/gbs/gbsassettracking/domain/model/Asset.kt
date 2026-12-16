package net.gbs.gbsassettracking.domain.model

import com.google.gson.annotations.SerializedName

data class Asset(
    var assetId          : Int,
    var assetTag         : String? = null,
    var assetName        : String? = null,
    var assetDescription : String? = null,
    var assetCategory    : String? = null,
    var locationId       : Int?    = null,
    var locationCode     : String? = null,
    var locationName     : String? = null,
    var assetConditionId : Int?    = null,
    var assetCondition   : String? = null,
    var ownerId          : String? = null,
    var owner            : String? = null,
    var assetType        : String? = null,
    var imageUrl         : String? = null
)