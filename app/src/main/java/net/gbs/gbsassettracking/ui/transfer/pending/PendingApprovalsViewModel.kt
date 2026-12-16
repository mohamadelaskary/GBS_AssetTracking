package net.gbs.gbsassettracking.ui.transfer.pending

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import net.gbs.gbsassettracking.domain.model.ApprovalRequest
import net.gbs.gbsassettracking.domain.model.DataResult
import net.gbs.gbsassettracking.domain.repository.Repository
import javax.inject.Inject

@HiltViewModel
class PendingApprovalsViewModel @Inject constructor(
    application: Application,
    private val repository: Repository
) : AndroidViewModel(application) {

    private val _pendingLiveData = MutableLiveData<DataResult<List<ApprovalRequest>>>()
    val pendingLiveData: LiveData<DataResult<List<ApprovalRequest>>> = _pendingLiveData

    fun fetchPendingApprovals() {
        viewModelScope.launch {
            _pendingLiveData.value = DataResult.Loading()
            _pendingLiveData.value = repository.getMyPendingApprovals()
        }
    }
}
