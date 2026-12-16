package net.gbs.gbsassettracking.ui.start_tracking.assets_list_bottom_sheet

import android.content.Context
import android.os.Bundle
import android.view.ViewGroup
import com.google.android.material.bottomsheet.BottomSheetDialog
import net.gbs.gbsassettracking.databinding.AssetsListBottomSheetLayoutBinding
import net.gbs.gbsassettracking.domain.model.AssetsInLocation

class AssetsListBottomSheet(private val context: Context,var assetsList : List<AssetsInLocation>): BottomSheetDialog(context) {
    private var _binding: AssetsListBottomSheetLayoutBinding? = null
    private val binding get() = _binding!!
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = AssetsListBottomSheetLayoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setUpAssetsRecyclerView()
    }
    private lateinit var assetsAdapter : AssetsListAdapter
    private fun setUpAssetsRecyclerView() {
        assetsAdapter = AssetsListAdapter()
        binding.assetsList.adapter = assetsAdapter
    }

    override fun onStart() {
        super.onStart()
        val sortedAssetsList = assetsList.sortedBy { it.isScanned }.reversed()
        assetsAdapter.assetsInLocation = sortedAssetsList
        val scannedListCount = assetsList.count { it.isScanned }
        binding.scannedAssetsCount.text = scannedListCount.toString()
        binding.totalAssetsCount.text = assetsList.size.toString()
        val bottomSheet = findViewById<ViewGroup>(
            com.google.android.material.R.id.design_bottom_sheet
        )

        bottomSheet?.let {
            val behavior = com.google.android.material.bottomsheet.BottomSheetBehavior.from(it)

            it.layoutParams.height = ViewGroup.LayoutParams.MATCH_PARENT
            behavior.state = com.google.android.material.bottomsheet.BottomSheetBehavior.STATE_EXPANDED
            behavior.skipCollapsed = true
        }
    }

    override fun onStop() {
        super.onStop()
        _binding = null
    }
}