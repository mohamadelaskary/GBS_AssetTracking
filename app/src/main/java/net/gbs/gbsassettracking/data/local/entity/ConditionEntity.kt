package net.gbs.gbsassettracking.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "conditions")
data class ConditionEntity(

    @PrimaryKey
    val conditionId: Int,

    val conditionName: String
)