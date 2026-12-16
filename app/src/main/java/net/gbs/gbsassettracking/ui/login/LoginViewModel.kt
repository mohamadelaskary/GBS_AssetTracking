package net.gbs.gbsassettracking.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import net.gbs.gbsassettracking.data.remote.dto.BaseResponse
import net.gbs.gbsassettracking.data.remote.dto.LoginResponse
import net.gbs.gbsassettracking.domain.model.DataResult
import net.gbs.gbsassettracking.domain.model.ResponseMessage
import net.gbs.gbsassettracking.domain.model.User
import net.gbs.gbsassettracking.domain.repository.Repository
import net.gbs.gbsassettracking.tools.Tools
import net.gbs.gbsassettracking.tools.Tools.isValidUrl
import net.gbs.gbsassettracking.ui.state.BaseState
import net.gbs.gbsassettracking.ui.state.BaseState.*
import net.gbs.gbsassettracking.ui.state.BaseState.idleState
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val repository: Repository
) : ViewModel() {
    private val _loginState = MutableSharedFlow<BaseState<User>>()
    val loginState: SharedFlow<BaseState<User>> = _loginState.asSharedFlow()
    fun login(userName:String, password:String,isOnline: Boolean) {
        viewModelScope.launch {
            try {
            _loginState.emit(  BaseState.loadingState)
                when(val loginResult = repository.login(userName,password,isOnline)){
                is DataResult.Error -> _loginState.emit(errorState(loginResult.message))

                is DataResult.Success<*> -> _loginState.emit(
                    successState(
                        loginResult.data as User,
                        loginResult.message
                        )
                    )

                    is DataResult.Loading -> {

                    }
                }
//            if (loginResult.isSuccessful) {
//                if (loginResult.body()?.responseStatus?.isSuccess == true){
//                    _loginState.emit( BaseState.successState(loginResult.body()?.data!!, loginResult.body()?.responseStatus?.statusMessage!!))
//                } else {
//                    _loginState.emit( BaseState.errorState(loginResult.body()?.responseStatus?.statusMessage ?: "Unknown error"))
//                }
//            } else{
//                _loginState.emit( BaseState.errorState(loginResult.message()))
//            }
            } catch (ex: Exception) {
                _loginState.emit(BaseState.errorState(ResponseMessage.Dynamic(ex.message ?: "Unknown error")))
            }
        }
    }
}