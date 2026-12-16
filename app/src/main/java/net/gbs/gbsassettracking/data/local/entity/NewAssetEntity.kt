package net.gbs.gbsassettracking.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "new_assets")
data class NewAssetEntity (
    @PrimaryKey(autoGenerate = true)
    val assetId: Int = 0,
    val assetName: String?,
    val assetDescription: String?,
    val locationId: Int?,
    val assetConditionId: Int?,
    val imageUrl: String?,
    val deviceSerialNumber: String?,
    val userId: String?,
    val inventoryOrderId: Int?,
){
    fun toRow(): List<String> {
        return listOf(
            inventoryOrderId.toString(),
            userId ?: "",
            assetName ?: "",
            assetDescription ?: "",
            locationId.toString(),
            assetConditionId.toString(),
            imageUrl ?: "",
            deviceSerialNumber ?: "",
        )
    }
}