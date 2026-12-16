package net.gbs.gbsassettracking.ui.state

import net.gbs.gbsassettracking.domain.model.ResponseMessage

sealed class BaseState<out T> {
    object idleState : BaseState<Nothing>()
    object loadingState : BaseState<Nothing>()
    data class successState<T>(val data: T?, val message: ResponseMessage?) : BaseState<T>()
    data class errorState(val message: ResponseMessage?) : BaseState<Nothing>()

}