package net.gbs.gbsassettracking.domain.model

import android.content.Context

sealed class ResponseMessage {

    data class Dynamic(
        val value: String
    ) : ResponseMessage()

    data class Resource(
        val resId: Int
    ) : ResponseMessage()

}

sealed class DataResult<out T> {
    data class Success<T>(
        val data: T,
        val message: ResponseMessage? = null
    ) : DataResult<T>()

    data class Error(
        val message: ResponseMessage? = null
    ) : DataResult<Nothing>()
    data class Loading(
        val progress: Int = 0
    ) : DataResult<Nothing>()
}