package net.gbs.gbsassettracking.data.remote.dto

data class UserSummaryDto(
    val userId: String?,
    val userName: String?,
    val fullName: String?,
    val displayName: String?
)

data class LastRejectionDto(
    val reason: String?,
    val stepName: String?,
    val rejectedBy: UserSummaryDto?,
    val rejectedAt: String?
)

data class AssetTransferDetailsDto(
    val assetId: Int,
    val assetTag: String?,
    val assetName: String?,
    val assetDescription: String?,
    val serialNumber: String?,
    val assetTypeName: String?,
    val categoryName: String?,
    val conditionName: String?,
    val imageUrl: String?,
    val ownerId: Int,
    val ownerName: String?,
    val fromLocationId: Int,
    val fromLocationCode: String?,
    val fromLocationName: String?,
    val fromLocationPath: String?,
    val toLocationId: Int,
    val toLocationCode: String?,
    val toLocationName: String?,
    val toLocationPath: String?,
    val currentLocationId: Int,
    val currentLocationPath: String?,
    val reason: String?
)

data class StepDto(
    val stepOrder: Int,
    val stepName: String?,
    val status: Int,
    val statusName: String?,
    val approvers: List<UserSummaryDto>?,
    val actionBy: UserSummaryDto?,
    val onBehalfOf: UserSummaryDto?,
    val actionAt: String?,
    val comments: String?
)

data class HistoryDto(
    val round: Int,
    val action: Int,
    val actionName: String?,
    val stepOrder: Int,
    val stepName: String?,
    val actionBy: UserSummaryDto?,
    val onBehalfOf: UserSummaryDto?,
    val actionAt: String?,
    val comments: String?
)

data class ApprovalRequestDto(
    val requestId: Int,
    val requestNo: String?,
    val transactionType: Int,
    val transactionTypeName: String?,
    val status: Int,
    val statusName: String?,
    val workflowId: Int,
    val workflowName: String?,
    val round: Int,
    val currentStepOrder: Int,
    val currentStepName: String?,
    val totalSteps: Int,
    val currentApprovers: List<UserSummaryDto>?,
    val requestedBy: UserSummaryDto?,
    val requestedAt: String?,
    val lastSubmittedAt: String?,
    val completedAt: String?,
    val cancelledAt: String?,
    val lastRejection: LastRejectionDto?,
    val canApprove: Boolean,
    val canReject: Boolean,
    val canResubmit: Boolean,
    val canCancel: Boolean,
    val actingOnBehalfOf: List<UserSummaryDto>?,
    val assetTransfer: AssetTransferDetailsDto?,
    val steps: List<StepDto>?,
    val history: List<HistoryDto>?
)

data class TransferableAssetDto(
    val assetId: Int,
    val assetTag: String?,
    val assetName: String?,
    val assetDescription: String?,
    val serialNumber: String?,
    val locationId: Int,
    val locationPath: String?,
    val ownerId: Int,
    val ownerName: String?,
    val openRequestNo: String?
)

data class LocationDto(
    val locationId: Int,
    val locationCode: String?,
    val locationName: String?,
    val locationPath: String?
)

data class SubmitAssetTransferRequestDto(
    val assetId: Int,
    val toLocationId: Int,
    val reason: String?
)

data class ResubmitAssetTransferRequestDto(
    val requestId: Int,
    val assetId: Int,
    val toLocationId: Int,
    val reason: String?
)

data class ApproveRequestDto(
    val requestId: Int,
    val comments: String?
)

data class RejectRequestDto(
    val requestId: Int,
    val comments: String?
)

data class CancelRequestDto(
    val requestId: Int,
    val comments: String?
)

data class GetMyRequestsDto(
    val status: Int?,
    val transactionType: Int?,
    val requestNo: String?,
    val fromDate: String?,
    val toDate: String?
)
