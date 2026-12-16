package net.gbs.gbsassettracking.ui.transfer.details

import android.app.AlertDialog
import android.os.Bundle
import android.view.View
import android.widget.EditText
import androidx.fragment.app.viewModels
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputLayout
import dagger.hilt.android.AndroidEntryPoint
import net.gbs.gbsassettracking.R
import net.gbs.gbsassettracking.databinding.FragmentRequestDetailsBinding
import net.gbs.gbsassettracking.domain.model.ApprovalRequest
import net.gbs.gbsassettracking.domain.model.DataResult
import net.gbs.gbsassettracking.tools.Tools
import net.gbs.gbsassettracking.tools.Tools.toText
import net.gbs.gbsassettracking.ui.BaseFragment

@AndroidEntryPoint
class RequestDetailsFragment : BaseFragment<FragmentRequestDetailsBinding>(FragmentRequestDetailsBinding::inflate) {

    private val viewModel: RequestDetailsViewModel by viewModels()
    private var requestId: Int = -1
    private var currentRequest: ApprovalRequest? = null

    override val title: String
        get() = getString(R.string.request_details)
    override val buttonList: List<MaterialButton>
        get() = listOf(binding.approveButton, binding.rejectButton, binding.resubmitButton, binding.cancelButton)
    override val inputTextList: List<TextInputLayout>
        get() = listOf()
    override val toolbarType: ToolbarType
        get() = ToolbarType.BackOnly

    override fun onClick(v: View?) {
        val req = currentRequest ?: return
        when (v?.id) {
            R.id.approve_button -> {
                showCommentDialog(getString(R.string.approve)) { comment ->
                    viewModel.approve(req.requestId, comment)
                }
            }
            R.id.reject_button -> {
                showRequiredCommentDialog { reason ->
                    viewModel.reject(req.requestId, reason)
                }
            }
            R.id.resubmit_button -> {
                val asset = req.assetTransfer
                val bundle = Bundle().apply {
                    putInt("requestId", req.requestId)
                    if (asset != null) {
                        putInt("assetId", asset.assetId)
                        putString("assetTag", asset.assetTag)
                        putString("assetName", asset.assetName)
                        putInt("toLocationId", asset.toLocationId)
                        putString("toLocationCode", asset.toLocationCode)
                        putString("toLocationPath", asset.toLocationPath)
                        putString("reason", asset.reason)
                    }
                }
                navController.navigate(R.id.action_requestDetailsFragment_to_createTransferRequestFragment, bundle)
            }
            R.id.cancel_button -> {
                AlertDialog.Builder(requireContext())
                    .setTitle(getString(R.string.warning))
                    .setMessage(getString(R.string.confirm_cancel))
                    .setPositiveButton(getString(R.string.yes)) { _, _ ->
                        viewModel.cancel(req.requestId, null)
                    }
                    .setNegativeButton(getString(R.string.cancel), null)
                    .show()
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        requestId = arguments?.getInt("requestId", -1) ?: -1

        observeViewModel()
    }

    override fun onResume() {
        super.onResume()
        if (requestId != -1) {
            viewModel.fetchDetails(requestId)
        }
    }

    private fun observeViewModel() {
        viewModel.requestDetailsLiveData.observe(viewLifecycleOwner) { result ->
            when (result) {
                is DataResult.Loading -> loadingDialog.show()
                is DataResult.Success -> {
                    loadingDialog.dismiss()
                    bindData(result.data)
                }
                is DataResult.Error -> {
                    loadingDialog.dismiss()
                    Tools.errorDialog(requireContext(), result.message?.toText(requireContext()) ?: getString(R.string.something_went_wrong))
                }
            }
        }

        viewModel.actionLiveData.observe(viewLifecycleOwner) { result ->
            when (result) {
                is DataResult.Loading -> loadingDialog.show()
                is DataResult.Success -> {
                    loadingDialog.dismiss()
                    Tools.showSuccessAlerter(result.message?.toText(requireContext()) ?: getString(R.string.saved_successfully), requireActivity())
                    bindData(result.data)
                }
                is DataResult.Error -> {
                    loadingDialog.dismiss()
                    Tools.errorDialog(requireContext(), result.message?.toText(requireContext()) ?: getString(R.string.something_went_wrong))
                }
            }
        }
    }

    private fun bindData(request: ApprovalRequest) {
        currentRequest = request
        binding.requestNoTitle.text = request.requestNo ?: "Request #${request.requestId}"
        binding.statusBadge.text = request.statusName ?: "Status ${request.status}"
        binding.workflowText.text = "${getString(R.string.workflow)}: ${request.workflowName ?: ""}"
        binding.currentStepText.text = "Step ${request.currentStepOrder} of ${request.totalSteps}: ${request.currentStepName ?: ""}"

        val lastRej = request.lastRejection
        if (request.status == 2 && lastRej != null) {
            binding.rejectionCard.visibility = View.VISIBLE
            binding.rejectionReasonText.text = "Reason: ${lastRej.reason ?: ""} (Step: ${lastRej.stepName ?: ""})"
        } else {
            binding.rejectionCard.visibility = View.GONE
        }

        val asset = request.assetTransfer
        if (asset != null) {
            binding.assetNameText.text = "${asset.assetName ?: ""} (${asset.assetTag ?: ""})"
            binding.routeText.text = "From: ${asset.fromLocationPath ?: asset.fromLocationCode ?: ""} -> To: ${asset.toLocationPath ?: asset.toLocationCode ?: ""}"
            binding.reasonText.text = "Reason: ${asset.reason ?: ""}"
        }

        val stepsBuilder = StringBuilder()
        request.steps?.forEach { step ->
            stepsBuilder.append("${step.stepOrder}. ${step.stepName} - ${step.statusName}\n")
            if (!step.comments.isNullOrEmpty()) {
                stepsBuilder.append("   Comments: ${step.comments}\n")
            }
        }
        binding.stepsContentText.text = stepsBuilder.toString()

        binding.approveButton.visibility = if (request.canApprove) View.VISIBLE else View.GONE
        binding.rejectButton.visibility = if (request.canReject) View.VISIBLE else View.GONE
        binding.resubmitButton.visibility = if (request.canResubmit || request.status == 2) View.VISIBLE else View.GONE
        binding.cancelButton.visibility = if (request.canCancel) View.VISIBLE else View.GONE
    }

    private fun showCommentDialog(title: String, onConfirmed: (String?) -> Unit) {
        val input = EditText(requireContext())
        input.hint = getString(R.string.enter_comments)
        AlertDialog.Builder(requireContext())
            .setTitle(title)
            .setView(input)
            .setPositiveButton(getString(R.string.ok)) { _, _ ->
                onConfirmed(input.text.toString().trim().takeIf { it.isNotEmpty() })
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }

    private fun showRequiredCommentDialog(onConfirmed: (String) -> Unit) {
        val input = EditText(requireContext())
        input.hint = getString(R.string.enter_reason)
        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.reject))
            .setMessage(getString(R.string.confirm_reject))
            .setView(input)
            .setPositiveButton(getString(R.string.ok)) { _, _ ->
                val text = input.text.toString().trim()
                if (text.isNotEmpty()) {
                    onConfirmed(text)
                } else {
                    Tools.errorDialog(requireContext(), getString(R.string.something_went_wrong))
                }
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }
}
