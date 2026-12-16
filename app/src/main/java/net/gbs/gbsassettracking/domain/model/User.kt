package net.gbs.gbsassettracking.domain.model

data class User (
    var userId: String,
    var userName: String?=null,
    var email: String?=null,
    var isMobileAdmin: Boolean?=null,
    var password: String? = null,
    val userOrders: List<InventoryOrder>
)