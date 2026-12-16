package net.gbs.gbsassettracking.domain.model

data class ScannedLocation (
    val id: Int,
    val name: String,
    val levelOrder: Int,
    val locationId: Int,
    val breadcrumb: String,
)