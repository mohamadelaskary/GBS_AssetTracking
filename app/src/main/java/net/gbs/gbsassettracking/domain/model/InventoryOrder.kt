package net.gbs.gbsassettracking.domain.model

import com.google.gson.Gson

data class InventoryOrder (
    val inventoryOrderId: Int,
    val orderNumber: String
){
    fun toJson():String{
        return Gson().toJson(this)
    }
    companion object{
        fun fromJson(json: String):InventoryOrder{
            return Gson().fromJson(json,InventoryOrder::class.java)
        }
    }

    override fun toString(): String {
        return orderNumber
    }
}