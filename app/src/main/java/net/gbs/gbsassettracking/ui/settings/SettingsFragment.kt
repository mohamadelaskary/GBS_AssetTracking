package net.gbs.gbsassettracking.ui.settings

import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.text.isDigitsOnly
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputLayout
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import net.gbs.gbsassettracking.R
import net.gbs.gbsassettracking.data.local.BaseUrlManager.HTTP
import net.gbs.gbsassettracking.data.local.BaseUrlManager.HTTPS
import net.gbs.gbsassettracking.data.local.LanguageManager
import net.gbs.gbsassettracking.data.local.TrackingModeManager
import net.gbs.gbsassettracking.data.local.entity.UserEntity
import net.gbs.gbsassettracking.data.remote.dto.UserDto
import net.gbs.gbsassettracking.data.remote.mapper.toEntity
import net.gbs.gbsassettracking.data.remote.mapper.toModel
import net.gbs.gbsassettracking.databinding.FragmentSettingsBinding
import net.gbs.gbsassettracking.tools.ExcelFileManager
import net.gbs.gbsassettracking.tools.StoragePermissionManager
import net.gbs.gbsassettracking.tools.Tools.errorDialog
import net.gbs.gbsassettracking.tools.Tools.getEditTextText
import net.gbs.gbsassettracking.tools.Tools.showSuccessAlerter
import net.gbs.gbsassettracking.tools.Tools.toText
import net.gbs.gbsassettracking.ui.BaseFragment
import net.gbs.gbsassettracking.ui.state.BaseState

@AndroidEntryPoint
class SettingsFragment : BaseFragment<FragmentSettingsBinding>(FragmentSettingsBinding::inflate) {
    override val title: String
        get() = getString(R.string.s_e_t_t_i_n_g_s)
    override val buttonList: List<MaterialButton>
        get() = listOf(binding.importUsersData,binding.save)
    override val inputTextList: List<TextInputLayout>
        get() = listOf(binding.ipAddress,binding.portNumber)
    override val toolbarType: ToolbarType
        get() = ToolbarType.BackOnly


