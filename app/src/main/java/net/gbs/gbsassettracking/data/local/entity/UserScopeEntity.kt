package net.gbs.gbsassettracking.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_scope")

class UserScopeEntity (
    @PrimaryKey
    var locationId              : Int,
    var userId                  : String,
    var scopeRootLevel          : Int,
    var locationConfigurationId : Int,
    var locationLevelName       : String,
    var targetLevel             : Int,
    var breadcrumb              : String,
    var locationCode            : String,
    var inventoryOrderId        : Int,
    var orderNumber             : String
)

