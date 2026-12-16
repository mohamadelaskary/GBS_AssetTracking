package net.gbs.gbsassettracking.ui.transfer.details

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import net.gbs.gbsassettracking.data.remote.dto.ApproveRequestDto
import net.gbs.gbsassettracking.data.remote.dto.CancelRequestDto
import net.gbs.gbsassettracking.data.remote.dto.RejectRequestDto
import net.gbs.gbsassettracking.domain.model.ApprovalRequest
import net.gbs.gbsassettracking.domain.model.DataResult
import net.gbs.gbsassettracking.domain.repository.Repository
import javax.inject.Inject

@HiltViewModel
class RequestDetailsViewModel @Inject constructor(
    application: Application,
    private val repository: Repository
) : AndroidViewModel(application) {

    private val _requestDetailsLiveData = MutableLiveData<DataResult<ApprovalRequest>>()
    val requestDetailsLiveData: LiveData<DataResult<ApprovalRequest>> = _requestDetailsLiveData

    private val _actionLiveData = MutableLiveData<DataResult<ApprovalRequest>>()
    val actionLiveData: LiveData<DataResult<ApprovalRequest>> = _actionLiveData

    fun fetchDetails(requestId: Int) {
        viewModelScope.launch {
            _requestDetailsLiveData.value = DataResult.Loading()
            _requestDetailsLiveData.value = repository.getRequestDetails(requestId)
        }
    }

    fun approve(requestId: Int, comments: String?) {
        viewModelScope.launch {
            _actionLiveData.value = DataResult.Loading()
            _actionLiveData.value = repository.approveRequest(ApproveRequestDto(requestId, comments))
        }
    }

    fun reject(requestId: Int, comments: String) {
        viewModelScope.launch {
            _actionLiveData.value = DataResult.Loading()
            _actionLiveData.value = repository.rejectRequest(RejectRequestDto(requestId, comments))
        }
    }

    fun cancel(requestId: Int, comments: String?) {
        viewModelScope.launch {
            _actionLiveData.value = DataResult.Loading()
            _actionLiveData.value = repository.cancelRequest(CancelRequestDto(requestId, comments))
        }
    }
}
