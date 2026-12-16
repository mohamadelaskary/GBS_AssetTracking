package net.gbs.gbsassettracking.ui.import_export.menu

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import net.gbs.gbsassettracking.R
import net.gbs.gbsassettracking.data.local.TrackingModeManager
import net.gbs.gbsassettracking.data.local.entity.AssetEntity
import net.gbs.gbsassettracking.data.local.entity.ConditionEntity
import net.gbs.gbsassettracking.data.local.entity.NewAssetEntity
import net.gbs.gbsassettracking.data.local.entity.ScannedAssetsEntity
import net.gbs.gbsassettracking.data.local.entity.UserEntity
import net.gbs.gbsassettracking.data.local.entity.UserScopeEntity
import net.gbs.gbsassettracking.data.remote.mapper.toModel
import net.gbs.gbsassettracking.domain.model.DataResult
import net.gbs.gbsassettracking.domain.model.ResponseMessage
import net.gbs.gbsassettracking.domain.repository.Repository
import net.gbs.gbsassettracking.ui.state.BaseState
import javax.inject.Inject
@HiltViewModel
class ImportExportMenuViewModel @Inject constructor(
    private val repository: Repository
) : ViewModel()  {

    fun getTrackingMode(requireContext: Context): String {
        return TrackingModeManager.getTrackingMode(requireContext)
    }

    private val _exportAssetsState = MutableStateFlow<BaseState<String>>(BaseState.idleState)
    val exportAssetsState: StateFlow<BaseState<String>> = _exportAssetsState
    fun exportAssetsOnline() {
        viewModelScope.launch {
            when(val result = repository.exportScannedAssetsOnline()) {
                is DataResult.Loading -> _exportAssetsState.emit(BaseState.loadingState)
                is DataResult.Success<*> -> {
                    try {
                        _exportAssetsState.emit(
                            BaseState.successState(
                                data = result.data as String,
                                message =result.message
                            )
                        )
                    } catch (e: Exception) {
                        _exportAssetsState.emit(BaseState.errorState(ResponseMessage.Resource(R.string.something_went_wrong)))
                        Log.d("SettingsViewModel", "_exportAssetsState: ${e.message}")
                    }
                }
                is DataResult.Error -> _exportAssetsState.emit(BaseState.errorState(result.message))
            }
        }
    }
    private val _saveAssetsDataState = MutableStateFlow<BaseState<String>>(BaseState.idleState)

    val saveAssetsDataState: StateFlow<BaseState<String>> = _saveAssetsDataState
    fun saveAssetsData(assetsList: List<AssetEntity>) {
        viewModelScope.launch {
            when(val result = repository.saveAssetsData(assetsList)) {
                is DataResult.Loading -> _exportAssetsState.emit(BaseState.loadingState)
                is DataResult.Success<*> -> {
                    try {
                        _saveAssetsDataState.emit(
                            BaseState.successState(
                                data = result.data as String,
                                message =result.message
                            )
                        )
                    } catch (e: Exception) {
                        _saveAssetsDataState.emit(BaseState.errorState(ResponseMessage.Resource(R.string.something_went_wrong)))
                        Log.d("ImportExportMenuViewModel", "saveAssetsDataState: ${e.message}")
                    }
                }
                is DataResult.Error -> _exportAssetsState.emit(BaseState.errorState(result.message))
            }
        }

    }
    private val _saveAssetConditionsDataState = MutableStateFlow<BaseState<String>>(BaseState.idleState)

    val saveAssetConditionsState: StateFlow<BaseState<String>> = _saveAssetConditionsDataState
    fun saveAssetConditionsData(assetsList: List<ConditionEntity>) {
        viewModelScope.launch {
            when(val result = repository.saveAssetConditionsData(assetsList)) {
                is DataResult.Loading -> _saveAssetConditionsDataState.emit(BaseState.loadingState)
                is DataResult.Success<*> -> {
                    try {
                        _saveAssetConditionsDataState.emit(
                            BaseState.successState(
                                data = result.data as String,
                                message =result.message
                            )
                        )
                    } catch (e: Exception) {
                        _exportAssetsState.emit(BaseState.errorState(ResponseMessage.Resource(R.string.something_went_wrong)))
                        Log.d("ImportExportMenuViewModel", "_saveAssetConditionsDataState: ${e.message}")
                    }
                }
                is DataResult.Error -> _exportAssetsState.emit(BaseState.errorState(result.message))
            }
        }

    }
    private val _saveLocationsDataState = MutableStateFlow<BaseState<String>>(BaseState.idleState)

    val saveLocationsDataState: StateFlow<BaseState<String>> = _saveLocationsDataState
    fun saveLocationsData(locationsList: List<UserScopeEntity>) {
        viewModelScope.launch {
            when(val result = repository.saveLocationsData(locationsList)) {
                is DataResult.Loading -> _saveLocationsDataState.emit(BaseState.loadingState)
                is DataResult.Success<*> -> {
                    try {
                        _saveLocationsDataState.emit(
                            BaseState.successState(
                                data = result.data as String,
                                message =result.message
                            )
                        )
                    } catch (e: Exception) {
                        _saveLocationsDataState.emit(BaseState.errorState(ResponseMessage.Resource(R.string.something_went_wrong)))
                        Log.d("ImportExportMenuViewModel", "_saveLocationsDataState: ${e.message}")
                    }
                }
                is DataResult.Error -> _saveLocationsDataState.emit(BaseState.errorState(result.message))
            }
        }

    }
    private val _gettingScannedAssetsDataState = MutableStateFlow<BaseState<List<ScannedAssetsEntity>>>(BaseState.idleState)

    val gettingScannedAssetsDataState: StateFlow<BaseState<List<ScannedAssetsEntity>>> = _gettingScannedAssetsDataState
    fun getScannedAssets() {
        viewModelScope.launch {
            when(val result = repository.getScannedAssets()) {
                is DataResult.Loading -> _gettingScannedAssetsDataState.emit(BaseState.loadingState)
                is DataResult.Success<*> -> {
                    try {
                        _gettingScannedAssetsDataState.emit(
                            BaseState.successState(
                                data = result.data as List<ScannedAssetsEntity>,
                                message =result.message
                            )
                        )
                    } catch (e: Exception) {
                        _gettingScannedAssetsDataState.emit(BaseState.errorState(ResponseMessage.Resource(R.string.something_went_wrong)))
                        Log.d("ImportExportMenuViewModel", "_saveLocationsDataState: ${e.message}")
                    }
                }
                is DataResult.Error -> _saveLocationsDataState.emit(BaseState.errorState(result.message))
            }
        }
    }
    private val _gettingNewAssetsDataState = MutableStateFlow<BaseState<List<NewAssetEntity>>>(BaseState.idleState)

    val gettingNewAssetsDataState: StateFlow<BaseState<List<NewAssetEntity>>> = _gettingNewAssetsDataState
    fun getNewAssets() {
        viewModelScope.launch {
            when(val result = repository.getNewAsset()) {
                is DataResult.Loading -> _gettingNewAssetsDataState.emit(BaseState.loadingState)
                is DataResult.Success<*> -> {
                    try {
                        _gettingNewAssetsDataState.emit(
                            BaseState.successState(
                                data = result.data as List<NewAssetEntity>,
                                message =result.message
                            )
                        )
                    } catch (e: Exception) {
                        _gettingNewAssetsDataState.emit(BaseState.errorState(ResponseMessage.Resource(R.string.something_went_wrong)))
                        Log.d("ImportExportMenuViewModel", "_saveLocationsDataState: ${e.message}")
                    }
                }
                is DataResult.Error -> _saveLocationsDataState.emit(BaseState.errorState(result.message))
            }
        }
    }

}