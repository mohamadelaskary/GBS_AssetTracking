package net.gbs.gbsassettracking.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import net.gbs.gbsassettracking.data.local.dao.InventoryDao
import net.gbs.gbsassettracking.data.local.entity.AssetEntity
import net.gbs.gbsassettracking.data.local.entity.ConditionEntity
import net.gbs.gbsassettracking.data.local.entity.NewAssetEntity
import net.gbs.gbsassettracking.data.local.entity.ScannedAssetsEntity
import net.gbs.gbsassettracking.data.local.entity.UserEntity
import net.gbs.gbsassettracking.data.local.entity.UserScopeEntity

@Database(
    entities = [
        AssetEntity::class,
        ConditionEntity::class,
        UserEntity::class,
        UserScopeEntity::class,
        ScannedAssetsEntity::class,
        NewAssetEntity::class
    ],
    version = 4
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun inventoryDao(): InventoryDao
}