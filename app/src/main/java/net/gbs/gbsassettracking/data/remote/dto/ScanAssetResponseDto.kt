package net.gbs.gbsassettracking.data.remote.dto

data class ScanAssetResponseDto (
    val assetId: Int,
    val assetTag: String,
    val assetName: String,
    val assetDescription: String,
    val assetCategory: String,
    val assetConditionId: Int,
    val assetCondition: String,
    val ownerId: String?,
    val owner: String,
    val assetType: String,
    val imageUrl: String?,
    val notes: String?,
    val inventoryScanId: Int,
    val scannedBy: String,
    val scannedAt: String,
    val scannedLocation: String
)
