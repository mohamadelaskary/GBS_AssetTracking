package net.gbs.gbsassettracking.ui.import_export.import_data_from_api

import android.os.Bundle
import android.util.TypedValue
import android.view.View
import android.widget.ArrayAdapter
import androidx.core.content.ContextCompat.getColor
import androidx.fragment.app.viewModels
import androidx.lifecycle.viewModelScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputLayout
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import net.gbs.gbsassettracking.R
import net.gbs.gbsassettracking.databinding.FragmentImportDataFromApiBinding
import net.gbs.gbsassettracking.domain.model.InventoryOrder
import net.gbs.gbsassettracking.tools.Tools.errorDialog
import net.gbs.gbsassettracking.tools.Tools.toText
import net.gbs.gbsassettracking.ui.BaseFragment
import net.gbs.gbsassettracking.ui.login.LoginFragment
import net.gbs.gbsassettracking.ui.state.BaseState

@AndroidEntryPoint
class ImportDataFromApiFragment : BaseFragment<FragmentImportDataFromApiBinding>(
    FragmentImportDataFromApiBinding::inflate
) {

    val viewModel : ImportDataFromApiViewModel by viewModels()
    override val title: String
        get() = getString(R.string.import_data)
    override val buttonList: List<MaterialButton>
        get() = listOf(binding.importData)
    override val inputTextList: List<TextInputLayout>
        get() = listOf()
    override val toolbarType: ToolbarType
        get() = ToolbarType.Both

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.import_data -> {
                if (isReadyToImport()) {
                    viewModel.importOnlineData(
                        selectedInventoryOrder?.inventoryOrderId!!,
                        LoginFragment.userId
                    )
                }
            }
        }
    }
    private var selectedInventoryOrder: InventoryOrder? = null
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setUpSpinners()
        observeGettingData()
    }

    private fun observeGettingData() {
        val typedValue = TypedValue()
        requireContext().theme.resolveAttribute(com.google.android.material.R.attr.colorOnSurface, typedValue, true)
        val originalColor = typedValue.data
        viewModel.viewModelScope.launch {
            viewModel.importOnlineDataState.collect {
                when (it) {
                    is BaseState.errorState -> {
                        binding.loadingGroup.visibility = View.VISIBLE
                        binding.progress.setTextColor(getColor(requireContext(),R.color.light_color))
                        binding.status.text = it.message.toString()
                        binding.status.setTextColor(getColor(requireContext(),R.color.light_color))
                    }
                    BaseState.idleState -> {
                        binding.loadingGroup.visibility = View.GONE
                    }
                    BaseState.loadingState -> {
                        binding.loadingGroup.visibility = View.VISIBLE
                        binding.progress.text = "0%"
                        binding.progress.setTextColor(originalColor)
                        binding.status.text = getString(R.string.fetching_data)
                        binding.status.setTextColor(originalColor)
                    }
                    is BaseState.successState<*> -> {
                        binding.loadingGroup.visibility = View.VISIBLE
                        binding.progress.text = it.data.toString()+"%"
                        binding.progress.setTextColor(originalColor)
                        binding.status.text = it.message?.toText(requireContext())
                        binding.status.setTextColor(originalColor)
                    }
                }
            }
        }
    }

    private fun setUpSpinners() {
        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_list_item_1,
            LoginFragment.ordersList
        )
        binding.trackingOrderNumberSpinner.setAdapter(adapter)
        binding.trackingOrderNumberSpinner.setOnItemClickListener { parent, view, position, id ->
            selectedInventoryOrder = LoginFragment.ordersList[position]
        }
    }

    private fun isReadyToImport(): Boolean {
        var isReady = true
        if (selectedInventoryOrder == null) {
            errorDialog(requireContext(), getString(R.string.no_inventory_order_selected))
            isReady = false
        }
        return isReady
    }
}
