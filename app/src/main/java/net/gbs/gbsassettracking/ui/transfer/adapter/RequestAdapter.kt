package net.gbs.gbsassettracking.ui.transfer.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import net.gbs.gbsassettracking.databinding.ItemRequestCardBinding
import net.gbs.gbsassettracking.domain.model.ApprovalRequest

class RequestAdapter(
    private val onItemClick: (ApprovalRequest) -> Unit
) : ListAdapter<ApprovalRequest, RequestAdapter.RequestViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RequestViewHolder {
        val binding = ItemRequestCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return RequestViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RequestViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class RequestViewHolder(private val binding: ItemRequestCardBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: ApprovalRequest) {
            binding.requestNoText.text = item.requestNo ?: "Request #${item.requestId}"
            binding.statusBadge.text = item.statusName ?: "Status ${item.status}"

            val asset = item.assetTransfer
            if (asset != null) {
                binding.assetInfoText.text = "Asset: ${asset.assetName ?: ""} (${asset.assetTag ?: ""})"
                binding.assetInfoText.visibility = android.view.View.VISIBLE
            } else {
                binding.assetInfoText.visibility = android.view.View.GONE
            }

            binding.stepInfoText.text = "Step ${item.currentStepOrder} of ${item.totalSteps}: ${item.currentStepName ?: ""}"
            binding.dateText.text = item.lastSubmittedAt ?: item.requestedAt ?: ""

            binding.root.setOnClickListener {
                onItemClick(item)
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<ApprovalRequest>() {
        override fun areItemsTheSame(oldItem: ApprovalRequest, newItem: ApprovalRequest): Boolean {
            return oldItem.requestId == newItem.requestId
        }

        override fun areContentsTheSame(oldItem: ApprovalRequest, newItem: ApprovalRequest): Boolean {
            return oldItem == newItem
        }
    }
}
