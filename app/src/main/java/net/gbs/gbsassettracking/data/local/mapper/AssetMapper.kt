package net.gbs.gbsassettracking.data.local.mapper

import net.gbs.gbsassettracking.data.local.entity.AssetEntity
import net.gbs.gbsassettracking.data.local.entity.ScannedAssetsEntity
import net.gbs.gbsassettracking.data.remote.dto.AssetDto
import net.gbs.gbsassettracking.data.remote.dto.ScannedAssetDto
import net.gbs.gbsassettracking.domain.model.Asset
import net.gbs.gbsassettracking.domain.model.ScannedAsset

fun Asset.toEntity(): AssetEntity {
    return AssetEntity(
        assetId = assetId,
        assetTag = assetTag,
        assetName = assetName,
        assetDescription = assetDescription,
        assetCategory = assetCategory,
        locationId = locationId,
        locationCode = locationCode,
        locationName = locationName,
        assetConditionId = assetConditionId,
        assetCondition = assetCondition,
        ownerId = ownerId,
        owner = owner,
        assetType = assetType,
        imageUrl = imageUrl
    )
}

fun AssetEntity.toModel(): Asset {
    return Asset(
        assetId = assetId,
        assetTag = assetTag,
        assetName = assetName,
        assetDescription = assetDescription,
        assetCategory = assetCategory,
        locationId = locationId,
        locationCode = locationCode,
        locationName = locationName,
        assetConditionId = assetConditionId,
        assetCondition = assetCondition,
        ownerId = ownerId,
        owner = owner,
        assetType = assetType,
        imageUrl = imageUrl
    )
}

fun AssetDto.toModel(): AssetEntity {
    return AssetEntity(
        assetId = assetId!!,
        assetTag = assetTag,
        assetName = assetName,
        assetDescription = assetDescription,
        assetCategory = assetCategory,
        locationId = locationId,
        locationCode = locationCode,
        locationName = locationName,
        assetConditionId = assetConditionId,
        assetCondition = assetCondition,
        ownerId = ownerId,
        owner = owner,
        assetType = assetType,
        imageUrl = imageUrl
    )
}
fun List<AssetDto>.toModel(): List<AssetEntity> {
    return map { it.toModel() }
}
fun ScannedAssetsEntity.toModel(): ScannedAsset {
    return ScannedAsset(
        assetData = Asset(
            assetId = assetId!!,
            assetTag = assetTag,
            assetName = assetName,
            assetDescription = assetDescription,
            assetCategory = assetCategory,
            locationId = locationId,
            locationCode = locationCode,
            locationName = locationName,
            assetConditionId = assetConditionId,
            assetCondition = assetCondition,
            ownerId = ownerId,
            owner = owner,
            assetType =assetType,
            imageUrl = imageUrl
        )
    )
}

fun ScannedAssetsEntity.toDto(): ScannedAssetDto {
    return ScannedAssetDto(
        assetTag = assetTag,
        inventoryOrderId = inventoryOrderId,
        userId = userId,
        locationId = locationId!!,
        deviceSerialNumber = deviceSerialNumber
    )
}
fun List<ScannedAssetsEntity>.toScannedAssetsDto(): List<ScannedAssetDto> {
    return map { it.toDto() }
}

fun List<ScannedAssetsEntity>.toRows() : List<List<String>> {
    return map { it.toList() }
}