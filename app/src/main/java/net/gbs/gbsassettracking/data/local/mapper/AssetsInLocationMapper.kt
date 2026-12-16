package net.gbs.gbsassettracking.data.local.mapper

import net.gbs.gbsassettracking.data.local.entity.AssetsInLocationLocalDto
import net.gbs.gbsassettracking.data.remote.dto.AssetsInLocationDto
import net.gbs.gbsassettracking.domain.model.AssetsInLocation

fun AssetsInLocationLocalDto.toModel(): AssetsInLocation{
    return AssetsInLocation(
        assetId = assetId,
        assetTag = assetTag,
        assetName =  assetName,
        isScanned = isScanned
    )
}

fun List<AssetsInLocationLocalDto>.toModel():List<AssetsInLocation>{
    return map {it.toModel()}
}