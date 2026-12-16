package net.gbs.gbsassettracking.ui.start_tracking

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import net.gbs.gbsassettracking.MainActivity
import net.gbs.gbsassettracking.data.remote.dto.ScannedAssetDto
import net.gbs.gbsassettracking.domain.model.Asset
import net.gbs.gbsassettracking.domain.model.AssetCondition
import net.gbs.gbsassettracking.domain.model.AssetsInLocation
import net.gbs.gbsassettracking.domain.model.DataResult
import net.gbs.gbsassettracking.domain.model.NewAsset
import net.gbs.gbsassettracking.domain.model.ResponseMessage
import net.gbs.gbsassettracking.domain.model.ScannedAsset
import net.gbs.gbsassettracking.domain.repository.Repository
import net.gbs.gbsassettracking.ui.login.LoginFragment
import net.gbs.gbsassettracking.ui.state.BaseState
import net.gbs.gbsassettracking.ui.state.BaseState.*
import okhttp3.MultipartBody
import javax.inject.Inject

@HiltViewModel
class StartTrackingViewModel @Inject constructor(
    private val repository: Repository
) : ViewModel() {
    private val _getScanAssetState = MutableSharedFlow<BaseState<ScannedAsset>>()
    val getScanAssetState: SharedFlow<BaseState<ScannedAsset>> = _getScanAssetState.asSharedFlow()
    fun scanAsset(request: ScannedAssetDto,isOnline: Boolean) {
        viewModelScope.launch {
            try {
                _getScanAssetState.emit(  BaseState.loadingState)
                val getScanAssetResult = repository.scanAsset(request,isOnline)
                when(getScanAssetResult) {
                    is DataResult.Error -> _getScanAssetState.emit(errorState(getScanAssetResult.message))
                    is DataResult.Success<*> -> _getScanAssetState.emit(successState(getScanAssetResult.data as ScannedAsset, getScanAssetResult.message))
                    is DataResult.Loading -> {}
                }

            } catch (ex: Exception) {
                _getScanAssetState.emit( BaseState.errorState(ResponseMessage.Dynamic(ex.message ?: "Unknown error")))
            }
        }
    }
    private val _getAssetConditionsState = MutableSharedFlow<BaseState<List<AssetCondition>>>()
    val getAssetConditionsState: SharedFlow<BaseState<List<AssetCondition>>> = _getAssetConditionsState.asSharedFlow()
    fun getAssetConditions(isOnline: Boolean) {
        viewModelScope.launch {
            try {
                _getAssetConditionsState.emit(  BaseState.loadingState)
                val getAssetConditionsResult = repository.getAssetConditions(isOnline)
                when(getAssetConditionsResult) {
                    is DataResult.Error -> _getAssetConditionsState.emit(errorState(getAssetConditionsResult.message))
                    is DataResult.Success<*> -> _getAssetConditionsState.emit(successState(getAssetConditionsResult.data as List<AssetCondition>, getAssetConditionsResult.message))
                    is DataResult.Loading -> {}
                }

            } catch (ex: Exception) {
                _getAssetConditionsState.emit( BaseState.errorState(ResponseMessage.Dynamic(ex.message ?: "Exception error")))

            }
        }
    }
    private val _updateAssetConditionsState = MutableSharedFlow<BaseState<String>>()
    val updateAssetConditionsState: SharedFlow<BaseState<String>> = _updateAssetConditionsState.asSharedFlow()
    fun updateAssetConditions(inventoryScanId: Int?, userId: String, conditionId: Int,assetTag:String, isOnline: Boolean) {
        viewModelScope.launch {
            try {
                _updateAssetConditionsState.emit(  BaseState.loadingState)
                val updateAssetConditionsResult = repository.updateScannedAssetCondition(
                    inventoryScanId = inventoryScanId,
                    userId = userId,
                    conditionId = conditionId,
                    isOnline,
                    assetTag = assetTag
                )
                when(updateAssetConditionsResult) {
                    is DataResult.Error -> _updateAssetConditionsState.emit(errorState(updateAssetConditionsResult.message))
                    is DataResult.Success<*> -> _updateAssetConditionsState.emit(successState(null, updateAssetConditionsResult.message))
                    is DataResult.Loading -> {}
                }

            } catch (ex: Exception) {
                _updateAssetConditionsState.emit( BaseState.errorState(ResponseMessage.Dynamic(ex.message ?: "Exception error")))
                Log.e("StartTracking ViewModel", "updateAssetCondition: ",ex )
            }
        }
    }
    private val _updateAssetImageState = MutableSharedFlow<BaseState<String>>()
    val updateAssetImageState: SharedFlow<BaseState<String>> = _updateAssetImageState.asSharedFlow()
    fun updateAssetImage(imagePart: MultipartBody.Part, inventoryScanId: Int, userId:  String, assetId: Int) {
        viewModelScope.launch {
            try {
                _updateAssetImageState.emit(  BaseState.loadingState)
                val updateAssetImageResult = repository.updateScannedAssetImage(
                    image = imagePart,
                    inventoryScanId = inventoryScanId,
                    userId = userId,
                    assetId = assetId
                )
                if (updateAssetImageResult.isSuccessful) {
                    if (updateAssetImageResult.body()?.responseStatus?.isSuccess == true){
                        _updateAssetImageState.emit( BaseState.successState(updateAssetImageResult.body()?.data!!,
                            ResponseMessage.Dynamic(updateAssetImageResult.body()?.responseStatus?.statusMessage!!)))
                    } else {
                        _updateAssetImageState.emit( BaseState.errorState(ResponseMessage.Dynamic(updateAssetImageResult.body()?.responseStatus?.statusMessage ?: "Unknown error")))
                    }
                } else{
                    _updateAssetImageState.emit( BaseState.errorState(ResponseMessage.Dynamic(updateAssetImageResult.message())))
                }
            } catch (ex: Exception) {
                _updateAssetImageState.emit( BaseState.errorState(ResponseMessage.Dynamic(ex.message ?: "Unknown error")))
            }
        }
    }
    private val _addNewAssetState = MutableSharedFlow<BaseState<String>>()
    val addNewAssetState: SharedFlow<BaseState<String>> = _addNewAssetState.asSharedFlow()
    fun addNewAsset(assetName: String, assetDescription: String, assetConditionId: Int,locationId: Int,inventoryOrderId: Int,isOnline: Boolean) {
        viewModelScope.launch {
            try {
                _addNewAssetState.emit(  BaseState.loadingState)
                val addNewAssetResult = repository.addNewAsset(
                    newAsset = NewAsset(
                        assetName = assetName,
                        assetDescription = assetDescription,
                        assetConditionId = assetConditionId,
                        locationId = locationId,
                        userId = LoginFragment.userId,
                        deviceSerialNumber = MainActivity.deviceSerialNumber,
                        inventoryOrderId = inventoryOrderId,
                        imageUrl = null
                    ),isOnline
                )
                when(addNewAssetResult){
                    is DataResult.Error -> _addNewAssetState.emit(errorState(addNewAssetResult.message))
                    is DataResult.Loading -> {}
                    is DataResult.Success<*> -> {
                        _addNewAssetState.emit(successState(addNewAssetResult.data as String, addNewAssetResult.message))
                    }
                }

            } catch (ex: Exception) {
                _updateAssetImageState.emit( BaseState.errorState(ResponseMessage.Dynamic(ex.message ?: "Unknown error")))
            }
        }
    }
    private val _getAssetsInLocationState = MutableSharedFlow<BaseState<List<AssetsInLocation>>>()
    val getAssetsInLocationState: SharedFlow<BaseState<List<AssetsInLocation>>> = _getAssetsInLocationState.asSharedFlow()
    fun getAssetsInLocation(inventoryOrderId: Int, userId: String, locationId: Int,isOnline: Boolean) {
        viewModelScope.launch {
            try{
                _getAssetsInLocationState.emit(BaseState.loadingState)
                val assetsInLocationResult = repository.getAssetsInLocation(inventoryOrderId,userId,locationId,isOnline)
                when(assetsInLocationResult) {
                    is DataResult.Error -> _getAssetsInLocationState.emit(errorState(assetsInLocationResult.message))
                    is DataResult.Success<*> -> _getAssetsInLocationState.emit(successState(assetsInLocationResult.data as List<AssetsInLocation>, assetsInLocationResult.message))
                    is DataResult.Loading -> {}
                }
            } catch (ex: Exception){
                _getAssetsInLocationState.emit(BaseState.errorState(ResponseMessage.Dynamic(ex.message ?: "Unknown error")))
            }
        }
    }
}