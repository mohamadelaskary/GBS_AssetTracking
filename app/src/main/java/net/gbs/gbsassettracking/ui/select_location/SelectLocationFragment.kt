package net.gbs.gbsassettracking.ui.select_location

import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.View.GONE
import android.view.View.VISIBLE
import android.widget.ArrayAdapter
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputLayout
import com.honeywell.aidc.BarcodeFailureEvent
import com.honeywell.aidc.BarcodeReadEvent
import com.honeywell.aidc.BarcodeReader
import com.honeywell.aidc.TriggerStateChangeEvent
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import net.gbs.gbsassettracking.R
import net.gbs.gbsassettracking.data.remote.dto.ScannedLocationDto
import net.gbs.gbsassettracking.databinding.FragmentSelectLocationBinding
import net.gbs.gbsassettracking.domain.model.InventoryOrder
import net.gbs.gbsassettracking.domain.model.LocationLevel
import net.gbs.gbsassettracking.domain.model.ScopeLocation
import net.gbs.gbsassettracking.tools.MBarcodeReader
import net.gbs.gbsassettracking.tools.Tools.errorDialog
import net.gbs.gbsassettracking.tools.Tools.toText
import net.gbs.gbsassettracking.ui.BaseFragment
import net.gbs.gbsassettracking.ui.login.LoginFragment
import net.gbs.gbsassettracking.ui.state.BaseState
@AndroidEntryPoint
class SelectLocationFragment : BaseFragment<FragmentSelectLocationBinding>(
    FragmentSelectLocationBinding::inflate
), BarcodeReader.BarcodeListener, BarcodeReader.TriggerListener {
    override val title: String
        get() = getString(R.string.s_e_l_e_c_t_l_o_c_a_t_i_o_n)
    override val buttonList: List<MaterialButton>
        get() = listOf(binding.startTracking)
    override val inputTextList: List<TextInputLayout>
        get() = listOf()
    override val toolbarType: ToolbarType
        get() = ToolbarType.Both

    companion object{
        const val SELECTED_LOCATION_KEY = "selected_location"
        const val SELECTED_INVENTORY_ORDER_KEY = "selected_inventory_order"
    }
    val viewModel : SelectLocationViewModel by viewModels()
    override fun onClick(v: View?) {
        when(v?.id){
            R.id.start_tracking ->{
                if (isReadyToStartTracking()) {
                    val bundle = Bundle()
                    bundle.putString(SELECTED_LOCATION_KEY, selectedLocation?.toJson())
                    bundle.putString(SELECTED_INVENTORY_ORDER_KEY, selectedInventoryOrder?.toJson())
                    navController.navigate(
                        R.id.action_selectLocationFragment_to_startTrackingFragment,
                        bundle
                    )

                }
            }
        }
    }

    private fun isReadyToStartTracking(): Boolean{
        var isReady = true
        if (selectedInventoryOrder==null){
            errorDialog(requireContext(),getString(R.string.no_inventory_order_selected))
            isReady = false
        }
        if (selectedLocation==null){
            errorDialog(requireContext(), getString(R.string.no_location_selected))
            isReady = false
        }
        return isReady
    }
    private lateinit var barcodeReader: MBarcodeReader
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        barcodeReader = MBarcodeReader(this,this)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setUpSpinners()
        observeGettingData()
    }
    private var locationStructure : List<LocationLevel> = listOf()

    private fun observeGettingData() {
        observeGettingLocationStructure()
        observeGettingLocations()
        observeGettingScannedLocationData()
    }

    private fun observeGettingScannedLocationData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.getScannedLocationDataState.collect {
                when(it) {
                    is BaseState.errorState -> {
                        loadingDialog.hide()
                        errorDialog(requireContext(),it.message?.toText(requireContext())!!)
                    }
                    BaseState.idleState -> {}
                    BaseState.loadingState -> loadingDialog.show()
                    is BaseState.successState<*> -> {
                        loadingDialog.hide()
                        val data = it.data as ScannedLocationDto
                        binding.locationLevelSpinner.setText(data.name,false)
                        binding.locationLevel.visibility = VISIBLE
                        binding.locationSpinner.setText(data.breadcrumb,false)
                        binding.location.visibility = VISIBLE
                        binding.startTracking.visibility = VISIBLE
                        selectedLocation = ScopeLocation(data.locationId,data.breadcrumb)
                    }
                }
            }
        }
    }

    private var locations : List<ScopeLocation> = listOf()
    private fun observeGettingLocations() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.getLocationsState.collect {
                when(it){
                    is BaseState.errorState -> {
                        loadingDialog.hide()
                        errorDialog(requireContext(),it.message?.toText(requireContext())!!)
                    }
                    BaseState.idleState -> {}
                    BaseState.loadingState -> {
                        loadingDialog.show()
                    }
                    is BaseState.successState<*> -> {
                        loadingDialog.hide()
                        locations = it.data as List<ScopeLocation>
                        locationsAdapter = ArrayAdapter(
                            requireContext(),
                            android.R.layout.simple_list_item_1,
                            locations
                        )
                        binding.locationSpinner.setAdapter(locationsAdapter)
                        binding.location.visibility = View.VISIBLE
                    }
                }
            }
        }
    }

    private fun observeGettingLocationStructure() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.getLocationLevelsState.collect {
                when(it){
                    is BaseState.errorState -> {
                        loadingDialog.hide()
                        errorDialog(requireContext(),it.message?.toText(requireContext())!!)
                    }
                    BaseState.idleState -> {}
                    BaseState.loadingState -> {
                        loadingDialog.show()
                    }
                    is BaseState.successState<*> -> {
                        loadingDialog.hide()
                        val data = it.data as List<LocationLevel>
                        locationStructure = data
                        locationStructureAdapter = ArrayAdapter(
                            requireContext(),
                            android.R.layout.simple_list_item_1,
                            locationStructure
                        )
                        binding.locationLevelSpinner.setAdapter(locationStructureAdapter)
                        Log.d("SelectLocationFragment", "observeGettingLocationStructure: ${locationStructure}")
                        binding.locationLevel.visibility = View.VISIBLE
                    }
                }
            }
        }
    }

    private fun setUpSpinners() {
        setUpTrackingOrderNumberSpinner()
        setUpLocationLevelSpinner()
        setUpLocationSpinner()
    }
    private lateinit var locationStructureAdapter: ArrayAdapter<LocationLevel>
    private fun setUpLocationLevelSpinner() {
        locationStructureAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_list_item_1,
            locationStructure
        )
        binding.locationLevelSpinner.setAdapter(locationStructureAdapter)
        binding.locationLevelSpinner.setOnItemClickListener { parent, view, position, id ->
            binding.locationSpinner.setText("",false)
            binding.location.visibility = View.GONE
            binding.startTracking.visibility = View.GONE
            val selectedLocationLevel = locationStructure[position]
            binding.location.hint = selectedLocationLevel.name
            viewModel.getLocations(selectedInventoryOrder!!.inventoryOrderId,LoginFragment.userId,selectedLocationLevel.levelOrder,isOnline())
        }
    }
    private var selectedInventoryOrder: InventoryOrder? = null
    private fun setUpTrackingOrderNumberSpinner() {
        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_list_item_1,
            LoginFragment.ordersList
        )
        binding.trackingOrderNumberSpinner.setAdapter(adapter)
        binding.trackingOrderNumberSpinner.setOnItemClickListener { parent, view, position, id ->
            selectedInventoryOrder = LoginFragment.ordersList[position]
            viewModel.getLocationLevels(selectedInventoryOrder!!.inventoryOrderId,LoginFragment.userId,isOnline())
            binding.locationLevel.visibility = View.GONE
            binding.locationLevelSpinner.setText("",false)
            binding.location.visibility = GONE
            binding.locationSpinner.setText("",false)
            binding.startTracking.visibility = GONE
        }
    }
    private var selectedLocation: ScopeLocation? = null
    private lateinit var locationsAdapter: ArrayAdapter<ScopeLocation>
    private fun setUpLocationSpinner() {
        locationsAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_list_item_1,
            locations
        )
        binding.locationSpinner.setAdapter(locationsAdapter)
        binding.locationSpinner.setOnItemClickListener { parent, view, position, id ->
            selectedLocation = locations[position]
            binding.startTracking.visibility = VISIBLE
        }
    }

    override fun onBarcodeEvent(p0: BarcodeReadEvent?) {
        requireActivity().runOnUiThread {
            val scannedData = barcodeReader.scannedData(p0!!)
            if (selectedInventoryOrder!=null){
                viewModel.getScannedLocationData(selectedInventoryOrder!!.inventoryOrderId,LoginFragment.userId,scannedData,isOnline())
            } else {
                errorDialog(requireContext(), getString(R.string.no_inventory_order_selected))
            }
        }
    }

    override fun onFailureEvent(p0: BarcodeFailureEvent?) {

    }

    override fun onTriggerEvent(p0: TriggerStateChangeEvent?) {
        barcodeReader.onTrigger(p0)
    }

    override fun onResume() {
        super.onResume()
        barcodeReader.onResume()
        binding.trackingOrderNumberSpinner.setText("",false)
        binding.locationLevelSpinner.setText("",false)
        locationStructureAdapter.filter.filter(null)
        binding.locationSpinner.setText("",false)
        locationsAdapter.filter.filter(null)
        selectedInventoryOrder = null
        selectedLocation = null
    }

    override fun onPause() {
        super.onPause()
        barcodeReader.onPause()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        Log.d("SelectLocationFragment", "onDestroyView: ")
    }
}