package net.gbs.gbsassettracking.data.local.mapper

import net.gbs.gbsassettracking.data.local.entity.UserEntity
import net.gbs.gbsassettracking.domain.model.InventoryOrder
import net.gbs.gbsassettracking.domain.model.User

fun List<UserEntity>.toModel(): User? =
    firstOrNull()?.let { first ->
        User(
            userId = first.userId,
            userName = first.userName,
            email = first.email,
            isMobileAdmin = first.isMobileAdmin,
            userOrders = map {
                InventoryOrder(
                    inventoryOrderId = it.inventoryOrderId,
                    orderNumber = it.inventoryOrderNumber
                )
            }
        )
    }
