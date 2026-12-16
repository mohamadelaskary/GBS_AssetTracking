package net.gbs.gbsassettracking.ui.transfer.my_requests

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import net.gbs.gbsassettracking.data.remote.dto.GetMyRequestsDto
import net.gbs.gbsassettracking.domain.model.ApprovalRequest
import net.gbs.gbsassettracking.domain.model.DataResult
import net.gbs.gbsassettracking.domain.repository.Repository
import javax.inject.Inject

@HiltViewModel
class MyRequestsViewModel @Inject constructor(
    application: Application,
    private val repository: Repository
) : AndroidViewModel(application) {

    private val _requestsLiveData = MutableLiveData<DataResult<List<ApprovalRequest>>>()
    val requestsLiveData: LiveData<DataResult<List<ApprovalRequest>>> = _requestsLiveData

    fun fetchMyRequests() {
        viewModelScope.launch {
            _requestsLiveData.value = DataResult.Loading()
            val req = GetMyRequestsDto(null, null, null, null, null)
            _requestsLiveData.value = repository.getMyRequests(req)
        }
    }
}
