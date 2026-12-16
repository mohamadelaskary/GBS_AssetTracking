package net.gbs.gbsassettracking.ui.transfer.create

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import net.gbs.gbsassettracking.data.remote.dto.ResubmitAssetTransferRequestDto
import net.gbs.gbsassettracking.data.remote.dto.SubmitAssetTransferRequestDto
import net.gbs.gbsassettracking.domain.model.ApprovalRequest
import net.gbs.gbsassettracking.domain.model.DataResult
import net.gbs.gbsassettracking.domain.model.LocationModel
import net.gbs.gbsassettracking.domain.model.TransferableAsset
import net.gbs.gbsassettracking.domain.repository.Repository
import javax.inject.Inject

@HiltViewModel
class CreateTransferRequestViewModel @Inject constructor(
    application: Application,
    private val repository: Repository
) : AndroidViewModel(application) {

    private val _assetSearchLiveData = MutableLiveData<DataResult<List<TransferableAsset>>>()
    val assetSearchLiveData: LiveData<DataResult<List<TransferableAsset>>> = _assetSearchLiveData

    private val _locationSearchLiveData = MutableLiveData<DataResult<List<LocationModel>>>()
    val locationSearchLiveData: LiveData<DataResult<List<LocationModel>>> = _locationSearchLiveData

    private val _submitLiveData = MutableLiveData<DataResult<ApprovalRequest>>()
    val submitLiveData: LiveData<DataResult<ApprovalRequest>> = _submitLiveData

    fun searchAsset(search: String) {
        viewModelScope.launch {
            _assetSearchLiveData.value = repository.getTransferableAssets(search)
        }
    }

    fun searchLocation(search: String) {
        viewModelScope.launch {
            _locationSearchLiveData.value = repository.getLocations(search)
        }
    }

    fun submitRequest(assetId: Int, toLocationId: Int, reason: String?) {
        viewModelScope.launch {
            val request = SubmitAssetTransferRequestDto(assetId, toLocationId, reason)
            _submitLiveData.value = repository.submitAssetTransferRequest(request)
        }
    }

    fun resubmitRequest(requestId: Int, assetId: Int, toLocationId: Int, reason: String?) {
        viewModelScope.launch {
            val request = ResubmitAssetTransferRequestDto(requestId, assetId, toLocationId, reason)
            _submitLiveData.value = repository.resubmitAssetTransferRequest(request)
        }
    }
}