    private val viewModel: SettingsViewModel by viewModels()
    override fun onClick(v: View?) {
        when(v?.id){
            R.id.save ->{
                newProtocol  = when(binding.protocolSelect.checkedButtonId){
                    R.id.http_choice -> HTTP
                    R.id.https_choice -> HTTPS
                    else -> ""
                }
                newIpAddress = getEditTextText(binding.ipAddress)
                newPortNumber = getEditTextText(binding.portNumber)
                if(isReadyToSaveConnectionConfiguration(newIpAddress,newPortNumber)){
                    viewModel.testConnectivity(newProtocol,newIpAddress,newPortNumber)
                }
            }
            R.id.import_users_data ->{
                when(viewModel.getTrackingMode(requireContext())){
                    TrackingModeManager.OFFLINE_TRACKING_ONLINE_DATABASE -> {
                        viewModel.importOnlineUsersData()
                    }

                    TrackingModeManager.OFFLINE_FROM_FILES -> {
                        if(storagePermissionManager.hasPermission()) {
                            openFileLauncher.launch("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                        } else {
                            storagePermissionManager.requestIfNeeded()
                        }
                    }
                }
            }
        }
    }
    var newProtocol  = ""
    var newIpAddress = ""
    var newPortNumber = ""
    private fun isReadyToSaveConnectionConfiguration(
        ipAddress: String,
        portNumber: String
    ): Boolean {
        var isReady = true
        if (ipAddress.isEmpty()){
            binding.ipAddress.error = "Please enter ip address"
            isReady = false
        }
        if (portNumber.isEmpty()){
            binding.portNumber.error = "Please enter port number"
            isReady = false
        }
        if (!portNumber.isDigitsOnly()){
            binding.portNumber.error = "Please enter valid port number"
            isReady = false
        }
        return isReady
    }
    private val storagePermissionManager = StoragePermissionManager(this) {
        openFileLauncher.launch("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        getSavedLanguage()
        getTrackingMode()
        getConnectionConfiguration()

        observeData()
        binding.languageSelect.addOnButtonCheckedListener { group, checkedId, isChecked ->
            if (!isChecked) return@addOnButtonCheckedListener
            when(checkedId) {
                R.id.english_choice -> {
                    viewModel.saveLanguage(requireContext(),LanguageManager.ENGLISH_KEY)
                    requireActivity().window.decorView.layoutDirection=View.LAYOUT_DIRECTION_LTR
                }
                R.id.arabic_choice ->{
                    viewModel.saveLanguage(requireContext(),LanguageManager.ARABIC_KEY)
                    requireActivity().window.decorView.layoutDirection=View.LAYOUT_DIRECTION_RTL
                }
            }
            LanguageManager.applyLanguage(requireContext())
            requireActivity().recreate()
        }
        binding.trackingModeSelect.addOnButtonCheckedListener { group, checkedId, isChecked ->
            if (!isChecked) return@addOnButtonCheckedListener
            when(checkedId) {
                R.id.online_choice -> {
                    viewModel.saveTrackingMode(requireContext(), TrackingModeManager.ONLINE_MODE)
                    binding.connectionConfigurationTitle.requestFocus()
                    binding.scrollView.smoothScrollTo(0,binding.connectionConfigurationTitle.top)
                }
                R.id.offline_database_choice ->{
                    viewModel.saveTrackingMode(requireContext(), TrackingModeManager.OFFLINE_TRACKING_ONLINE_DATABASE)
                    binding.connectionConfigurationTitle.requestFocus()
                    binding.scrollView.smoothScrollTo(0,binding.connectionConfigurationTitle.top)
                }
                R.id.offline_files_choice ->{
                    viewModel.saveTrackingMode(requireContext(), TrackingModeManager.OFFLINE_FROM_FILES)
                }
            }

        }
        binding.protocolSelect.addOnButtonCheckedListener { group, checkId, isChecked ->
            if(!isChecked){
                return@addOnButtonCheckedListener
            }
            when(checkId){
                R.id.http_choice -> {
                    newProtocol = HTTP
                }
                R.id.https_choice -> {
                    newProtocol = HTTPS
                }
            }
        }
    }

    private fun observeData() {
        observeConnectivity()
        observeGettingAndSavingUsers()
        observeSavingData()
    }

    private fun observeSavingData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.saveUsersState.collect {
                when(it){
                    is BaseState.errorState -> {
                        loadingDialog.hide()
                        errorDialog(requireContext(),it.message?.toText(requireContext())!!)
                    }
                    BaseState.idleState -> {}
                    BaseState.loadingState -> loadingDialog.show()
                    is BaseState.successState<*> -> {
                        loadingDialog.hide()
                        showSuccessAlerter(
                            it.message?.toText(requireContext())!!,
                            requireActivity()
                        )
                    }
                }
            }
        }
    }

