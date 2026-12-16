package net.gbs.gbsassettracking.data.remote.dto

import net.gbs.gbsassettracking.domain.model.InventoryOrder

data class LoginResponse(
    val id: String,
    val userName: String,
    val email: String,
    val isMobileAdmin: Boolean,
    val userOrders: List<InventoryOrder>,
    val accessToken: String?,
    val tokenType: String?,
    val expiresAt: String?
)

