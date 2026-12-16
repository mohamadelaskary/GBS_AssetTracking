package net.gbs.gbsassettracking.ui.start_tracking

import android.Manifest.permission.*
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import androidx.fragment.app.viewModels
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.View.GONE
import android.view.View.VISIBLE
import android.widget.ArrayAdapter
import android.widget.FrameLayout
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputLayout
import com.honeywell.aidc.BarcodeFailureEvent
import com.honeywell.aidc.BarcodeReadEvent
import com.honeywell.aidc.BarcodeReader
import com.honeywell.aidc.TriggerStateChangeEvent
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import net.gbs.gbsassettracking.MainActivity
import net.gbs.gbsassettracking.R
import net.gbs.gbsassettracking.data.local.BaseUrlManager
import net.gbs.gbsassettracking.data.remote.dto.ScannedAssetDto
import net.gbs.gbsassettracking.databinding.FragmentStartTrackingBinding
import net.gbs.gbsassettracking.domain.model.Asset
import net.gbs.gbsassettracking.domain.model.AssetCondition
import net.gbs.gbsassettracking.domain.model.AssetsInLocation
import net.gbs.gbsassettracking.domain.model.InventoryOrder
import net.gbs.gbsassettracking.domain.model.ScannedAsset
import net.gbs.gbsassettracking.domain.model.ScopeLocation
import net.gbs.gbsassettracking.tools.MBarcodeReader
import net.gbs.gbsassettracking.tools.Tools.errorDialog
import net.gbs.gbsassettracking.tools.Tools.showSuccessAlerter
import net.gbs.gbsassettracking.tools.Tools.toText
import net.gbs.gbsassettracking.ui.BaseFragment
import net.gbs.gbsassettracking.ui.login.LoginFragment
import net.gbs.gbsassettracking.ui.login.LoginFragment.Companion.userId
import net.gbs.gbsassettracking.ui.select_location.SelectLocationFragment.Companion.SELECTED_INVENTORY_ORDER_KEY
import net.gbs.gbsassettracking.ui.select_location.SelectLocationFragment.Companion.SELECTED_LOCATION_KEY
import net.gbs.gbsassettracking.ui.start_tracking.add_new_asset_bottom_sheet.AddNewAssetBottomSheet
import net.gbs.gbsassettracking.ui.start_tracking.assets_list_bottom_sheet.AssetsListBottomSheet
import net.gbs.gbsassettracking.ui.state.BaseState
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.ByteArrayOutputStream


