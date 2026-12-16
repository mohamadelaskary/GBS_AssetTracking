package net.gbs.gbsassettracking.ui.import_export.import_data_from_api

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import net.gbs.gbsassettracking.R
import net.gbs.gbsassettracking.domain.model.DataResult
import net.gbs.gbsassettracking.domain.model.ResponseMessage
import net.gbs.gbsassettracking.domain.repository.Repository
import net.gbs.gbsassettracking.ui.state.BaseState
import javax.inject.Inject

@HiltViewModel
class ImportDataFromApiViewModel@Inject constructor(
    private val repository: Repository
) : ViewModel() {
    private val _importOnlineDataState = MutableStateFlow<BaseState<Int>>(BaseState.idleState)
    val importOnlineDataState: StateFlow<BaseState<Int>> = _importOnlineDataState
    fun importOnlineData(inventoryOrderId: Int, userId: String) {
        viewModelScope.launch {
            repository.getInventoryOrderDataForBulkScan(inventoryOrderId,userId).collect {
                when(it){
                    is DataResult.Loading -> _importOnlineDataState.emit( BaseState.loadingState)
                    is DataResult.Success<*> -> {
                        try{
                            _importOnlineDataState.emit(BaseState.successState(data = it.data as Int,it.message))
                        } catch (e: Exception){
                            _importOnlineDataState.emit(BaseState.errorState(ResponseMessage.Resource(R.string.something_went_wrong)))
                            Log.d("SettingsViewModel", "importUsersData: ${e.message}")
                        }
                    }
                    is DataResult.Error -> _importOnlineDataState.emit(BaseState.errorState(it.message))
                }
            }

        }
    }
}