package net.gbs.gbsassettracking.data.remote.dto

import com.google.gson.Gson
import net.gbs.gbsassettracking.domain.model.ScopeLocation

data class ScopeLocationDto (
     val locationId: Int,
     val breadcrumb: String
)
