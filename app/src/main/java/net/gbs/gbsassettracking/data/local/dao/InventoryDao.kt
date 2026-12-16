package net.gbs.gbsassettracking.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.OnConflictStrategy.Companion.REPLACE
import androidx.room.Query
import androidx.room.Update
import net.gbs.gbsassettracking.data.local.entity.AssetEntity
import net.gbs.gbsassettracking.data.local.entity.AssetsInLocationLocalDto
import net.gbs.gbsassettracking.data.local.entity.ConditionEntity
import net.gbs.gbsassettracking.data.local.entity.NewAssetEntity
import net.gbs.gbsassettracking.data.local.entity.ScannedAssetsEntity
import net.gbs.gbsassettracking.data.local.entity.UserEntity
import net.gbs.gbsassettracking.data.local.entity.UserScopeEntity
import net.gbs.gbsassettracking.domain.model.User

@Dao
interface InventoryDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssets(list: List<AssetEntity>)

    @Query("SELECT * FROM assets")
    suspend fun getAssets(): List<AssetEntity>

    @Query("SELECT * FROM assets WHERE assetTag = :assetTag")
    suspend fun getAssetByTag(assetTag: String): AssetEntity?

    @Query("DELETE FROM assets")
    suspend fun clearAssets()



    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConditions(list: List<ConditionEntity>)

    @Query("SELECT * FROM conditions")
    suspend fun getConditions(): List<ConditionEntity>?

    @Query("DELETE FROM conditions")
    suspend fun clearConditions()

    @Insert(onConflict = REPLACE)
    suspend fun insertUser(user: UserEntity)
    @Insert(onConflict = REPLACE)
    suspend fun insertUsers(user: List<UserEntity>)

    @Query("SELECT * FROM users WHERE userName = :userName")
    suspend fun login(userName: String): List<UserEntity>?

    @Insert(onConflict = REPLACE)
    suspend fun insertUserScopes(userScopes: List<UserScopeEntity>)

    @Query("SELECT * FROM user_scope WHERE userId = :userId")
    suspend fun getUserScopes(userId: String): List<UserScopeEntity>?

    @Query("SELECT * FROM user_scope WHERE userId = :userId and targetLevel = :targetLevel")
    suspend fun getUserScopesByLocationTargetLevel(userId: String, targetLevel: Int): List<UserScopeEntity>?
    @Query("SELECT * FROM user_scope WHERE userId = :userId and locationCode = :locationCode")
    suspend fun getUserScopesByLocationCode(userId: String, locationCode: String): UserScopeEntity?
    @Query("Delete from user_scope")
    suspend fun clearLocations()

    @Insert(onConflict = REPLACE)
    suspend fun insertScannedAsset(scannedAsset: ScannedAssetsEntity)
    @Query("Select * from scanned_assets")
    suspend fun getScannedAsset(): List<ScannedAssetsEntity>
    @Query("Select * from scanned_assets where assetTag = :assetTag and userId = :userId")
    suspend fun getScannedAsset(assetTag:String, userId: String): ScannedAssetsEntity
    @Query("Select * from scanned_assets where assetTag = :assetTag")
    suspend fun getScannedAsset(assetTag: String): ScannedAssetsEntity
    @Query("Delete from scanned_assets")
    suspend fun clearScannedAssets()


    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNewAsset(newAsset: NewAssetEntity)

    @Query("Select * from new_assets")
    suspend fun getNewAssets(): List<NewAssetEntity>
    @Query("Delete from new_assets")
    suspend fun clearNewAssets()

    @Query("""
    SELECT
        a.assetId,
        a.assetTag,
        a.assetName,

        sa.assetTag AS scannedAssetTag,

        a.locationId AS assetLocationId,
        sa.locationId AS scannedLocationId,

        CASE
            WHEN sa.assetTag IS NOT NULL THEN 1
            ELSE 0
        END AS isScanned,

        CASE
            WHEN sa.assetTag IS NOT NULL
                 AND a.locationId = sa.locationId
            THEN 1
            ELSE 0
        END AS isInSameLocation

    FROM assets a
    LEFT JOIN scanned_assets sa
        ON a.assetTag = sa.assetTag 

    WHERE a.locationId = :locationId and sa.inventoryOrderId = :inventoryOrderId and sa.assetId = :userId
""")
    suspend fun getAssetsWithScanStatus(
        userId: String,
        inventoryOrderId:Int,
        locationId: Int
    ): List<AssetsInLocationLocalDto>
}