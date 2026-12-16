package net.gbs.gbsassettracking.ui.start_tracking.assets_list_bottom_sheet

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import net.gbs.gbsassettracking.R
import net.gbs.gbsassettracking.databinding.AssetItemBinding
import net.gbs.gbsassettracking.domain.model.AssetsInLocation


class AssetsListAdapter: RecyclerView.Adapter<AssetsListAdapter.AssetsInLocationViewHolder>() {
    var assetsInLocation : List<AssetsInLocation> = listOf()
        set(value) {
            field = value
            notifyDataSetChanged()
        }
    class AssetsInLocationViewHolder(private val binding: AssetItemBinding) : RecyclerView.ViewHolder(binding.root){
        fun bind(item: AssetsInLocation) {
            binding.assetBarcode.text = item.assetTag
            binding.assetDescription.text = item.assetName
            if (item.isScanned){
                if (item.isInSameLocation)
                    binding.root.setBackgroundResource(R.drawable.exist_asset_item_background)
                else
                    binding.root.setBackgroundResource(R.drawable.different_place_asset_background)
            } else {
                binding.root.setBackgroundResource(R.drawable.default_asset_item_background)
            }
        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): AssetsInLocationViewHolder {
        val binding = AssetItemBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return AssetsInLocationViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: AssetsInLocationViewHolder,
        position: Int
    ) {
        val item = assetsInLocation[position]
        holder.bind(item)
    }

    override fun getItemCount(): Int {
        return assetsInLocation.size
    }
}