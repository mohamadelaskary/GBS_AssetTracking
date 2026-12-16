package net.gbs.gbsassettracking.data.remote.mapper

import net.gbs.gbsassettracking.data.remote.dto.AssetConditionDto
import net.gbs.gbsassettracking.domain.model.AssetCondition

fun AssetConditionDto.toModel(): AssetCondition {
    return AssetCondition(
        assetConditionId = assetConditionId,
        assetConditionName = assetConditionName,
        assetConditionDescription = assetConditionDescription
    )
}

fun List<AssetConditionDto>.toModel(): List<AssetCondition> {
    return map { it.toModel() }
}