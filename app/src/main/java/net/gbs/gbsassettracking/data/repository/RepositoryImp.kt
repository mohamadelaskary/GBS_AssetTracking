package net.gbs.gbsassettracking.data.repository



import android.content.Context
import android.content.ContentValues.TAG
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import net.gbs.gbsassettracking.R
import net.gbs.gbsassettracking.data.local.BaseUrlManager
import net.gbs.gbsassettracking.data.local.dao.InventoryDao
import net.gbs.gbsassettracking.data.local.entity.AssetEntity
import net.gbs.gbsassettracking.data.local.entity.ConditionEntity
import net.gbs.gbsassettracking.data.local.entity.NewAssetEntity
import net.gbs.gbsassettracking.data.local.entity.ScannedAssetsEntity
import net.gbs.gbsassettracking.data.local.entity.UserEntity
import net.gbs.gbsassettracking.data.local.entity.UserScopeEntity
import net.gbs.gbsassettracking.data.local.mapper.toDto
import net.gbs.gbsassettracking.data.local.mapper.toLocationLevel
import net.gbs.gbsassettracking.data.local.mapper.toLocationLevels
import net.gbs.gbsassettracking.data.local.mapper.toModel
import net.gbs.gbsassettracking.data.local.mapper.toNewAssetEntity
import net.gbs.gbsassettracking.data.local.mapper.toScannedAssetsDto
import net.gbs.gbsassettracking.data.local.mapper.toScannedLocation
import net.gbs.gbsassettracking.data.local.mapper.toScopeLocation
import net.gbs.gbsassettracking.data.remote.ApiService
import net.gbs.gbsassettracking.data.remote.dto.BaseResponse
import net.gbs.gbsassettracking.data.remote.dto.InventoryOrderDataForBulkScanResponse
import net.gbs.gbsassettracking.data.remote.dto.ScanAssetResponseDto
import net.gbs.gbsassettracking.data.remote.dto.ScanAssetsBulkRequest
import net.gbs.gbsassettracking.data.remote.dto.ScannedAssetDto
import net.gbs.gbsassettracking.data.remote.dto.ScannedLocationDto
import net.gbs.gbsassettracking.data.remote.dto.ScopeLocationDto
import net.gbs.gbsassettracking.data.remote.dto.ScopeStructureResponse
import net.gbs.gbsassettracking.data.remote.dto.UserDto
import net.gbs.gbsassettracking.data.remote.mapper.toLocationLevels
import net.gbs.gbsassettracking.data.remote.mapper.toModel
import net.gbs.gbsassettracking.data.remote.mapper.toNewAssetDto
import net.gbs.gbsassettracking.data.remote.mapper.toUsers
import net.gbs.gbsassettracking.domain.model.Asset
import net.gbs.gbsassettracking.domain.model.AssetCondition
import net.gbs.gbsassettracking.domain.model.AssetsInLocation
import net.gbs.gbsassettracking.domain.model.DataResult
import net.gbs.gbsassettracking.domain.model.LocationLevel
import net.gbs.gbsassettracking.domain.model.NewAsset
import net.gbs.gbsassettracking.domain.model.ResponseMessage
import net.gbs.gbsassettracking.domain.model.ScannedAsset
import net.gbs.gbsassettracking.domain.model.ScannedLocation
import net.gbs.gbsassettracking.domain.model.ScopeLocation
import net.gbs.gbsassettracking.domain.model.User
import net.gbs.gbsassettracking.data.remote.dto.*
import net.gbs.gbsassettracking.domain.model.*
import net.gbs.gbsassettracking.domain.repository.Repository
import net.gbs.gbsassettracking.tools.ExcelFileManager
import net.gbs.gbsassettracking.tools.ResponseDataHandler
import okhttp3.MultipartBody
import retrofit2.Response
import javax.inject.Inject

