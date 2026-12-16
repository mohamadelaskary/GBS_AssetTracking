package net.gbs.gbsassettracking.data.remote.dto

data class BaseResponse<T>(
    val responseStatus: ResponseStatus,
    val data: T
)

