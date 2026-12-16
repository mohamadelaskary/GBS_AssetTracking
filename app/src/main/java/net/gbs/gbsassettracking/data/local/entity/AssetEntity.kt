package net.gbs.gbsassettracking.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "assets")
data class AssetEntity(

    @PrimaryKey
    val assetId: Int,
    val assetTag: String?,
    val assetName: String?,
    val assetDescription: String?,
    val assetCategory: String?,
    val locationId: Int?,
    val locationCode: String?,
    val locationName: String?,
    val assetConditionId: Int?,
    val assetCondition: String?,
    val ownerId: String?,
    val owner: String?,
    val assetType: String?,
    val imageUrl: String?
)