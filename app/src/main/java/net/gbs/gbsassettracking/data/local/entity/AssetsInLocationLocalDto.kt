package net.gbs.gbsassettracking.data.local.entity

data class AssetsInLocationLocalDto(
    val assetId: Int,
    val assetTag: String?,
    val assetName: String?,
    val isScanned: Boolean,
    val isInSameLocation: Boolean
)
