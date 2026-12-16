package net.gbs.gbsassettracking.data.remote.mapper

import net.gbs.gbsassettracking.data.remote.dto.AssetsInLocationDto
import net.gbs.gbsassettracking.domain.model.AssetsInLocation

fun AssetsInLocationDto.toModel(): AssetsInLocation{
    return AssetsInLocation(
        assetId = assetId!!,
        assetTag = assetCode,
        assetName =  assetName,
        isScanned = isScanned!!
    )
}

fun List<AssetsInLocationDto>.toModel():List<AssetsInLocation>{
    return map {it.toModel()}
}