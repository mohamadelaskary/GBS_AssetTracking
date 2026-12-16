package net.gbs.gbsassettracking.data.remote


import net.gbs.gbsassettracking.data.remote.dto.AssetConditionDto
import net.gbs.gbsassettracking.data.remote.dto.AssetsInLocationDto
import net.gbs.gbsassettracking.data.remote.dto.BaseResponse
import net.gbs.gbsassettracking.data.remote.dto.InventoryOrderDataForBulkScanResponse
import net.gbs.gbsassettracking.data.remote.dto.LoginResponse
import net.gbs.gbsassettracking.data.remote.dto.NewAssetDto
import net.gbs.gbsassettracking.data.remote.dto.ScanAssetResponseDto
import net.gbs.gbsassettracking.data.remote.dto.ScanAssetsBulkRequest
import net.gbs.gbsassettracking.data.remote.dto.ScannedAssetDto
import net.gbs.gbsassettracking.data.remote.dto.ScannedLocationDto
import net.gbs.gbsassettracking.data.remote.dto.ScopeLocationDto
import net.gbs.gbsassettracking.data.remote.dto.ScopeStructureResponse
import net.gbs.gbsassettracking.data.remote.dto.UserDto
import net.gbs.gbsassettracking.data.remote.dto.*
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Query

interface ApiService {
    @GET("TestConnection")
    suspend fun testConnection(): Response<BaseResponse<String>>

    @POST("Login")
    suspend fun login(
        @Query("username") username: String,
        @Query("password") password: String
    ): Response<BaseResponse<LoginResponse>>

    @GET("GetOrderScopeLocationsStructure")
    suspend fun getOrderScopeLocationsStructure(
        @Query("inventoryOrderId") inventoryOrderId: Int,
        @Query("userId") userId: String
    ): Response<BaseResponse<ScopeStructureResponse>>

    @GET("GetOrderScopeLocations")
    suspend fun getOrderScopeLocations(
        @Query("inventoryOrderId") inventoryOrderId: Int,
        @Query("userId") userId: String,
        @Query("targetLevel") targetLevel: Int
    ): Response<BaseResponse<List<ScopeLocationDto>>>

    @GET("GetScannedLocation")
    suspend fun getScannedLocation(
        @Query("inventoryOrderId") inventoryOrderId: Int,
        @Query("userId") userId: String,
        @Query("locationCode") locationCode: String
    ): Response<BaseResponse<ScannedLocationDto>>

    @POST("ScanAsset")
    suspend fun scanAsset(
        @Body request: ScannedAssetDto
    ): Response<BaseResponse<ScanAssetResponseDto>>

    @GET("GetAssetConditions")
    suspend fun getAssetConditions():
            Response<BaseResponse<List<AssetConditionDto>>>


    @PUT("UpdateScannedAssetCondition")
    suspend fun updateScannedAssetCondition(
        @Query("inventoryScanId") inventoryScanId: Int?,
        @Query("userId") userId: String,
        @Query("conditionId") conditionId: Int
    ): Response<BaseResponse<String?>>


    @Multipart
    @PUT("UpdateScannedAssetImage")
    suspend fun updateScannedAssetImage(
        @Part image: MultipartBody.Part,
        @Query("inventoryScanId") inventoryScanId: Int,
        @Query("userId") userId: String,
        @Query("assetId") assetId: Int
    ): Response<BaseResponse<String>>

    @GET("GetInventoryOrderDataForBulkScan")
    suspend fun getInventoryOrderDataForBulkScan(
        @Query("inventoryOrderId") inventoryOrderId: Int,
        @Query("userId") userId: String,
    ): Response<BaseResponse<InventoryOrderDataForBulkScanResponse>>
    @GET("GetMobileAdminUsers")
    suspend fun getMobileAdminUsers(): Response<BaseResponse<List<UserDto>>>
    @POST("ScanAssetsBulk")
    suspend fun exportScannedAssets(
        @Body request: ScanAssetsBulkRequest
    ): Response<BaseResponse<String>>
    @POST("ScanNewAsset")
    suspend fun addNewAsset(
        @Body request: NewAssetDto
    ): Response<BaseResponse<String>>

    @GET("GetLocationAssets")
    suspend fun getLocationAssets(
        @Query("inventoryOrderId") inventoryOrderId: Int,
        @Query("userId") userId: String,
        @Query("locationId") locationId:Int
    ): Response<BaseResponse<List<AssetsInLocationDto>>>

    @GET("ApprovalWorkflow/GetTransferableAssets")
    suspend fun getTransferableAssets(
        @Query("search") search: String?
    ): Response<BaseResponse<List<TransferableAssetDto>>>

    @GET("ApprovalWorkflow/GetLocations")
    suspend fun getLocations(
        @Query("search") search: String?
    ): Response<BaseResponse<List<LocationDto>>>

    @POST("ApprovalWorkflow/SubmitAssetTransferRequest")
    suspend fun submitAssetTransferRequest(
        @Body request: SubmitAssetTransferRequestDto
    ): Response<BaseResponse<ApprovalRequestDto>>

    @PUT("ApprovalWorkflow/ResubmitAssetTransferRequest")
    suspend fun resubmitAssetTransferRequest(
        @Body request: ResubmitAssetTransferRequestDto
    ): Response<BaseResponse<ApprovalRequestDto>>

    @POST("ApprovalWorkflow/ApproveRequest")
    suspend fun approveRequest(
        @Body request: ApproveRequestDto
    ): Response<BaseResponse<ApprovalRequestDto>>

    @POST("ApprovalWorkflow/RejectRequest")
    suspend fun rejectRequest(
        @Body request: RejectRequestDto
    ): Response<BaseResponse<ApprovalRequestDto>>

    @POST("ApprovalWorkflow/CancelRequest")
    suspend fun cancelRequest(
        @Body request: CancelRequestDto
    ): Response<BaseResponse<ApprovalRequestDto>>

    @GET("ApprovalWorkflow/GetMyPendingApprovals")
    suspend fun getMyPendingApprovals(): Response<BaseResponse<List<ApprovalRequestDto>>>

    @POST("ApprovalWorkflow/GetMyRequests")
    suspend fun getMyRequests(
        @Body request: GetMyRequestsDto
    ): Response<BaseResponse<List<ApprovalRequestDto>>>

    @GET("ApprovalWorkflow/GetRequestDetails")
    suspend fun getRequestDetails(
        @Query("requestId") requestId: Int
    ): Response<BaseResponse<ApprovalRequestDto>>
}