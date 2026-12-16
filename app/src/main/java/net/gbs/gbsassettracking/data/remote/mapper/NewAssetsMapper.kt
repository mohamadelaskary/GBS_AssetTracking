package net.gbs.gbsassettracking.data.remote.mapper

import net.gbs.gbsassettracking.data.remote.dto.NewAssetDto
import net.gbs.gbsassettracking.domain.model.NewAsset

fun NewAsset.toNewAssetDto(): NewAssetDto {
    return NewAssetDto(
        inventoryOrderId = inventoryOrderId,
        userId = userId,
        assetName = assetName,
        assetDescription = assetDescription,
        locationId = locationId,
        conditionId = assetConditionId,
        imageUrl = imageUrl,
        deviceSerialNumber = deviceSerialNumber,
    )
}

fun List<NewAsset>.toModel(): List<NewAssetDto> {
    return this.map { it.toNewAssetDto() }
}


