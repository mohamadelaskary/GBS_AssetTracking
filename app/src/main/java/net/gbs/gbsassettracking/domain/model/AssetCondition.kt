package net.gbs.gbsassettracking.domain.model

data class AssetCondition(
    val assetConditionId: Int,
    val assetConditionName: String,
    val assetConditionDescription: String? = null,
){
    override fun toString(): String {
        return assetConditionName
    }
}