class RepositoryImp @Inject constructor(
    private val apiService: ApiService,
    private val inventoryDao: InventoryDao,
    @ApplicationContext private val context: Context
) : Repository {
    override suspend fun testConnection(): Response<BaseResponse<String>> {
        return apiService.testConnection()
    }

    override suspend fun login(
        username: String,
        password: String,
        isOnline: Boolean,
    ): DataResult<User> {
        return if (isOnline) {
            val handler = ResponseDataHandler()
            handler(
                apiCall = {apiService.login(username, password)},
                mapper = { loginResponse ->
                    if (!loginResponse.accessToken.isNullOrEmpty()) {
                        BaseUrlManager.saveAccessToken(context, loginResponse.accessToken)
                    }
                    loginResponse.toModel()
                }
            )
        } else {
            val user = inventoryDao.login(username)?.toModel()
                ?: return DataResult.Error(message = ResponseMessage.Resource(R.string.wrong_username))
            if (user.password != password)
                 DataResult.Error(message = ResponseMessage.Resource(R.string.wrong_password))
             DataResult.Success(
                data = user,
                message = ResponseMessage.Resource(R.string.login_successful)
            )
        }
    }


    override suspend fun getOrderScopeLocationsStructure(
        inventoryOrderId: Int,
        userId: String,
        isOnline: Boolean
    ): DataResult<List<LocationLevel>>  {
        return if (isOnline) {
            val handler = ResponseDataHandler()
            handler(
                apiCall = { apiService.getOrderScopeLocationsStructure(inventoryOrderId, userId) },
                mapper = { it.locationLevels.toLocationLevels() }
            )
        } else {
            val locationLevels = inventoryDao.getUserScopes(userId)
            if (!locationLevels.isNullOrEmpty()) {
                DataResult.Success(
                    data = locationLevels.toLocationLevels() ,
                    message = null
                )
            } else {
                DataResult.Error(
                    message = ResponseMessage.Resource(R.string.no_location_levels_found)
                )
            }

        }
    }

    override suspend fun getOrderScopeLocations(
        inventoryOrderId: Int,
        userId: String,
        targetLevel: Int,
        isOnline: Boolean
    ): DataResult<List<ScopeLocation>> {
        return if (isOnline){
            val handler = ResponseDataHandler()
            handler(
                apiCall = { apiService.getOrderScopeLocations(inventoryOrderId, userId, targetLevel) },
                mapper = {
                    it.toModel()
                }
            )
        } else {
            val scopeLocations = inventoryDao.getUserScopesByLocationTargetLevel(userId, targetLevel)
            if (!scopeLocations.isNullOrEmpty()) {
                DataResult.Success(
                    data = scopeLocations.toModel(),
                    message = null
                )
            } else {
                DataResult.Error(
                    message = ResponseMessage.Resource(R.string.no_location_levels_found)
                )
            }
        }
    }

    override suspend fun getScannedLocation(
        inventoryOrderId: Int,
        userId: String,
        locationCode: String,
        isOnline: Boolean,
    ): DataResult<ScannedLocation> {
        return if (isOnline) {
            val handler = ResponseDataHandler()
            handler(
                apiCall = { apiService.getScannedLocation(inventoryOrderId, userId, locationCode) },
                mapper = { it.toModel() }
            )
        } else {
            val scopeLocation = inventoryDao.getUserScopesByLocationCode(userId, locationCode)
            if (scopeLocation != null) {
                DataResult.Success(
                    data = scopeLocation.toScannedLocation(),
                    message = null
                )
            } else {
                DataResult.Error(
                    message = ResponseMessage.Resource(R.string.wrong_location_code)
                )
            }
        }

    }

    override suspend fun scanAsset(
        request: ScannedAssetDto,
        isOnline: Boolean,
    ): DataResult<ScannedAsset> {
        return if (isOnline){
            val handler = ResponseDataHandler()
            handler(
                apiCall = {apiService.scanAsset(request) },
                mapper = { it.toModel() }
            )
        } else {
            val assetData = inventoryDao.getAssetByTag(request.assetTag)
            var assetEntity: ScannedAssetsEntity? = null
            if (assetData != null) {
                assetEntity = ScannedAssetsEntity(
                    assetTag = request.assetTag,
                    inventoryOrderId = request.inventoryOrderId,
                    userId = request.userId,
                    newLocationId = request.locationId,
                    deviceSerialNumber = request.deviceSerialNumber,
                    assetId = assetData.assetId,
                    assetName = assetData.assetName,
                    assetDescription = assetData.assetDescription,
                    assetCategory = assetData.assetCategory,
                    locationId = assetData.locationId,
                    locationCode = assetData.locationCode,
                    locationName = assetData.locationCode,
                    assetConditionId = assetData.assetConditionId,
                    assetCondition = assetData.assetCondition,
                    ownerId = assetData.ownerId,
                    owner = assetData.owner,
                    assetType = assetData.assetType,
                    newAssetConditionId = null,
                    imageUrl = null,
                )
            } else {
                assetEntity = ScannedAssetsEntity(
                    assetTag = request.assetTag,
                    inventoryOrderId = request.inventoryOrderId,
                    userId = request.userId,
                    newLocationId = request.locationId,
                    deviceSerialNumber = request.deviceSerialNumber,
                )
            }


            val id = inventoryDao.insertScannedAsset(assetEntity)
            DataResult.Success(assetEntity.toModel(), ResponseMessage.Resource(R.string.asset_scanned_successfully))
        }
    }

    override suspend fun getAssetConditions(isOnline: Boolean): DataResult<List<AssetCondition>> {
        return if (isOnline) {
            val handler = ResponseDataHandler()
            handler(
                apiCall = apiService::getAssetConditions,
                mapper = { it.map { it.toModel() } }
            )
    } else {
        val assetConditions = inventoryDao.getConditions()
        if (!assetConditions.isNullOrEmpty()) {
            DataResult.Success(
                data = assetConditions.map { it.toModel() },
                message = null
            )
        } else {
            DataResult.Error(
                message = ResponseMessage.Resource(R.string.no_asset_conditions_found)
            )
        }
    }
}

    override suspend fun updateScannedAssetCondition(
        inventoryScanId: Int?,
        userId: String,
        conditionId: Int,
        isOnline: Boolean,
        assetTag: String
    ): DataResult<String?> {
        return if (isOnline) {
            val handler = ResponseDataHandler()
            handler.invoke(
                apiCall = { apiService.updateScannedAssetCondition(inventoryScanId, userId, conditionId) },
                mapper = { it }
            )
        } else {
            val scannedAssetsEntity = inventoryDao.getScannedAsset(assetTag =assetTag,userId)
            scannedAssetsEntity.newAssetConditionId = conditionId
            inventoryDao.insertScannedAsset(scannedAssetsEntity)
            DataResult.Success(
                data = "",
                message = ResponseMessage.Resource(R.string.asset_condition_updated_successfully)
            )
        }
    }

    override suspend fun updateScannedAssetImage(
        image: MultipartBody.Part,
        inventoryScanId: Int,
        userId: String,
        assetId: Int
    ): Response<BaseResponse<String>> {
        return apiService.updateScannedAssetImage(image, inventoryScanId, userId, assetId)
    }

    override suspend fun getInventoryOrderDataForBulkScan(
        inventoryOrderId: Int,
        userId: String
    ): Flow<DataResult<Int>> = flow {

        try {
            emit(DataResult.Loading( progress =  0))

            // Step 1 -> API Request
            val response = apiService.getInventoryOrderDataForBulkScan(
                inventoryOrderId,
                userId
            )

            emit(DataResult.Success(data = 30, message = ResponseMessage.Resource(R.string.storing_data)))

            if (response.isSuccessful) {

                val responseStatus = response.body()?.responseStatus
                val responseData = response.body()?.data

                if (responseStatus?.isSuccess == true && responseData != null) {

                    // Step 2 -> Insert Assets
                    val assets = responseData.assets.toModel()

                    if (assets.isNotEmpty()) {
                        val chunks = assets.chunked(500)

                        chunks.forEachIndexed { index, chunk ->
                            inventoryDao.insertAssets(chunk)

                            val progress =
                                30 + (((index + 1) * 40) / chunks.size)

                            emit(
                                DataResult.Success(
                                    data = progress,
                                    message = ResponseMessage.Resource(R.string.storing_data)
                                )
                            )
                        }
                    }

                    // Step 3 -> Insert User Scopes
                    inventoryDao.insertUserScopes(
                        responseData.userScopes.map { it.toModel() }
                    )

                    emit(
                        DataResult.Success(
                            data = 85,
                            message = ResponseMessage.Resource(R.string.storing_data)
                        )
                    )

                    // Step 4 -> Insert Conditions
                    inventoryDao.insertConditions(
                        responseData.conditions.toModel()
                    )

                    emit(
                        DataResult.Success(
                            data = 100,
                            message = ResponseMessage.Resource(
                                R.string.data_saved_successfully
                            )
                        )
                    )

                } else {
                    emit(
                        DataResult.Error(
                            message = ResponseMessage.Dynamic(
                                responseStatus?.statusMessage.orEmpty()
                            )
                        )
                    )
                }

            } else {
                emit(
                    DataResult.Error(
                        message = ResponseMessage.Resource(
                            R.string.something_went_wrong
                        )
                    )
                )
            }

        } catch (e: Exception) {
            emit(
                DataResult.Error(
                    message = ResponseMessage.Dynamic(
                        e.message ?: "Unknown error"
                    )
                )
            )
        }
    }

    override suspend fun getMobileAdminUsers(): DataResult<List<UserDto>> {
        val handler = ResponseDataHandler()
        return handler(
            apiCall = { apiService.getMobileAdminUsers() },
            mapper = { it }
        )
    }

    override suspend fun saveUsersToLocalDatabase(users: List<UserEntity>): DataResult<Unit> {
        try {
            inventoryDao.insertUsers(users)
            return DataResult.Success(data = Unit, message = ResponseMessage.Resource(R.string.users_saved_successfully))
        } catch (ex: Exception){
            Log.e(TAG, "saveUsersToLocalDatabase: ",ex )
            return DataResult.Error(message = ResponseMessage.Resource(R.string.something_went_wrong))
        }

    }

    override suspend fun exportScannedAssetsOnline(): DataResult<String> {
        val scannedAssets = inventoryDao.getScannedAsset()
        val newAssets     = inventoryDao.getNewAssets()
        val exportAssetsRequest = ScanAssetsBulkRequest(
            existingAssets = scannedAssets.toScannedAssetsDto(),
            newAssets = newAssets.toModel()
        )
        val handler = ResponseDataHandler()
        return handler(
            apiCall = { apiService.exportScannedAssets(exportAssetsRequest) },
            mapper = { it }
        )
    }

    override suspend fun getScannedAssets(): DataResult<List<ScannedAssetsEntity>> {
        var result : DataResult<List<ScannedAssetsEntity>>? = null
        try{
            val scannedAssets = inventoryDao.getScannedAsset()
            result = DataResult.Success(scannedAssets, message = ResponseMessage.Resource(R.string.assets_fetched_successfully))
        } catch (ex: Exception){
            result = DataResult.Error(message = ResponseMessage.Resource(R.string.something_went_wrong))
            Log.e(TAG, "getScannedAssets: ",ex )
        }
        return result
    }

    override suspend fun getNewAsset(): DataResult<List<NewAssetEntity>> {
        var result : DataResult<List<NewAssetEntity>>? = null
        try{
            val scannedAssets = inventoryDao.getNewAssets()
            result = DataResult.Success(scannedAssets, message = ResponseMessage.Resource(R.string.assets_fetched_successfully))
        } catch (ex: Exception){
            result = DataResult.Error(message = ResponseMessage.Resource(R.string.something_went_wrong))
            Log.e(TAG, "getScannedAssets: ",ex )
        }
        return result
    }

    override suspend fun addNewAsset(newAsset: NewAsset,isOnline: Boolean): DataResult<String> {
        return if (isOnline) {
            val handler = ResponseDataHandler()
            handler(
                apiCall = { apiService.addNewAsset(newAsset.toNewAssetDto()) },
                mapper = { it }
            )
        } else {
            inventoryDao.insertNewAsset(newAsset.toNewAssetEntity())
            DataResult.Success(
                data = "",
                message = ResponseMessage.Resource(R.string.asset_added_successfully)
            )
        }
    }

    override suspend fun saveAssetsData(assetsList: List<AssetEntity>): DataResult<String> {
        var result : DataResult<String>? = null
        try {
            inventoryDao.clearAssets()
            inventoryDao.clearScannedAssets()
            inventoryDao.clearNewAssets()
            inventoryDao.insertAssets(assetsList)
            result = DataResult.Success(
                data = "",
                message = ResponseMessage.Resource(R.string.assets_saved_successfully)
            )
        } catch (ex: Exception){
            result = DataResult.Error(message = ResponseMessage.Resource(R.string.error_while_saving_assets_data))
            Log.e(TAG, "saveAssetsData: ", ex)
        }
        return result
    }

    override suspend fun saveAssetConditionsData(conditionsList: List<ConditionEntity>): DataResult<String> {
        var result : DataResult<String>? = null
        try {
            inventoryDao.clearConditions()
            inventoryDao.insertConditions(conditionsList)
            result = DataResult.Success(
                data = "",
                message = ResponseMessage.Resource(R.string.assets_saved_successfully)
            )
        } catch (ex: Exception){
            result = DataResult.Error(message = ResponseMessage.Resource(R.string.error_while_saving_assets_data))
            Log.e(TAG, "saveAssetConditionsData: ", ex)
        }
        return result
    }

    override suspend fun saveLocationsData(locationsList: List<UserScopeEntity>): DataResult<String> {
        var result : DataResult<String>? = null
        try {
            inventoryDao.clearLocations()
            inventoryDao.clearScannedAssets()
            inventoryDao.clearNewAssets()
            inventoryDao.insertUserScopes(locationsList)
            result = DataResult.Success(
                data = "",
                message = ResponseMessage.Resource(R.string.assets_saved_successfully)
            )
        } catch (ex: Exception){
            result = DataResult.Error(message = ResponseMessage.Resource(R.string.error_while_saving_assets_data))
            Log.e(TAG, "saveLocationsData: ", ex)
        }
        return result
    }

    override suspend fun getAssetsInLocation(
        inventoryOrderId: Int,
        userId: String,
        locationId: Int,
        isOnline: Boolean
    ): DataResult<List<AssetsInLocation>> {
        if (isOnline){
            val handler = ResponseDataHandler()
             return handler(
                apiCall = { apiService.getLocationAssets(inventoryOrderId,userId,locationId) },
                mapper = { it.toModel() }
            )
        } else {
            var result: DataResult<List<AssetsInLocation>>
            val assetsInLocation = inventoryDao.getAssetsWithScanStatus(userId,inventoryOrderId,locationId).toModel()
            result = if (assetsInLocation.isNotEmpty()){
                DataResult.Success(
                    data = assetsInLocation,
                    message = ResponseMessage.Resource(R.string.assets_fetched_successfully)
                )
            } else {
                DataResult.Error(
                    message = ResponseMessage.Resource(R.string.no_assets_found_in_location)
                )
            }
            return result
        }
    }

    override suspend fun getTransferableAssets(search: String?): DataResult<List<TransferableAsset>> {
        val handler = ResponseDataHandler()
        return handler(
            apiCall = { apiService.getTransferableAssets(search) },
            mapper = { list -> list.map { it.toModel() } }
        )
    }

    override suspend fun getLocations(search: String?): DataResult<List<LocationModel>> {
        val handler = ResponseDataHandler()
        return handler(
            apiCall = { apiService.getLocations(search) },
            mapper = { list -> list.map { it.toModel() } }
        )
    }

    override suspend fun submitAssetTransferRequest(request: SubmitAssetTransferRequestDto): DataResult<ApprovalRequest> {
        val handler = ResponseDataHandler()
        return handler(
            apiCall = { apiService.submitAssetTransferRequest(request) },
            mapper = { it.toModel() }
        )
    }

    override suspend fun resubmitAssetTransferRequest(request: ResubmitAssetTransferRequestDto): DataResult<ApprovalRequest> {
        val handler = ResponseDataHandler()
        return handler(
            apiCall = { apiService.resubmitAssetTransferRequest(request) },
            mapper = { it.toModel() }
        )
    }

    override suspend fun approveRequest(request: ApproveRequestDto): DataResult<ApprovalRequest> {
        val handler = ResponseDataHandler()
        return handler(
            apiCall = { apiService.approveRequest(request) },
            mapper = { it.toModel() }
        )
    }

    override suspend fun rejectRequest(request: RejectRequestDto): DataResult<ApprovalRequest> {
        val handler = ResponseDataHandler()
        return handler(
            apiCall = { apiService.rejectRequest(request) },
            mapper = { it.toModel() }
        )
    }

    override suspend fun cancelRequest(request: CancelRequestDto): DataResult<ApprovalRequest> {
        val handler = ResponseDataHandler()
        return handler(
            apiCall = { apiService.cancelRequest(request) },
            mapper = { it.toModel() }
        )
    }

    override suspend fun getMyPendingApprovals(): DataResult<List<ApprovalRequest>> {
        val handler = ResponseDataHandler()
        return handler(
            apiCall = { apiService.getMyPendingApprovals() },
            mapper = { list -> list.map { it.toModel() } }
        )
    }

    override suspend fun getMyRequests(request: GetMyRequestsDto): DataResult<List<ApprovalRequest>> {
        val handler = ResponseDataHandler()
        return handler(
            apiCall = { apiService.getMyRequests(request) },
            mapper = { list -> list.map { it.toModel() } }
        )
    }

    override suspend fun getRequestDetails(requestId: Int): DataResult<ApprovalRequest> {
        val handler = ResponseDataHandler()
        return handler(
            apiCall = { apiService.getRequestDetails(requestId) },
            mapper = { it.toModel() }
        )
    }

}