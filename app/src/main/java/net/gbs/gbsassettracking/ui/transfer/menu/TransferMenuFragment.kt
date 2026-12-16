package net.gbs.gbsassettracking.ui.transfer.menu

import android.os.Bundle
import android.view.View
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputLayout
import net.gbs.gbsassettracking.R
import net.gbs.gbsassettracking.databinding.FragmentTransferMenuBinding
import net.gbs.gbsassettracking.ui.BaseFragment

class TransferMenuFragment : BaseFragment<FragmentTransferMenuBinding>(FragmentTransferMenuBinding::inflate) {
    override val title: String
        get() = getString(R.string.transfer_assets)
    override val buttonList: List<MaterialButton>
        get() = listOf(binding.createTransferRequest, binding.myRequests, binding.pendingApprovals)
    override val inputTextList: List<TextInputLayout>
        get() = listOf()
    override val toolbarType: ToolbarType
        get() = ToolbarType.BackOnly

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.create_transfer_request -> {
                navController.navigate(R.id.action_transferMenuFragment_to_createTransferRequestFragment)
            }
            R.id.my_requests -> {
                navController.navigate(R.id.action_transferMenuFragment_to_myRequestsFragment)
            }
            R.id.pending_approvals -> {
                navController.navigate(R.id.action_transferMenuFragment_to_pendingApprovalsFragment)
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
    }
}
