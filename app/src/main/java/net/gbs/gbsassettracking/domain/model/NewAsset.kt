package net.gbs.gbsassettracking.domain.model

data class NewAsset(
    val assetName: String?,
    val assetDescription: String?,
    val locationId: Int?,
    val assetConditionId: Int?,
    val imageUrl: String?,
    val deviceSerialNumber: String?,
    val userId: String?,
    val inventoryOrderId: Int?,
)
