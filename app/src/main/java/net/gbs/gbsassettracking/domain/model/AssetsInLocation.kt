package net.gbs.gbsassettracking.domain.model

data class AssetsInLocation (
    val assetId: Int,
    val assetTag: String?,
    val assetName: String?,
    val isScanned: Boolean,
    val isInSameLocation: Boolean = true
)