    private fun observeGettingAndSavingUsers() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.importUsersState.collect {
                when(it){
                    is BaseState.errorState -> {
                        loadingDialog.hide()
                        errorDialog(requireContext(),it.message?.toText(requireContext()) ?: getString(R.string.something_went_wrong))
                    }
                    BaseState.idleState -> {}
                    BaseState.loadingState -> loadingDialog.show()
                    is BaseState.successState<*> -> {
                        val users = it.data as List<UserDto>
                        viewModel.saveUsersData(users.toEntity())
                        loadingDialog.hide()
                        showSuccessAlerter(it.message?.toText(requireContext()) ?: getString(R.string.data_saved_successfully),requireActivity())
                    }
                }
            }
        }
    }

    private fun observeConnectivity() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.checkConnectionState.collect {
                when(it){
                    is BaseState.errorState -> {
                        errorDialog(requireContext(),it.message?.toText(requireContext()) ?: getString(R.string.something_went_wrong))
                        loadingDialog.hide()
                    }
                    BaseState.idleState -> {}
                    BaseState.loadingState -> loadingDialog.show()
                    is BaseState.successState<*> -> {
                        loadingDialog.hide()
                        Log.d("SettingsFragment", "observeConnectivityEntered: Protocol: $newProtocol Ip: $newIpAddress Port: $newPortNumber")
                        protocol = newProtocol
                        ipAddress = newIpAddress
                        portNumber = newPortNumber
                        viewModel.saveProtocol(requireContext(),protocol)
                        viewModel.saveIpAddress(requireContext(),ipAddress)
                        viewModel.savePortNumber(requireContext(),portNumber)
                        Log.d("SettingsFragment", "observeConnectivitySaved: Protocol: ${viewModel.getProtocol(requireContext())} Ip: ${viewModel.getIpAddress(requireContext())} Port: ${viewModel.getPortNumber(requireContext())}")
                        showSuccessAlerter(getString(R.string.saved_successfully),requireActivity())
                        if(viewModel.getTrackingMode(requireContext())==TrackingModeManager.OFFLINE_TRACKING_ONLINE_DATABASE)
                            binding.scrollView.smoothScrollTo(0,binding.importUsersData.top)
                    }
                }
            }
        }
    }

    private var protocol = ""
    private var ipAddress = ""
    private var portNumber = ""
    private fun getConnectionConfiguration() {
        protocol = viewModel.getProtocol(requireContext())
        ipAddress = viewModel.getIpAddress(requireContext())
        portNumber = viewModel.getPortNumber(requireContext())
        when(protocol) {
            HTTP -> {
                binding.protocolSelect.check(R.id.http_choice)
            }
            HTTPS -> {
                binding.protocolSelect.check(R.id.https_choice)
            }
        }
        binding.ipAddress.editText?.setText(ipAddress)
        binding.portNumber.editText?.setText(portNumber)
    }

    private fun getSavedLanguage() {
        val lang = viewModel.getSavedLanguage(requireContext())
        when(lang) {
            LanguageManager.ENGLISH_KEY -> {
                binding.languageSelect.check(R.id.english_choice)
            }
            LanguageManager.ARABIC_KEY -> {
                binding.languageSelect.check(R.id.arabic_choice)
            }
        }
    }

    private fun getTrackingMode() {
        val trackingMode = viewModel.getTrackingMode(requireContext())
        when(trackingMode){
            TrackingModeManager.ONLINE_MODE -> {
                binding.trackingModeSelect.check(R.id.online_choice)
            }
            TrackingModeManager.OFFLINE_FROM_FILES -> {
                binding.trackingModeSelect.check(R.id.offline_files_choice)
            }

            TrackingModeManager.OFFLINE_TRACKING_ONLINE_DATABASE -> {
                binding.trackingModeSelect.check(R.id.offline_database_choice)
            }
        }
    }
    private val openFileLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let { readExcelFile(it) }
        }


    // ── Read ────────────────────────────────────────────────────────

    private fun readExcelFile(uri: Uri) {
        lifecycleScope.launch {
            loadingDialog.show()
            val data = ExcelFileManager.readFromUri(requireContext(), uri)
            val usersSheet = data.sheets[0]
            Log.d("SettingsFragment", "readExcelFile: ${usersSheet.rows}")
            val firstRow = usersSheet.headers
            if(isValidSheet(firstRow)){
                val usersList = mutableListOf<UserEntity>()
                usersSheet.rows.forEach { rowData->
                    usersList.add(
                        UserEntity(
                            userId = rowData[0],
                            userName = rowData[1],
                            email = rowData[2],
                            isMobileAdmin = rowData[3].toBoolean(),
                            password = rowData[4],
                            inventoryOrderId = rowData[5].toInt(),
                            inventoryOrderNumber = rowData[6]
                        )
                    )
                }
                viewModel.saveUsersData(usersList)
            }
        }
    }

    private fun isValidSheet(firstRow: List<String>): Boolean {
        firstRow.forEach {
            Log.d("SettingsFragment", "isValidSheet: $it")
        }
        var isValid = true
        if(firstRow.size != 7){
            isValid = false
            errorDialog(requireContext(),getString(R.string.invalid_sheet))
        } else if (firstRow[0] != "UserId" || firstRow[1] != "UserName" || firstRow[2] != "Email" || firstRow[3] != "IsMobileAdmin" || firstRow[4] != "Password"|| firstRow[5] != "InventoryOrderId" || firstRow[6] != "OrderNumber"){
            isValid = false
            errorDialog(requireContext(),getString(R.string.invalid_sheet))
        }
        return isValid
    }


}