package net.gbs.gbsassettracking.ui.transfer.create

import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.fragment.app.viewModels
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputLayout
import com.honeywell.aidc.BarcodeFailureEvent
import com.honeywell.aidc.BarcodeReadEvent
import com.honeywell.aidc.BarcodeReader
import com.honeywell.aidc.TriggerStateChangeEvent
import dagger.hilt.android.AndroidEntryPoint
import net.gbs.gbsassettracking.R
import net.gbs.gbsassettracking.databinding.FragmentCreateTransferRequestBinding
import net.gbs.gbsassettracking.domain.model.DataResult
import net.gbs.gbsassettracking.domain.model.LocationModel
import net.gbs.gbsassettracking.domain.model.TransferableAsset
import net.gbs.gbsassettracking.tools.MBarcodeReader
import net.gbs.gbsassettracking.tools.Tools
import net.gbs.gbsassettracking.tools.Tools.toText
import net.gbs.gbsassettracking.ui.BaseFragment

@AndroidEntryPoint
class CreateTransferRequestFragment : BaseFragment<FragmentCreateTransferRequestBinding>(FragmentCreateTransferRequestBinding::inflate),
    BarcodeReader.BarcodeListener, BarcodeReader.TriggerListener {

    private val viewModel: CreateTransferRequestViewModel by viewModels()

    private var selectedAsset: TransferableAsset? = null
    private var selectedLocation: LocationModel? = null

    private var resubmitRequestId: Int = -1
    private lateinit var barcodeReader: MBarcodeReader

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        barcodeReader = MBarcodeReader(this, this)
    }

    override val title: String
        get() = if (resubmitRequestId != -1) getString(R.string.resubmit) else getString(R.string.create_transfer_request)
    override val buttonList: List<MaterialButton>
        get() = listOf(binding.submitButton)
    override val inputTextList: List<TextInputLayout>
        get() = listOf(binding.assetCodeLayout, binding.locationCodeLayout, binding.reasonLayout)
    override val toolbarType: ToolbarType
        get() = ToolbarType.BackOnly

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.submit_button -> {
                val reason = Tools.getEditTextText(binding.reasonLayout)
                if (selectedAsset == null) {
                    binding.assetCodeLayout.error = getString(R.string.something_went_wrong)
                    return
                }
                if (selectedLocation == null) {
                    binding.locationCodeLayout.error = getString(R.string.something_went_wrong)
                    return
                }
                loadingDialog.show()
                if (resubmitRequestId != -1) {
                    viewModel.resubmitRequest(resubmitRequestId, selectedAsset!!.assetId, selectedLocation!!.locationId, reason)
                } else {
                    viewModel.submitRequest(selectedAsset!!.assetId, selectedLocation!!.locationId, reason)
                }
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        arguments?.let {
            resubmitRequestId = it.getInt("requestId", -1)
            val preAssetId = it.getInt("assetId", -1)
            val preAssetTag = it.getString("assetTag")
            val preAssetName = it.getString("assetName")
            val preLocationId = it.getInt("toLocationId", -1)
            val preLocationCode = it.getString("toLocationCode")
            val preLocationPath = it.getString("toLocationPath")
            val preReason = it.getString("reason")

            if (resubmitRequestId != -1 && preAssetId != -1) {
                selectedAsset = TransferableAsset(preAssetId, preAssetTag, preAssetName, null, null, 0, null, 0, null, null)
                binding.assetCodeEditText.setText(preAssetTag)
                binding.assetCard.visibility = View.VISIBLE
                binding.assetNameText.text = preAssetName
                binding.assetTagText.text = "${getString(R.string.asset_tag)}: $preAssetTag"
                binding.assetCodeLayout.isEnabled = false // asset cannot change on resubmit

                if (preLocationId != -1) {
                    selectedLocation = LocationModel(preLocationId, preLocationCode, null, preLocationPath)
                    binding.locationCodeEditText.setText(preLocationCode)
                    binding.locationCard.visibility = View.VISIBLE
                    binding.locationNameText.text = preLocationCode
                    binding.locationPathText.text = preLocationPath
                }
                if (!preReason.isNullOrEmpty()) {
                    binding.reasonEditText.setText(preReason)
                }
            }
        }

        binding.assetCodeLayout.setEndIconOnClickListener {
            val query = binding.assetCodeEditText.text.toString().trim()
            if (query.isNotEmpty()) {
                loadingDialog.show()
                viewModel.searchAsset(query)
            }
        }

        binding.locationCodeLayout.setEndIconOnClickListener {
            val query = binding.locationCodeEditText.text.toString().trim()
            if (query.isNotEmpty()) {
                loadingDialog.show()
                viewModel.searchLocation(query)
            }
        }

        binding.assetCodeEditText.setOnEditorActionListener { _, actionId, event ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH ||
                actionId == EditorInfo.IME_ACTION_DONE ||
                actionId == EditorInfo.IME_ACTION_NEXT ||
                event?.keyCode == KeyEvent.KEYCODE_ENTER ||
                actionId == EditorInfo.IME_NULL) {
                val query = binding.assetCodeEditText.text.toString().trim()
                if (query.isNotEmpty()) {
                    loadingDialog.show()
                    viewModel.searchAsset(query)
                }
                true
            } else {
                false
            }
        }

        binding.locationCodeEditText.setOnEditorActionListener { _, actionId, event ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH ||
                actionId == EditorInfo.IME_ACTION_DONE ||
                actionId == EditorInfo.IME_ACTION_NEXT ||
                event?.keyCode == KeyEvent.KEYCODE_ENTER ||
                actionId == EditorInfo.IME_NULL) {
                val query = binding.locationCodeEditText.text.toString().trim()
                if (query.isNotEmpty()) {
                    loadingDialog.show()
                    viewModel.searchLocation(query)
                }
                true
            } else {
                false
            }
        }

        observeViewModel()
    }

    override fun onResume() {
        super.onResume()
        barcodeReader.onResume()
    }

    override fun onPause() {
        super.onPause()
        barcodeReader.onPause()
    }

    override fun onBarcodeEvent(p0: BarcodeReadEvent?) {
        requireActivity().runOnUiThread {
            val scannedData = barcodeReader.scannedData(p0!!)
            if (scannedData.isNotEmpty()) {
                if (selectedAsset == null || binding.assetCodeEditText.hasFocus()) {
                    binding.assetCodeEditText.setText(scannedData)
                    loadingDialog.show()
                    viewModel.searchAsset(scannedData)
                } else {
                    binding.locationCodeEditText.setText(scannedData)
                    loadingDialog.show()
                    viewModel.searchLocation(scannedData)
                }
            }
        }
    }

    override fun onFailureEvent(p0: BarcodeFailureEvent?) {}

    override fun onTriggerEvent(p0: TriggerStateChangeEvent?) {
        barcodeReader.onTrigger(p0)
    }

    private fun observeViewModel() {
        viewModel.assetSearchLiveData.observe(viewLifecycleOwner) { result ->
            when (result) {
                is DataResult.Loading -> {}
                is DataResult.Success -> {
                    loadingDialog.dismiss()
                    val assets = result.data
                    if (!assets.isNullOrEmpty()) {
                        val asset = assets[0]
                        if (!asset.openRequestNo.isNullOrEmpty()) {
                            Tools.errorDialog(requireContext(), "Asset ${asset.assetTag} already has an open request (${asset.openRequestNo}).")
                            return@observe
                        }
                        selectedAsset = asset
                        binding.assetCard.visibility = View.VISIBLE
                        binding.assetNameText.text = asset.assetName ?: asset.assetTag
                        binding.assetTagText.text = "${getString(R.string.asset_tag)}: ${asset.assetTag}"
                        binding.assetLocationText.text = "${getString(R.string.current_location)}: ${asset.locationPath ?: ""}"
                    } else {
                        Tools.errorDialog(requireContext(), "No assets found")
                    }
                }
                is DataResult.Error -> {
                    loadingDialog.dismiss()
                    Tools.errorDialog(requireContext(), result.message?.toText(requireContext()) ?: getString(R.string.something_went_wrong))
                }
            }
        }

        viewModel.locationSearchLiveData.observe(viewLifecycleOwner) { result ->
            when (result) {
                is DataResult.Loading -> {}
                is DataResult.Success -> {
                    loadingDialog.dismiss()
                    val locations = result.data
                    if (!locations.isNullOrEmpty()) {
                        val loc = locations[0]
                        selectedLocation = loc
                        binding.locationCard.visibility = View.VISIBLE
                        binding.locationNameText.text = loc.locationName ?: loc.locationCode
                        binding.locationPathText.text = loc.locationPath ?: ""
                    } else {
                        Tools.errorDialog(requireContext(), "No locations found")
                    }
                }
                is DataResult.Error -> {
                    loadingDialog.dismiss()
                    Tools.errorDialog(requireContext(), result.message?.toText(requireContext()) ?: getString(R.string.something_went_wrong))
                }
            }
        }

        viewModel.submitLiveData.observe(viewLifecycleOwner) { result ->
            when (result) {
                is DataResult.Loading -> {}
                is DataResult.Success -> {
                    loadingDialog.dismiss()
                    Tools.showSuccessAlerter(result.message?.toText(requireContext()) ?: getString(R.string.saved_successfully), requireActivity())
                    Tools.back(this)
                }
                is DataResult.Error -> {
                    loadingDialog.dismiss()
                    Tools.errorDialog(requireContext(), result.message?.toText(requireContext()) ?: getString(R.string.something_went_wrong))
                }
            }
        }
    }
}
