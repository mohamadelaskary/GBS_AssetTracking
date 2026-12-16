package net.gbs.gbsassettracking.data.remote.dto

import com.google.gson.annotations.SerializedName
import net.gbs.gbsassettracking.data.local.entity.AssetEntity
import net.gbs.gbsassettracking.data.local.entity.ConditionEntity
import net.gbs.gbsassettracking.data.local.entity.UserScopeEntity

data class InventoryOrderDataForBulkScanResponse (
    @SerializedName("users"      ) var users      : ArrayList<UserDto>      = arrayListOf(),
    @SerializedName("assets"     ) var assets     : ArrayList<AssetDto>     = arrayListOf(),
    @SerializedName("conditions" ) var conditions : ArrayList<ConditionDto> = arrayListOf(),
    @SerializedName("userScopes" ) var userScopes : ArrayList<UserScopeDto> = arrayListOf()
)

data class UserScopeDto (
    @SerializedName("userId"                  ) var userId                  : String? = null,
    @SerializedName("scopeRootLevel"          ) var scopeRootLevel          : Int?    = null,
    @SerializedName("locationConfigurationId" ) var locationConfigurationId : Int?    = null,
    @SerializedName("locationLevelName"       ) var locationLevelName       : String? = null,
    @SerializedName("targetLevel"             ) var targetLevel             : Int?    = null,
    @SerializedName("locationId"              ) var locationId              : Int?    = null,
    @SerializedName("breadcrumb"              ) var breadcrumb              : String? = null,
    @SerializedName("locationCode"            ) var locationCode            : String? = null,
    @SerializedName("inventoryOrderId"        ) var inventoryOrderId        : Int?    = null,
    @SerializedName("orderNumber"             ) var orderNumber             : String? = null

)

data class ConditionDto (
    @SerializedName("conditionId"   ) var conditionId   : Int?    = null,
    @SerializedName("conditionName" ) var conditionName : String? = null
)

data class AssetDto (
    @SerializedName("assetId"          ) var assetId          : Int?    = null,
    @SerializedName("assetTag"         ) var assetTag         : String? = null,
    @SerializedName("assetName"        ) var assetName        : String? = null,
    @SerializedName("assetDescription" ) var assetDescription : String? = null,
    @SerializedName("assetCategory"    ) var assetCategory    : String? = null,
    @SerializedName("locationId"       ) var locationId       : Int?    = null,
    @SerializedName("locationCode"     ) var locationCode     : String? = null,
    @SerializedName("locationName"     ) var locationName     : String? = null,
    @SerializedName("assetConditionId" ) var assetConditionId : Int?    = null,
    @SerializedName("assetCondition"   ) var assetCondition   : String? = null,
    @SerializedName("ownerId"          ) var ownerId          : String? = null,
    @SerializedName("owner"            ) var owner            : String? = null,
    @SerializedName("assetType"        ) var assetType        : String? = null,
    @SerializedName("imageUrl"         ) var imageUrl         : String? = null

)


data class UserDto (
    @SerializedName("userId"        ) var userId        : String?  = null,
    @SerializedName("userName"      ) var userName      : String?  = null,
    @SerializedName("email"         ) var email         : String?  = null,
    @SerializedName("isMobileAdmin" ) var isMobileAdmin : Boolean? = null,
    @SerializedName("password"      ) var password      : String?  = null,
    @SerializedName("inventoryOrderId" ) var inventoryOrderId : Int?     = null,
    @SerializedName("orderNumber"      ) var orderNumber      : String?  = null,
)
