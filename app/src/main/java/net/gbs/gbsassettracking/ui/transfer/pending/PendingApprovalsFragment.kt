package net.gbs.gbsassettracking.ui.transfer.pending

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputLayout
import dagger.hilt.android.AndroidEntryPoint
import net.gbs.gbsassettracking.R
import net.gbs.gbsassettracking.databinding.FragmentPendingApprovalsBinding
import net.gbs.gbsassettracking.domain.model.DataResult
import net.gbs.gbsassettracking.tools.Tools
import net.gbs.gbsassettracking.tools.Tools.toText
import net.gbs.gbsassettracking.ui.transfer.adapter.RequestAdapter
import net.gbs.gbsassettracking.ui.BaseFragment

@AndroidEntryPoint
class PendingApprovalsFragment : BaseFragment<FragmentPendingApprovalsBinding>(FragmentPendingApprovalsBinding::inflate) {

    private val viewModel: PendingApprovalsViewModel by viewModels()
    private lateinit var requestAdapter: RequestAdapter

    override val title: String
        get() = getString(R.string.pending_approvals)
    override val buttonList: List<MaterialButton>
        get() = listOf()
    override val inputTextList: List<TextInputLayout>
        get() = listOf()
    override val toolbarType: ToolbarType
        get() = ToolbarType.BackOnly

    override fun onClick(v: View?) {}

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        requestAdapter = RequestAdapter { request ->
            val bundle = Bundle().apply {
                putInt("requestId", request.requestId)
            }
            navController.navigate(R.id.action_pendingApprovalsFragment_to_requestDetailsFragment, bundle)
        }

        binding.pendingRecyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = requestAdapter
        }

        observeViewModel()
    }

    override fun onResume() {
        super.onResume()
        viewModel.fetchPendingApprovals()
    }

    private fun observeViewModel() {
        viewModel.pendingLiveData.observe(viewLifecycleOwner) { result ->
            when (result) {
                is DataResult.Loading -> loadingDialog.show()
                is DataResult.Success -> {
                    loadingDialog.dismiss()
                    val list = result.data
                    if (!list.isNullOrEmpty()) {
                        requestAdapter.submitList(list)
                    } else {
                        requestAdapter.submitList(emptyList())
                        Tools.errorDialog(requireContext(), "No pending approvals found")
                    }
                }
                is DataResult.Error -> {
                    loadingDialog.dismiss()
                    Tools.errorDialog(requireContext(), result.message?.toText(requireContext()) ?: getString(R.string.something_went_wrong))
                }
            }
        }
    }
}
