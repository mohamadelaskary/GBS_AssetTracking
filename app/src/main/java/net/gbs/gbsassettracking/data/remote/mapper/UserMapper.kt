package net.gbs.gbsassettracking.data.remote.mapper

import net.gbs.gbsassettracking.data.local.entity.UserEntity
import net.gbs.gbsassettracking.data.remote.dto.LoginResponse
import net.gbs.gbsassettracking.data.remote.dto.UserDto
import net.gbs.gbsassettracking.domain.model.InventoryOrder
import net.gbs.gbsassettracking.domain.model.User

fun LoginResponse.toModel(): User {
    return User(
        userId = id,
        userName = userName,
        email = email,
        isMobileAdmin = isMobileAdmin,
        userOrders = userOrders
    )
}

fun UserDto.toInventoryOrder(): InventoryOrder? {
    return if (inventoryOrderId != null && orderNumber != null) {
        InventoryOrder(
            inventoryOrderId = inventoryOrderId!!,
            orderNumber = orderNumber!!
        )
    } else null
}

fun List<UserDto>.toUsers(): List<User> {
    return this
        .groupBy { it.userId }
        .map { (_, userDtos) ->

            val first = userDtos.first()

            User(
                userId = first.userId.orEmpty(),
                userName = first.userName,
                email = first.email,
                isMobileAdmin = first.isMobileAdmin,
                password = first.password,
                userOrders = userDtos.mapNotNull { it.toInventoryOrder() }
            )
        }
}

fun UserDto.toEntity(): UserEntity {
    return UserEntity(
        userId = userId.orEmpty(),
        userName = userName!!,
        email = email,
        isMobileAdmin = isMobileAdmin!!,
        password = password!!,
        inventoryOrderId = inventoryOrderId!!,
        inventoryOrderNumber = orderNumber!!
    )
}

fun List<UserDto>.toEntity(): List<UserEntity>{
    return map { it.toEntity() }
}