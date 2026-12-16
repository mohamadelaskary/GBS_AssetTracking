package net.gbs.gbsassettracking.domain.model

data class LocationLevel(
    val id: Int,
    val name: String,
    val levelOrder: Int
){
    override fun toString(): String {
        return name
    }
}