package net.gbs.gbsassettracking.domain.repository

import kotlinx.coroutines.flow.Flow
import net.gbs.gbsassettracking.data.local.entity.AssetEntity
import net.gbs.gbsassettracking.data.local.entity.ConditionEntity
import net.gbs.gbsassettracking.data.local.entity.NewAssetEntity
import net.gbs.gbsassettracking.data.local.entity.ScannedAssetsEntity
import net.gbs.gbsassettracking.data.local.entity.UserEntity
import net.gbs.gbsassettracking.data.local.entity.UserScopeEntity
import net.gbs.gbsassettracking.data.remote.dto.BaseResponse
import net.gbs.gbsassettracking.data.remote.dto.InventoryOrderDataForBulkScanResponse
import net.gbs.gbsassettracking.data.remote.dto.LoginResponse
import net.gbs.gbsassettracking.data.remote.dto.ScanAssetResponseDto
import net.gbs.gbsassettracking.data.remote.dto.ScannedAssetDto
import net.gbs.gbsassettracking.data.remote.dto.ScannedLocationDto
import net.gbs.gbsassettracking.data.remote.dto.ScopeLocationDto
import net.gbs.gbsassettracking.data.remote.dto.ScopeStructureResponse
import net.gbs.gbsassettracking.data.remote.dto.UserDto
import net.gbs.gbsassettracking.domain.model.Asset
import net.gbs.gbsassettracking.domain.model.AssetCondition
import net.gbs.gbsassettracking.domain.model.AssetsInLocation
import net.gbs.gbsassettracking.domain.model.DataResult
import net.gbs.gbsassettracking.domain.model.LocationLevel
import net.gbs.gbsassettracking.domain.model.NewAsset
import net.gbs.gbsassettracking.domain.model.ScannedAsset
import net.gbs.gbsassettracking.domain.model.ScannedLocation
import net.gbs.gbsassettracking.domain.model.ScopeLocation
import net.gbs.gbsassettracking.domain.model.User
import net.gbs.gbsassettracking.data.remote.dto.*
import net.gbs.gbsassettracking.domain.model.*
import okhttp3.MultipartBody
import retrofit2.Response

interface Repository {
    suspend fun testConnection(): Response<BaseResponse<String>>

    suspend fun login(
        username: String,
        password: String,
        isOnline: Boolean
    ): DataResult<User>

    suspend fun getOrderScopeLocationsStructure(
        inventoryOrderId: Int,
        userId: String,
        isOnline: Boolean,
    ): DataResult<List<LocationLevel>>

    suspend fun getOrderScopeLocations(
        inventoryOrderId: Int,
        userId: String,
        targetLevel: Int,
        isOnline: Boolean,
    ): DataResult<List<ScopeLocation>>

    suspend fun getScannedLocation(
        inventoryOrderId: Int,
        userId: String,
        locationCode: String,
        isOnline: Boolean
    ): DataResult<ScannedLocation>

    suspend fun scanAsset(
        request: ScannedAssetDto,
        isOnline: Boolean,
    ): DataResult<ScannedAsset>
    suspend fun getAssetConditions(isOnline: Boolean):
            DataResult<List<AssetCondition>>

    suspend fun updateScannedAssetCondition(
        inventoryScanId: Int?,
        userId: String,
        conditionId: Int,
        isOnline: Boolean,
        assetTag:String
    ): DataResult<String?>

    suspend fun updateScannedAssetImage(
        image: MultipartBody.Part,
        inventoryScanId: Int,
        userId: String,
        assetId: Int
    ): Response<BaseResponse<String>>

    suspend fun getInventoryOrderDataForBulkScan(
        inventoryOrderId: Int,
        userId: String,
    ): Flow<DataResult<Int>>

    suspend fun getMobileAdminUsers(): DataResult<List<UserDto>>

    suspend fun saveUsersToLocalDatabase(users: List<UserEntity>) : DataResult<Unit>

    suspend fun exportScannedAssetsOnline(): DataResult<String>
    suspend fun getScannedAssets(): DataResult<List<ScannedAssetsEntity>>
    suspend fun getNewAsset(): DataResult<List<NewAssetEntity>>
    suspend fun addNewAsset(
        newAsset: NewAsset,
        isOnline: Boolean,
    ): DataResult<String>

    suspend fun saveAssetsData(assetsList: List<AssetEntity>): DataResult<String>
    suspend fun saveAssetConditionsData(conditionsList: List<ConditionEntity>): DataResult<String>
    suspend fun saveLocationsData(locationsList: List<UserScopeEntity>): DataResult<String>
    suspend fun getAssetsInLocation(inventoryOrderId:Int,userId:String,locationId:Int,isOnline: Boolean): DataResult<List<AssetsInLocation>>

    suspend fun getTransferableAssets(search: String?): DataResult<List<TransferableAsset>>
    suspend fun getLocations(search: String?): DataResult<List<LocationModel>>
    suspend fun submitAssetTransferRequest(request: SubmitAssetTransferRequestDto): DataResult<ApprovalRequest>
    suspend fun resubmitAssetTransferRequest(request: ResubmitAssetTransferRequestDto): DataResult<ApprovalRequest>
    suspend fun approveRequest(request: ApproveRequestDto): DataResult<ApprovalRequest>
    suspend fun rejectRequest(request: RejectRequestDto): DataResult<ApprovalRequest>
    suspend fun cancelRequest(request: CancelRequestDto): DataResult<ApprovalRequest>
    suspend fun getMyPendingApprovals(): DataResult<List<ApprovalRequest>>
    suspend fun getMyRequests(request: GetMyRequestsDto): DataResult<List<ApprovalRequest>>
    suspend fun getRequestDetails(requestId: Int): DataResult<ApprovalRequest>
}

