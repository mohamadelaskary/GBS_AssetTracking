package net.gbs.gbsassettracking.domain.model

import com.google.gson.Gson

data class ScopeLocation(
    val locationId: Int,
    val breadcrumb: String
){
    override fun toString(): String {
        return breadcrumb
    }
    fun toJson(): String {
        return Gson().toJson(this)
    }
    companion object{
        fun fromJson(json: String): ScopeLocation {
            return Gson().fromJson(json, ScopeLocation::class.java)
        }
    }
}
