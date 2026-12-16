package net.gbs.gbsassettracking.data.local.mapper

import net.gbs.gbsassettracking.data.local.entity.UserScopeEntity
import net.gbs.gbsassettracking.data.remote.dto.UserScopeDto
import net.gbs.gbsassettracking.domain.model.LocationLevel
import net.gbs.gbsassettracking.domain.model.ScannedLocation
import net.gbs.gbsassettracking.domain.model.ScopeLocation

fun UserScopeEntity.toLocationLevel(): LocationLevel{
    return LocationLevel(
        id = locationId,
        levelOrder = targetLevel,
        name = locationLevelName,
    )
}

fun List<UserScopeEntity>.toLocationLevels() =
    distinctBy { it.locationConfigurationId }
        .map { it.toLocationLevel() }


fun UserScopeEntity.toScopeLocation(): ScopeLocation{
    return ScopeLocation(
        locationId = locationId,
        breadcrumb = breadcrumb,
    )
}
fun List<UserScopeEntity>.toModel(): List<ScopeLocation>{
    return map { it.toScopeLocation() }
}


fun UserScopeEntity.toScannedLocation(): ScannedLocation{
    return ScannedLocation(
        id = locationId,
        name = locationLevelName,
        levelOrder = targetLevel,
        locationId = locationId,
        breadcrumb = breadcrumb,
    )
}

fun UserScopeDto.toModel(): UserScopeEntity{
    return UserScopeEntity(
        userId = userId!!,
        scopeRootLevel = scopeRootLevel!!,
        locationConfigurationId = locationConfigurationId!!,
        locationLevelName = locationLevelName!!,
        targetLevel = targetLevel!!,
        locationId = locationId!!,
        breadcrumb = breadcrumb!!,
        locationCode = locationCode!!,
        inventoryOrderId = inventoryOrderId!!,
        orderNumber = orderNumber!!
    )
}

fun List<UserScopeDto>.toUserScopeEntity(): List<UserScopeEntity>{
    return map { it.toModel() }
}