@AndroidEntryPoint
class StartTrackingFragment : BaseFragment<FragmentStartTrackingBinding>(
    FragmentStartTrackingBinding::inflate
), BarcodeReader.BarcodeListener, BarcodeReader.TriggerListener {

    private val viewModel: StartTrackingViewModel by viewModels()
    override val title: String
        get() = getString(R.string.s_t_a_r_t_t_r_a_c_k_i_n_g)
    override val buttonList: List<MaterialButton>
        get() = listOf(binding.save,binding.assetsList)
    override val inputTextList: List<TextInputLayout>
        get() = listOf()
    override val toolbarType: ToolbarType
        get() = ToolbarType.Both

    override fun onClick(v: View?) {
        when(v?.id) {
            R.id.save -> {
                val currentAssetData = assetData
                val currentInventoryScanId = inventoryScanId
                if (currentAssetData != null && currentAssetData.assetTag != null) {
                    if (selectedAssetCondition != null) {
                        viewModel.updateAssetConditions(
                            inventoryScanId = currentInventoryScanId,
                            userId = LoginFragment.userId,
                            conditionId = selectedAssetCondition!!.assetConditionId,
                            assetTag = currentAssetData.assetTag!!,
                            isOnline(),
                        )
                    }
                    if (imagePart != null && currentInventoryScanId != null) {
                        viewModel.updateAssetImage(
                            imagePart = imagePart!!,
                            inventoryScanId = currentInventoryScanId,
                            userId = LoginFragment.userId,
                            assetId = currentAssetData.assetId
                        )
                    }
                } else {
                    Toast.makeText(requireContext(), "Please scan asset first", Toast.LENGTH_SHORT).show()
                }
            }

            R.id.assets_list -> {
                if (inventoryOrder != null && selectedLocation != null)
                    viewModel.getAssetsInLocation(inventoryOrder!!.inventoryOrderId,userId,selectedLocation?.locationId!!,isOnline())
            }
        }
    }
    private lateinit var barcodeReader: MBarcodeReader
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        barcodeReader = MBarcodeReader(this,this)
    }
    private var selectedLocation : ScopeLocation? = null
    private var inventoryOrder : InventoryOrder? = null
    private var addNewAssetBottomSheet: AddNewAssetBottomSheet? = null
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setUpAssetConditionsSpinner()
        observeStates()
        selectedLocation = ScopeLocation.fromJson(requireArguments().getString(SELECTED_LOCATION_KEY)!!)
        inventoryOrder = InventoryOrder.fromJson(requireArguments().getString(SELECTED_INVENTORY_ORDER_KEY)!!)
        fillInventoryData()
        binding.addEditImage.setOnClickListener{
            checkPermissionAndOpenCamera()
        }
        binding.addNewAsset.setOnClickListener{
            addNewAssetBottomSheet = AddNewAssetBottomSheet(
                context = requireContext(),
                onAddNewAssetSaveButtonClicked = object : AddNewAssetBottomSheet.OnAssNewAssetSaveButtonClicked{
                    override fun onAssNewAssetSaveButtonClicked(
                        assetName: String,
                        assetDescription: String,
                        assetConditionId: Int
                    ) {
                        viewModel.addNewAsset(
                            assetName = assetName,
                            assetDescription = assetDescription,
                            assetConditionId = assetConditionId,
                            locationId = selectedLocation?.locationId!!,
                            inventoryOrderId = inventoryOrder?.inventoryOrderId!!,
                            isOnline()
                        )
                    }

                }
            )
            addNewAssetBottomSheet?.assetConditionsList = assetConditions
            addNewAssetBottomSheet?.show()
        }

    }

    private fun fillInventoryData() {
        binding.inventoryOrderNumber.text = inventoryOrder?.orderNumber
        binding.location.text = selectedLocation?.breadcrumb
    }

    private fun observeStates() {
        observeGettingAssetConditions()
        observeScanAsset()
        observeUpdateAssetConditions()
        observeUpdateAssetImage()
        observeAddNewAsset()
        observeGettingAssetsInLocation()
    }

    private fun observeGettingAssetsInLocation() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.getAssetsInLocationState.collect {
                when(it){
                    is BaseState.errorState -> {
                        loadingDialog.hide()
                        it.message?.let {
                            errorDialog(requireContext(), it.toText(requireContext()))
                        }
                    }
                    BaseState.idleState -> {

                    }
                    BaseState.loadingState -> loadingDialog.show()
                    is BaseState.successState<*> -> {
                        loadingDialog.hide()
                        val assetsListBottomSheet = AssetsListBottomSheet(requireContext(),it.data as List<AssetsInLocation>)
                        assetsListBottomSheet.show()
                    }
                }
            }
        }
    }

    private fun observeAddNewAsset() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.addNewAssetState.collect {
                when(it){
                    is BaseState.errorState -> {
                        loadingDialog.hide()
                        it.message?.let {
                            errorDialog(requireContext(), it.toText(requireContext()))
                        }
                    }
                    BaseState.idleState -> {}
                    BaseState.loadingState -> loadingDialog.show()
                    is BaseState.successState<*> -> {
                        loadingDialog.hide()
                        showSuccessAlerter(it.message?.toText(requireContext())!!,requireActivity())
                        addNewAssetBottomSheet?.dismiss()
                    }
                }
            }
        }
    }

    private fun observeUpdateAssetImage() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.updateAssetImageState.collect {
                when(it){
                    is BaseState.errorState -> {
                        loadingDialog.hide()
                        it.message?.let {
                            errorDialog(requireContext(), it.toText(requireContext()))
                        }
                    }
                    BaseState.idleState -> {

                    }
                    BaseState.loadingState -> loadingDialog.hide()
                    is BaseState.successState<*> -> {
                        loadingDialog.hide()
                        it.message?.let {
                            showSuccessAlerter(it.toText(requireContext()), requireActivity())
                        }
                    }
                }
            }
        }
    }

    private fun observeUpdateAssetConditions() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.updateAssetConditionsState.collect {
                Log.d("StartTrackingFragment", "observeUpdateAssetConditions: ${it}")
                when(it){
                    is BaseState.errorState -> {
                        loadingDialog.hide()
                        it.message?.let {
                            errorDialog(requireContext(), it.toText(requireContext()))
                        }
                    }
                    BaseState.idleState -> {

                    }
                    BaseState.loadingState -> loadingDialog.hide()
                    is BaseState.successState<*> -> {
                        loadingDialog.hide()
                        it.message?.let {
                            showSuccessAlerter(it.toText(requireContext()), requireActivity())
                        }
                    }
                }
            }
        }

    }

    private fun observeGettingAssetConditions() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.getAssetConditionsState.collect {
                when(it){
                    is BaseState.errorState -> {
                        loadingDialog.hide()
                        it.message?.let {
                            errorDialog(requireContext(), it.toText(requireContext()))
                        }
                    }
                    BaseState.idleState -> {}
                    BaseState.loadingState -> loadingDialog.show()
                    is BaseState.successState<*> -> {
                        loadingDialog.hide()
                        assetConditions.clear()
                        assetConditions.addAll(it.data as List<AssetCondition>)
                        assetConditionsAdapter.notifyDataSetChanged()
                    }
                }
            }
        }
    }
    private var inventoryScanId: Int? = null
    private var assetData: Asset? = null
    private fun observeScanAsset() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.getScanAssetState.collect {
                when(it){
                    is BaseState.errorState -> {
                        loadingDialog.hide()
                        it.message?.let {
                            errorDialog(requireContext(), it.toText(requireContext()))
                        }
                    }
                    BaseState.idleState -> {}
                    BaseState.loadingState -> loadingDialog.show()
                    is BaseState.successState<*> -> {
                        loadingDialog.hide()
                        val scannedAssetData = it.data as ScannedAsset
                        assetData = scannedAssetData.assetData
                        inventoryScanId = scannedAssetData.inventoryScanId
                        fillAssetData()
                    }
                }
            }
        }
    }

    private fun fillAssetData() {
        binding.assetDataGroup.visibility = VISIBLE
        binding.assetCode.editText?.setText(assetData?.assetTag)
        binding.assetName.text = assetData?.assetName
        binding.assetDescription.text = assetData?.assetDescription
        binding.assetCategory.text = assetData?.assetCategory
        if (isOnline())
            bind(assetData?.imageUrl)
        else
            binding.addEditImage.visibility = GONE
        binding.assetConditionSpinner.setText(assetData?.assetCondition,false)
    }

    private var assetConditions : MutableList<AssetCondition> = mutableListOf()
    private lateinit var assetConditionsAdapter: ArrayAdapter<AssetCondition>
    private var selectedAssetCondition: AssetCondition? = null
    private fun setUpAssetConditionsSpinner() {
        assetConditionsAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_list_item_1,
            assetConditions
        )
        binding.assetConditionSpinner.setAdapter(assetConditionsAdapter)
        binding.assetConditionSpinner.setOnItemClickListener { parent, view, position, id ->
            selectedAssetCondition = assetConditions[position]
        }
    }
    fun bind(imageUrl: String?) {
        if (imageUrl.isNullOrEmpty()) {

            binding.actionIcon.setImageResource(R.drawable.ic_add_a_photo)
            binding.actionIcon.layoutParams = FrameLayout.LayoutParams(
                50, 50, Gravity.CENTER
            )

            binding.image.setImageDrawable(null)
            binding.image.setBackgroundColor(Color.LTGRAY)

        } else {
            val protocol = BaseUrlManager.getProtocol(requireContext())
            val ip = BaseUrlManager.getIp(requireContext())
            val port = BaseUrlManager.getPort(requireContext())
            val fullImageUrl = when {
                imageUrl.contains("http") -> imageUrl
                imageUrl.startsWith("/") -> "$protocol://$ip:$port$imageUrl"
                else -> "$protocol://$ip:$port/$imageUrl"
            }
            Glide.with(this).load(fullImageUrl).into(binding.image)

            binding.actionIcon.setImageResource(R.drawable.ic_change_circle_24px)
            binding.actionIcon.layoutParams = FrameLayout.LayoutParams(
                40, 40, Gravity.BOTTOM or Gravity.END
            ).apply {
                marginEnd = 8
                bottomMargin = 8
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.getAssetConditions(isOnline())
        barcodeReader.onResume()
    }

    override fun onPause() {
        super.onPause()
        barcodeReader.onPause()
    }
    override fun onBarcodeEvent(p0: BarcodeReadEvent?) {
        requireActivity().runOnUiThread {
            selectedAssetCondition = null
            imagePart = null
            val barcodeData = p0?.barcodeData
            if (barcodeData != null) {
                viewModel.scanAsset(
                    ScannedAssetDto(
                        assetTag = barcodeData,
                        userId = LoginFragment.userId,
                        inventoryOrderId = inventoryOrder?.inventoryOrderId!!,
                        locationId = selectedLocation?.locationId!!,
                        deviceSerialNumber = MainActivity.deviceSerialNumber,
                    ),
                    isOnline()
                )
            }
        }
    }

    override fun onFailureEvent(p0: BarcodeFailureEvent?) {

    }

    override fun onTriggerEvent(p0: TriggerStateChangeEvent?) {
        barcodeReader.onTrigger(p0)
    }
    private var photoUri: Uri? = null

    // ① Launcher للـ permission
    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val cameraGranted = permissions[CAMERA] == true
        if (cameraGranted) {
            openCamera()
        } else {
            handlePermissionDenied()
        }
    }
    private val cameraLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            binding.image.setImageBitmap(bitmap)
            lifecycleScope.launch {
                withContext(Dispatchers.IO) {
                    prepareImage(bitmap)
                }
            }
        } else {
            Toast.makeText(requireContext(), "لم يتم التقاط صورة", Toast.LENGTH_SHORT).show()
        }
    }
    private fun checkPermissionAndOpenCamera() {
        when {
            hasPermission() -> openCamera()
            else -> permissionLauncher.launch(arrayOf(CAMERA))
        }
    }

    private fun hasPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            requireContext(),
            CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }
    private fun openCamera() {
        cameraLauncher.launch(null)
    }

    private var imagePart: MultipartBody.Part? = null
    private suspend fun prepareImage(bitmap: Bitmap) {
        val stream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, stream)
        val byteArray = stream.toByteArray()

        val requestBody = byteArray.toRequestBody("image/jpeg".toMediaTypeOrNull())
        imagePart = MultipartBody.Part.createFormData(
            "image",
            "photo.jpg",
            requestBody
        )
        withContext(Dispatchers.IO) {
            stream.close()
        }
    }

    // ⑥ Permission denied handling
    private fun handlePermissionDenied() {
        if (shouldShowRequestPermissionRationale(CAMERA)) {
            Toast.makeText(requireContext(), "الكاميرا ضرورية لهذه الميزة", Toast.LENGTH_LONG).show()
        } else {
            // ضغط "Don't ask again" → وجّهه للـ Settings
            Toast.makeText(requireContext(), "فعّل إذن الكاميرا من الإعدادات", Toast.LENGTH_LONG).show()
            requireActivity().startActivity(
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", requireContext().packageName, null)
                }
            )
        }
    }


}