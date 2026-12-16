package net.gbs.gbsassettracking.data.local.mapper

import net.gbs.gbsassettracking.data.local.entity.NewAssetEntity
import net.gbs.gbsassettracking.data.remote.dto.NewAssetDto
import net.gbs.gbsassettracking.domain.model.NewAsset

fun NewAsset.toNewAssetEntity(): NewAssetEntity{
    return NewAssetEntity(
        assetName = assetName,
        assetDescription = assetDescription,
        locationId = locationId,
        assetConditionId = assetConditionId,
        imageUrl = imageUrl,
        deviceSerialNumber = deviceSerialNumber,
        userId = userId,
        inventoryOrderId = inventoryOrderId,
    )
}

fun NewAssetEntity.toModel(): NewAssetDto{
    return NewAssetDto(
        assetName = assetName,
        assetDescription = assetDescription,
        locationId = locationId,
        conditionId = assetConditionId,
        imageUrl = imageUrl,
        deviceSerialNumber = deviceSerialNumber,
        userId = userId,
        inventoryOrderId = inventoryOrderId,
    )
}

fun List<NewAssetEntity>.toModel(): List<NewAssetDto>{
    return this.map { it.toModel() }
}

fun List<NewAssetEntity>.toRows(): List<List<String>>{
    return this.map { it.toRow() }
}