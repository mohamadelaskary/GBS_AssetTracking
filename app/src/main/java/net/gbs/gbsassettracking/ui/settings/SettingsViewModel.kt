package net.gbs.gbsassettracking.ui.settings

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import net.gbs.gbsassettracking.R
import net.gbs.gbsassettracking.data.local.BaseUrlManager
import net.gbs.gbsassettracking.data.local.LanguageManager
import net.gbs.gbsassettracking.data.local.TrackingModeManager
import net.gbs.gbsassettracking.data.local.entity.UserEntity
import net.gbs.gbsassettracking.data.remote.dto.ResponseStatus
import net.gbs.gbsassettracking.data.remote.dto.UserDto
import net.gbs.gbsassettracking.data.remote.mapper.toModel
import net.gbs.gbsassettracking.data.remote.mapper.toUsers
import net.gbs.gbsassettracking.domain.model.DataResult
import net.gbs.gbsassettracking.domain.model.ResponseMessage
import net.gbs.gbsassettracking.domain.model.User
import net.gbs.gbsassettracking.domain.repository.Repository
import net.gbs.gbsassettracking.tools.Tools
import net.gbs.gbsassettracking.tools.Tools.isValidUrl
import net.gbs.gbsassettracking.ui.state.BaseState
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: Repository
) : ViewModel() {
    private val _checkConnectionState = MutableStateFlow<BaseState<Unit>>(BaseState.idleState)
    val checkConnectionState: StateFlow<BaseState<Unit>> = _checkConnectionState
    fun testConnectivity(protocol:String, ip:String, port:String) {
        _checkConnectionState.value =  BaseState.loadingState
        val url = "$protocol://$ip:$port/api/Mobile/"
        Log.d("SettingsViewModel", "testConnectivity: $url")
        if (isValidUrl(url)) {
            viewModelScope.launch {
                val testBaseUrlResult = Tools.testBaseUrl(url+"TestConnection")
                _checkConnectionState.value = if (testBaseUrlResult.isSuccess) {
                    BaseState.successState(Unit, ResponseMessage.Dynamic("Success"))
                } else {
                    Log.e("SettingsViewModel", "testConnectivity: ${ResponseMessage.Dynamic(testBaseUrlResult.exceptionOrNull()?.message ?: "Unknown error")}", )
                    BaseState.errorState(ResponseMessage.Dynamic(testBaseUrlResult.exceptionOrNull()?.message ?: "Unknown error"))
                }
            }
        } else {
            _checkConnectionState.value = BaseState.errorState(ResponseMessage.Dynamic("Invalid URL"))
        }
    }

    fun getSavedLanguage(requireContext: Context): String {
        return LanguageManager.getLanguage(requireContext)
    }

    fun saveLanguage(requireContext: Context, lang: String) {
        LanguageManager.saveLanguage(requireContext, lang)
    }
    fun getTrackingMode(requireContext: Context): String {
        return TrackingModeManager.getTrackingMode(requireContext)
    }

    fun saveTrackingMode(requireContext: Context, trackingMode: String) {
        TrackingModeManager.saveTrackingMode(requireContext,trackingMode)
    }
    fun getProtocol(context: Context):String{
        return BaseUrlManager.getProtocol(context)
    }
    fun getIpAddress(context: Context):String{
        return BaseUrlManager.getIp(context)
    }
    fun getPortNumber(context: Context):String{
        return BaseUrlManager.getPort(context)
    }
    fun saveProtocol(context: Context,protocol: String){
        BaseUrlManager.saveProtocol(context,protocol)
    }
    fun saveIpAddress(context: Context,ipAddress:String){
        BaseUrlManager.saveIp(context,ipAddress)
    }
    fun savePortNumber(context: Context,portNumber:String){
        BaseUrlManager.savePort(context,portNumber)
    }
    private val _importUsersState = MutableStateFlow<BaseState<List<UserDto>>>(BaseState.idleState)
    val importUsersState: StateFlow<BaseState<List<UserDto>>> = _importUsersState
    fun importOnlineUsersData() {
        viewModelScope.launch {
            when(val getAdminUsersResult = repository.getMobileAdminUsers()){
                is DataResult.Loading -> _importUsersState.emit(BaseState.loadingState)
                is DataResult.Success -> {
                    try{
                        _importUsersState.emit(BaseState.successState(data = getAdminUsersResult.data,message=getAdminUsersResult.message))
                    } catch (e: Exception){
                        _importUsersState.emit(BaseState.errorState(ResponseMessage.Resource(R.string.something_went_wrong)))
                        Log.d("SettingsViewModel", "importUsersData: ${e.message}")
                    }
                }
                is DataResult.Error -> _importUsersState.emit(BaseState.errorState(getAdminUsersResult.message))
            }
        }
    }
    private val _saveUsersState = MutableStateFlow<BaseState<Unit>>(BaseState.idleState)
    val saveUsersState: StateFlow<BaseState<Unit>> = _saveUsersState
    fun saveUsersData(users: List<UserEntity>) {
        viewModelScope.launch {
            when(val getAdminUsersResult = repository.saveUsersToLocalDatabase(users)){
                is DataResult.Loading -> _saveUsersState.emit(BaseState.loadingState)
                is DataResult.Success -> {
                    try{
                        _saveUsersState.emit(BaseState.successState(data = Unit,message=getAdminUsersResult.message))
                    } catch (e: Exception){
                        _importUsersState.emit(BaseState.errorState(ResponseMessage.Resource(R.string.something_went_wrong)))
                        Log.d("SettingsViewModel", "importUsersData: ${e.message}")
                    }
                }
                is DataResult.Error -> _saveUsersState.emit(BaseState.errorState(getAdminUsersResult.message))
            }
        }
    }

}