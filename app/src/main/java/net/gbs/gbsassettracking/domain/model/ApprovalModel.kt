package net.gbs.gbsassettracking.domain.model

import net.gbs.gbsassettracking.data.remote.dto.*

data class UserSummary(
    val userId: String?,
    val userName: String?,
    val fullName: String?,
    val displayName: String?
)

data class LastRejection(
    val reason: String?,
    val stepName: String?,
    val rejectedBy: UserSummary?,
    val rejectedAt: String?
)

data class AssetTransferDetails(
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

data class Step(
    val stepOrder: Int,
    val stepName: String?,
    val status: Int,
    val statusName: String?,
    val approvers: List<UserSummary>?,
    val actionBy: UserSummary?,
    val onBehalfOf: UserSummary?,
    val actionAt: String?,
    val comments: String?
)

data class History(
    val round: Int,
    val action: Int,
    val actionName: String?,
    val stepOrder: Int,
    val stepName: String?,
    val actionBy: UserSummary?,
    val onBehalfOf: UserSummary?,
    val actionAt: String?,
    val comments: String?
)

data class ApprovalRequest(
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
    val currentApprovers: List<UserSummary>?,
    val requestedBy: UserSummary?,
    val requestedAt: String?,
    val lastSubmittedAt: String?,
    val completedAt: String?,
    val cancelledAt: String?,
    val lastRejection: LastRejection?,
    val canApprove: Boolean,
    val canReject: Boolean,
    val canResubmit: Boolean,
    val canCancel: Boolean,
    val actingOnBehalfOf: List<UserSummary>?,
    val assetTransfer: AssetTransferDetails?,
    val steps: List<Step>?,
    val history: List<History>?
)

data class TransferableAsset(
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

data class LocationModel(
    val locationId: Int,
    val locationCode: String?,
    val locationName: String?,
    val locationPath: String?
)

// Mappers
fun UserSummaryDto?.toModel(): UserSummary? {
    if (this == null) return null
    return UserSummary(userId, userName, fullName, displayName)
}

fun LastRejectionDto?.toModel(): LastRejection? {
    if (this == null) return null
    return LastRejection(reason, stepName, rejectedBy.toModel(), rejectedAt)
}

fun AssetTransferDetailsDto?.toModel(): AssetTransferDetails? {
    if (this == null) return null
    return AssetTransferDetails(
        assetId, assetTag, assetName, assetDescription, serialNumber,
        assetTypeName, categoryName, conditionName, imageUrl, ownerId, ownerName,
        fromLocationId, fromLocationCode, fromLocationName, fromLocationPath,
        toLocationId, toLocationCode, toLocationName, toLocationPath,
        currentLocationId, currentLocationPath, reason
    )
}

fun StepDto.toModel(): Step {
    return Step(
        stepOrder, stepName, status, statusName,
        approvers?.map { it.toModel()!! },
        actionBy.toModel(), onBehalfOf.toModel(), actionAt, comments
    )
}

fun HistoryDto.toModel(): History {
    return History(
        round, action, actionName, stepOrder, stepName,
        actionBy.toModel(), onBehalfOf.toModel(), actionAt, comments
    )
}

fun ApprovalRequestDto.toModel(): ApprovalRequest {
    return ApprovalRequest(
        requestId, requestNo, transactionType, transactionTypeName,
        status, statusName, workflowId, workflowName, round,
        currentStepOrder, currentStepName, totalSteps,
        currentApprovers?.map { it.toModel()!! },
        requestedBy.toModel(), requestedAt, lastSubmittedAt, completedAt, cancelledAt,
        lastRejection.toModel(), canApprove, canReject, canResubmit, canCancel,
        actingOnBehalfOf?.map { it.toModel()!! },
        assetTransfer.toModel(),
        steps?.map { it.toModel() },
        history?.map { it.toModel() }
    )
}

fun TransferableAssetDto.toModel(): TransferableAsset {
    return TransferableAsset(
        assetId, assetTag, assetName, assetDescription, serialNumber,
        locationId, locationPath, ownerId, ownerName, openRequestNo
    )
}

fun LocationDto.toModel(): LocationModel {
    return LocationModel(locationId, locationCode, locationName, locationPath)
}
