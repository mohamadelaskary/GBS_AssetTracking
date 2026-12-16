package net.gbs.gbsassettracking.data.remote.dto

data class ScannedLocationDto(
    val id: Int,
    val name: String,
    val levelOrder: Int,
    val locationId: Int,
    val breadcrumb: String
)