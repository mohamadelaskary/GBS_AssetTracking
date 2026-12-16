package net.gbs.gbsassettracking.data.local.entity

import androidx.annotation.NonNull
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "users")
data class UserEntity (
    @PrimaryKey
    var userId        : String,
    var userName      : String,
    var email         : String?=null,
    var isMobileAdmin : Boolean,
    var password      : String,
    var inventoryOrderId        : Int,
    var inventoryOrderNumber    : String,
)