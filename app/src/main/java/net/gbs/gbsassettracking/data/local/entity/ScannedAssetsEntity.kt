package net.gbs.gbsassettracking.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
@Entity(tableName = "scanned_assets")
data class ScannedAssetsEntity(
    @PrimaryKey
    val assetTag: String,
    val inventoryOrderId: Int,
    val userId: String,
    val newLocationId: Int,
    val deviceSerialNumber: String,

    var newAssetConditionId: Int? = null,
    val imageUrl: String? = null,
    var assetId: Int? = null,
    var assetName: String? = null,
    var assetDescription: String? = null,
    var assetCategory: String? = null,
    val locationId: Int? = null,
    val locationCode: String? = null,
    val locationName: String? = null,
    var assetConditionId: Int? = null,
    var assetCondition: String? = null,
    var ownerId: String? = null,
    var owner: String? = null,
    var assetType: String? = null,
){
    fun toList(): List<String> {
        return listOf(
            assetTag,
            inventoryOrderId.toString(),
            userId,
            newLocationId.toString(),
            deviceSerialNumber,
            assetConditionId.toString(),
            imageUrl ?: "",
        )
    }
}