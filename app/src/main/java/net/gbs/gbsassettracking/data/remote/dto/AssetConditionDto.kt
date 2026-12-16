package net.gbs.gbsassettracking.data.remote.dto

data class AssetConditionDto (
    val assetConditionId: Int,
    val assetConditionName: String,
    val assetConditionDescription: String? = null,
)