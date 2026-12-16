package net.gbs.gbsassettracking.ui.select_location

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import net.gbs.gbsassettracking.data.remote.dto.ScannedLocationDto
import net.gbs.gbsassettracking.data.remote.dto.ScopeStructureResponse
import net.gbs.gbsassettracking.domain.model.DataResult
import net.gbs.gbsassettracking.domain.model.LocationLevel
import net.gbs.gbsassettracking.domain.model.ResponseMessage
import net.gbs.gbsassettracking.domain.model.ScannedLocation
import net.gbs.gbsassettracking.domain.model.ScopeLocation
import net.gbs.gbsassettracking.domain.repository.Repository
import net.gbs.gbsassettracking.ui.state.BaseState
import net.gbs.gbsassettracking.ui.state.BaseState.*
import javax.inject.Inject

@HiltViewModel
class SelectLocationViewModel @Inject constructor(
    private val repository: Repository
) : ViewModel() {
    private val _getLocationLevelsState = MutableSharedFlow<BaseState<List<LocationLevel>>>()
    val getLocationLevelsState: SharedFlow<BaseState<List<LocationLevel>>> = _getLocationLevelsState.asSharedFlow()
    fun getLocationLevels(selectedInventoryOrderId:Int, userId:String,isOnline: Boolean) {
        viewModelScope.launch {
            try {
                _getLocationLevelsState.emit(loadingState)
                val getLocationLevelsResult = repository.getOrderScopeLocationsStructure(selectedInventoryOrderId,userId,isOnline)
                when(getLocationLevelsResult){
                    is DataResult.Error -> _getLocationLevelsState.emit(errorState(getLocationLevelsResult.message))
                    is DataResult.Success<*> -> _getLocationLevelsState.emit(
                        successState(
                            data = getLocationLevelsResult.data as List<LocationLevel>,
                            message = getLocationLevelsResult.message
                        )
                    )

                    is DataResult.Loading -> {}
                }
            } catch (ex: Exception) {
                _getLocationLevelsState.emit(errorState(ResponseMessage.Dynamic(ex.message ?: "Unknown error")))
            }
        }
    }
    private val _getLocationsState = MutableSharedFlow<BaseState<List<ScopeLocation>>>()
    val getLocationsState: SharedFlow<BaseState<List<ScopeLocation>>> = _getLocationsState.asSharedFlow()
    fun getLocations(inventoryOrderId: Int, userId: String, id: Int,isOnline: Boolean) {
        viewModelScope.launch {
            try {
                _getLocationLevelsState.emit(loadingState)
                val getLocationsResult = repository.getOrderScopeLocations(inventoryOrderId,userId,id, isOnline)
                when(getLocationsResult){
                    is DataResult.Error -> _getLocationsState.emit(errorState(getLocationsResult.message))
                    is DataResult.Success<*> -> _getLocationsState.emit(
                        successState(
                            data = getLocationsResult.data as List<ScopeLocation>,
                            message = getLocationsResult.message
                        )
                    )

                    is DataResult.Loading -> {}
                }
            } catch (ex: Exception) {
                _getLocationsState.emit(errorState(ResponseMessage.Dynamic(ex.message ?: "Unknown error")))
            }
        }
    }
    private val _getScannedLocationDataState = MutableSharedFlow<BaseState<ScannedLocation>>()
    val getScannedLocationDataState: SharedFlow<BaseState<ScannedLocation>> = _getScannedLocationDataState.asSharedFlow()
    fun getScannedLocationData(inventoryOrderId: Int, userId: String, locationCode: String,isOnline: Boolean) {
        viewModelScope.launch {
            try {
                _getLocationLevelsState.emit(loadingState)
                val getScannedLocationDataResult = repository.getScannedLocation(inventoryOrderId,userId,locationCode,isOnline)
                when(getScannedLocationDataResult) {
                    is DataResult.Error -> _getScannedLocationDataState.emit(errorState(getScannedLocationDataResult.message))
                    is DataResult.Success<*> -> _getScannedLocationDataState.emit(
                        successState(
                            data = getScannedLocationDataResult.data as ScannedLocation,
                            message = getScannedLocationDataResult.message
                        )
                    )

                    is DataResult.Loading -> {}
                }
            } catch (ex: Exception) {
                _getScannedLocationDataState.emit(errorState(ResponseMessage.Dynamic(ex.message ?: "Unknown error")))
            }
        }
    }
}