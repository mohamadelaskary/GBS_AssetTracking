package net.gbs.gbsassettracking.data.remote.mapper

import net.gbs.gbsassettracking.data.remote.dto.LocationLevelDto
import net.gbs.gbsassettracking.data.remote.dto.ScannedLocationDto
import net.gbs.gbsassettracking.data.remote.dto.ScopeLocationDto
import net.gbs.gbsassettracking.domain.model.LocationLevel
import net.gbs.gbsassettracking.domain.model.ScannedLocation
import net.gbs.gbsassettracking.domain.model.ScopeLocation

fun ScopeLocationDto.toModel(): ScopeLocation{
    return ScopeLocation(
        locationId = locationId,
        breadcrumb = breadcrumb
    )
}

fun List<ScopeLocationDto>.toModel(): List<ScopeLocation>{
    return map { it.toModel() }
}

fun LocationLevelDto.toModel(): LocationLevel{
    return LocationLevel(
        id = id,
        name = name,
        levelOrder = levelOrder
    )
}

fun List<LocationLevelDto>.toLocationLevels(): List<LocationLevel>{
    return map { it.toModel() }
}

fun ScannedLocationDto.toModel(): ScannedLocation {
    return ScannedLocation(
        id = id,
        name = name,
        levelOrder = levelOrder,
        locationId = locationId,
        breadcrumb = breadcrumb
    )
}
