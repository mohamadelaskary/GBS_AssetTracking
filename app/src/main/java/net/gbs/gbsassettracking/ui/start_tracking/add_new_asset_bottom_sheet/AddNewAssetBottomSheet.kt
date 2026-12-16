package net.gbs.gbsassettracking.ui.start_tracking.add_new_asset_bottom_sheet

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.widget.ArrayAdapter
import com.google.android.material.bottomsheet.BottomSheetDialog
import net.gbs.gbsassettracking.R
import net.gbs.gbsassettracking.databinding.AddNewAssetBottomSheetLayoutBinding
import net.gbs.gbsassettracking.domain.model.AssetCondition
import net.gbs.gbsassettracking.tools.Tools
import net.gbs.gbsassettracking.tools.Tools.getEditTextValue

class AddNewAssetBottomSheet(private val context: Context,private val onAddNewAssetSaveButtonClicked: OnAssNewAssetSaveButtonClicked) : BottomSheetDialog(context) {
    private lateinit var binding: AddNewAssetBottomSheetLayoutBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = AddNewAssetBottomSheetLayoutBinding.inflate(layoutInflater)
        setContentView(binding.root)
        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        setCanceledOnTouchOutside(true)
        Tools.clearInputLayoutError(listOf(binding.assetName,binding.assetDescription,binding.assetCondition))
        binding.save.setOnClickListener {
            val assetName = getEditTextValue(binding.assetName)
            val assetDescription = getEditTextValue(binding.assetDescription)
            if (isReadyToSave(assetName,assetDescription)){
                onAddNewAssetSaveButtonClicked.onAssNewAssetSaveButtonClicked(
                    assetName,
                    assetDescription,
                    selectedAssetCondition!!.assetConditionId
                )
            }
        }
        binding.assetConditionSpinner.setOnItemClickListener { parent, view, position, id ->
            selectedAssetCondition = assetConditionsList[position]
        }
    }

    private fun isReadyToSave(assetName: String, assetDescription: String): Boolean {
        var isReady = true
        if (assetName.isEmpty()){
            isReady = false
            binding.assetName.error = context.getString(R.string.asset_name_is_required)
        }
        if (assetDescription.isEmpty()) {
            isReady = false
            binding.assetDescription.error =
                context.getString(R.string.asset_description_is_required)
        }
        if (selectedAssetCondition == null) {
            isReady = false
            binding.assetCondition.error = context.getString(R.string.asset_condition_is_required)
        }
        return isReady
    }

    interface OnAssNewAssetSaveButtonClicked{
        fun onAssNewAssetSaveButtonClicked(assetName:String,assetDescription:String,assetConditionId:Int)
    }

    var assetConditionsList = listOf<AssetCondition>()
    private var selectedAssetCondition: AssetCondition? = null
    override fun onStart() {
        super.onStart()
        val adapter = ArrayAdapter(
            context,
            android.R.layout.simple_spinner_dropdown_item,
            assetConditionsList
        )
        binding.assetConditionSpinner.setAdapter(adapter)
    }
}