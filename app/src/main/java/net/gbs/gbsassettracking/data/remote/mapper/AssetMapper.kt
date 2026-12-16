package net.gbs.gbsassettracking.data.remote.mapper

import net.gbs.gbsassettracking.data.remote.dto.ScanAssetResponseDto
import net.gbs.gbsassettracking.domain.model.Asset
import net.gbs.gbsassettracking.domain.model.ScannedAsset

fun ScanAssetResponseDto.toModel(): ScannedAsset{
    return ScannedAsset(
            inventoryScanId = inventoryScanId,
            assetData = Asset(
            assetId = assetId,
            assetTag = assetTag,
            assetName = assetName,
            assetDescription = assetDescription,
            assetCategory = assetCategory,
            assetConditionId = assetConditionId,
            assetCondition = assetCondition,
            ownerId = ownerId,
            owner = owner,
            assetType = assetType,
                imageUrl = imageUrl,
        )
    )
}
