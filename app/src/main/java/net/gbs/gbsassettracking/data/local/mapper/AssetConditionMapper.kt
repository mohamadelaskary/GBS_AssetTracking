package net.gbs.gbsassettracking.data.local.mapper

import net.gbs.gbsassettracking.data.local.entity.ConditionEntity
import net.gbs.gbsassettracking.data.remote.dto.AssetConditionDto
import net.gbs.gbsassettracking.data.remote.dto.ConditionDto
import net.gbs.gbsassettracking.domain.model.AssetCondition

fun AssetCondition.toEntity(): ConditionEntity{
    return ConditionEntity(
        conditionId = assetConditionId,
        conditionName = assetConditionName,
    )
}

fun ConditionEntity.toModel(): AssetCondition{
    return AssetCondition(
        assetConditionId = conditionId,
        assetConditionName = conditionName,
    )
}

fun ConditionDto.toModel(): ConditionEntity {
    return ConditionEntity(
        conditionId = conditionId!!,
        conditionName = conditionName!!
    )
}

fun List<ConditionDto>.toModel(): List<ConditionEntity> {
    return map { it.toModel() }
}

