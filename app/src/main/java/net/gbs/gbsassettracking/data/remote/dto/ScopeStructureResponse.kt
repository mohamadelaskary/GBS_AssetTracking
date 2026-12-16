package net.gbs.gbsassettracking.data.remote.dto

import net.gbs.gbsassettracking.domain.model.LocationLevel
import net.gbs.gbsassettracking.domain.model.ScopeRootLocation

data class ScopeStructureResponse(
    val locationLevels: List<LocationLevelDto>,
    val scopeRootLocations: List<ScopeRootLocation>
)



