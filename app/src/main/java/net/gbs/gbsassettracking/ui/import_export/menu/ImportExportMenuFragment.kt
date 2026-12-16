package net.gbs.gbsassettracking.ui.import_export.menu

import android.content.Context
import android.content.DialogInterface
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputLayout
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import net.gbs.gbsassettracking.R
import net.gbs.gbsassettracking.data.local.TrackingModeManager
import net.gbs.gbsassettracking.data.local.TrackingModeManager.ONLINE_MODE
import net.gbs.gbsassettracking.data.local.entity.AssetEntity
import net.gbs.gbsassettracking.data.local.entity.ConditionEntity
import net.gbs.gbsassettracking.data.local.entity.NewAssetEntity
import net.gbs.gbsassettracking.data.local.entity.ScannedAssetsEntity
import net.gbs.gbsassettracking.data.local.entity.UserScopeEntity
import net.gbs.gbsassettracking.data.local.mapper.toRows
import net.gbs.gbsassettracking.databinding.FragmentImportExportMenuBinding
import net.gbs.gbsassettracking.domain.model.AssetCondition
import net.gbs.gbsassettracking.tools.ExcelFileManager
import net.gbs.gbsassettracking.tools.ExcelFileManager.WorkbookData
import net.gbs.gbsassettracking.tools.MultipleChoiceDialog
import net.gbs.gbsassettracking.tools.StoragePermissionManager
import net.gbs.gbsassettracking.tools.Tools
import net.gbs.gbsassettracking.tools.Tools.errorDialog
import net.gbs.gbsassettracking.tools.Tools.showSuccessAlerter
import net.gbs.gbsassettracking.tools.Tools.toText
import net.gbs.gbsassettracking.ui.BaseFragment
import net.gbs.gbsassettracking.ui.state.BaseState
import org.apache.poi.ss.usermodel.FillPatternType
import org.apache.poi.xssf.usermodel.XSSFRow
import org.apache.poi.xssf.usermodel.XSSFSheet
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.OutputStream
import kotlin.getValue

@AndroidEntryPoint
class ImportExportMenuFragment : BaseFragment<FragmentImportExportMenuBinding>(
    FragmentImportExportMenuBinding::inflate
) {
    override val title: String
        get() = getString(R.string.import_export_menu)
    override val buttonList: List<MaterialButton>
        get() = listOf(binding.importData,binding.exportData)
    override val inputTextList: List<TextInputLayout>
        get() = listOf()
    override val toolbarType: ToolbarType
        get() = ToolbarType.Both
    private val viewModel: ImportExportMenuViewModel by viewModels()
    private var importNotExport = false
    override fun onClick(v: View?) {
        when(v?.id){
            R.id.import_data -> {
                if (viewModel.getTrackingMode(requireContext())==ONLINE_MODE)
                    errorDialog(requireContext(),
                        getString(R.string.no_need_to_import_data_in_online_mode))
                else
                Tools.multiChoiceDialog(
                    requireContext(),
                    getString(R.string.warning),
                    getString(R.string.all_stored_data_will_be_removed_permanently_are_you_sure_you_want_to_continue),
                    getString(R.string.yes),
                    getString(R.string.cancel),
                    object : MultipleChoiceDialog.OnDialogButtonsClicked {
                        override fun onPositiveButtonClicked(dialogInterface: DialogInterface) {
                            dialogInterface.dismiss()
                            if (isOnline()){
                                navController.navigate(R.id.action_importExportMenuFragment_to_importDataFromApiFragment)
                            } else {
                                importNotExport = true
                                if(storagePermissionManager.hasPermission()) {
                                    openFileLauncher.launch("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                                } else {
                                    storagePermissionManager.requestIfNeeded()
                                }
                            }
                        }

                        override fun onNegativeButtonClicked(dialogInterface: DialogInterface) {
                            dialogInterface.dismiss()
                        }
                    }
                ).show()
            }
            R.id.export_data ->{
                var isOnline = true
                when(viewModel.getTrackingMode(requireContext())){
                    ONLINE_MODE -> errorDialog(requireContext(),
                        getString(R.string.no_need_to_export_data_in_online_mode))
                    TrackingModeManager.OFFLINE_TRACKING_ONLINE_DATABASE -> isOnline = true
                    TrackingModeManager.OFFLINE_FROM_FILES -> isOnline = false
                }
                if (isOnline){
                    viewModel.exportAssetsOnline()
                } else {
                    importNotExport = false
                    if(storagePermissionManager.hasPermission()) {
                        viewModel.getScannedAssets()
                        viewModel.getNewAssets()
                    } else {
                        storagePermissionManager.requestIfNeeded()
                    }
                }
            }
        }
    }

    private val storagePermissionManager = StoragePermissionManager(this) { granted ->
        if (granted) {
            if (importNotExport)
                openFileLauncher.launch("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
            else {
                viewModel.getScannedAssets()

            }
        } else {
            errorDialog(requireContext(), getString(R.string.storage_permission_denied))
        }
    }

    private val openFileLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let { readExcelFile(it) }
        }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        observeDataState()
    }

    private fun observeDataState() {
        observeExportingDataOnline()
        observeGettingData()
    }

    private fun observeGettingData() {
        observeGettingScannedAssets()
        observeGettingNewAssets()
    }
    private var scannedAssetsList = listOf<ScannedAssetsEntity>()
    private var newAssetsList = listOf<NewAssetEntity>()
    private fun observeGettingScannedAssets() {
        lifecycleScope.launch {
            viewModel.gettingScannedAssetsDataState.collect {
                when(it){
                    is BaseState.errorState -> {
                        loadingDialog.hide()
                        errorDialog(requireContext(), it.message?.toText(requireContext())!!)
                    }
                    BaseState.idleState -> {}
                    BaseState.loadingState -> loadingDialog.show()
                    is BaseState.successState<*> -> {
                        scannedAssetsList = it.data as List<ScannedAssetsEntity>
                        viewModel.getNewAssets()
                    }
                }
            }
        }
    }
    private fun observeGettingNewAssets() {
        lifecycleScope.launch {
            viewModel.gettingNewAssetsDataState.collect {
                when(it){
                    is BaseState.errorState -> {
                        loadingDialog.hide()
                        errorDialog(requireContext(), it.message?.toText(requireContext())!!)
                    }
                    BaseState.idleState -> {}
                    BaseState.loadingState -> loadingDialog.show()
                    is BaseState.successState<*> -> {
                        newAssetsList = it.data as List<NewAssetEntity>
                        loadingDialog.hide()
                        createExcelFileData()
                    }
                }
            }
        }
    }

    private fun createExcelFileData() {
        loadingDialog.show()
        lifecycleScope.launch {
            try {
                val scannedAssetsSheet = ExcelFileManager.SheetData(
                    "ScannedAssets", listOf(
                        "AssetTag",
                        "InventoryOrderId",
                        "UserId",
                        "LocationId",
                        "DeviceSerialNumber",
                        "AssetConditionId",
                        "ImageUrl"
                    ),
                    scannedAssetsList.toRows()
                )
                val newAssetsSheet = ExcelFileManager.SheetData(
                    "NewAssets", listOf(
                        "InventoryOrderId",
                        "UserId",
                        "AssetName",
                        "AssetDescription",
                        "LocationId",
                        "ConditionId",
                        "ImageUrl",
                        "DeviceSerialNumber"
                    ),
                    newAssetsList.toRows()
                )
                Log.d("ImportExportMenuFragment", "createExcelFileData: $scannedAssetsList")
                val workbookData = WorkbookData(listOf(scannedAssetsSheet, newAssetsSheet))
                val resultUri = ExcelFileManager.saveToDownloads(requireContext(), workbookData, "AssetData.xlsx")
                loadingDialog.hide()
                if (resultUri != null) {
                    showSuccessAlerter(getString(R.string.successfully_saved_file_to_downloads),requireActivity())
                } else {
                    errorDialog(requireContext(), getString(R.string.error_in_saving_data_to_excel_file))
                }
            } catch (ex: Exception) {
                Log.e("ImportExportMenuFragment", "createExcelFileData: ",ex )
                loadingDialog.hide()
                errorDialog(requireContext(), getString(R.string.error_in_saving_data_to_excel_file))
            }
        }
    }


    private fun observeExportingDataOnline() {
        lifecycleScope.launch {
            viewModel.exportAssetsState.collect {
                when(it){
                    is BaseState.errorState -> {
                        loadingDialog.hide()
                        errorDialog(requireContext(), it.message?.toText(requireContext())!!)
                    }
                    BaseState.idleState -> {}
                    BaseState.loadingState -> loadingDialog.show()
                    is BaseState.successState<*> -> {
                        loadingDialog.hide()
                        Tools.showSuccessAlerter( it.message?.toText(requireContext())!!,requireActivity())
                    }
                }
            }
        }
    }


    // ── Read ────────────────────────────────────────────────────────

    private fun readExcelFile(uri: Uri) {
        lifecycleScope.launch {
            val data = ExcelFileManager.readFromUri(requireContext(), uri)
            if(isValidFileData(data).isEmpty()){
                saveAssetsData(assetsSheet = data.sheets[1])
                saveAssetConditionsData(assetConditionsSheet = data.sheets[2])
                saveLocationsData(locationsSheet = data.sheets[3])
            } else {
                errorDialog(requireContext(), isValidFileData(data))
            }
        }
    }

    private fun saveLocationsData(locationsSheet: ExcelFileManager.SheetData) {
        val locationsList = mutableListOf<UserScopeEntity>()
        locationsSheet.rows.forEach { rowData ->
            locationsList.add(
                UserScopeEntity(
                    userId = rowData[0],
                    scopeRootLevel = rowData[1].toInt(),
                    locationConfigurationId = rowData[2].toInt(),
                    locationLevelName = rowData[3],
                    targetLevel = rowData[4].toInt(),
                    locationId = rowData[5].toInt(),
                    breadcrumb = rowData[6],
                    locationCode = rowData[7],
                    inventoryOrderId = rowData[8].toInt(),
                    orderNumber = rowData[9]
                )
            )
        }
        viewModel.saveLocationsData(locationsList)
    }

    private fun saveAssetConditionsData(assetConditionsSheet: ExcelFileManager.SheetData) {
        val conditionsList = mutableListOf<ConditionEntity>()
        assetConditionsSheet.rows.forEach { rowData ->
            conditionsList.add(
                ConditionEntity(
                    conditionId = rowData[0].toInt(),
                    conditionName = rowData[1]
                )
            )
        }
        viewModel.saveAssetConditionsData(conditionsList)
    }

    private fun saveAssetsData(assetsSheet: ExcelFileManager.SheetData) {
        val assetsList = mutableListOf<AssetEntity>()
        assetsSheet.rows.forEach { rowData ->
            assetsList.add(
                AssetEntity(
                    assetId = rowData[0].toInt(),
                    assetTag = rowData[1],
                    assetName = rowData[2],
                    assetDescription = rowData[3],
                    assetCategory = rowData[4],
                    locationId = rowData[5].toInt(),
                    locationCode = rowData[6],
                    locationName = rowData[7],
                    assetConditionId = rowData[8].toInt(),
                    assetCondition = rowData[9],
                    ownerId = rowData[10],
                    owner = rowData[11],
                    assetType = rowData[12],
                    imageUrl = null
                )
            )
        }
        viewModel.saveAssetsData(assetsList)
    }

    private fun isValidFileData(sheets: ExcelFileManager.WorkbookData): String {
        var errorMessage = ""
        val assetsSheet = sheets.sheets[1]
        val assetsFirstRow = assetsSheet.headers
        val assetConditionsSheet = sheets.sheets[2]
        val assetConditionsFirstRow = assetConditionsSheet.headers
        val locationsSheet = sheets.sheets[3]
        val locationsFirstRow = locationsSheet.headers


        if(
            assetsFirstRow[0]!="AssetId"
            || assetsFirstRow[1]!="AssetTag"
            || assetsFirstRow[2]!="AssetName"
            || assetsFirstRow[3]!="AssetDescription"
            || assetsFirstRow[4]!="AssetCategory"
            || assetsFirstRow[5]!="LocationId"
            || assetsFirstRow[6]!="LocationCode"
            || assetsFirstRow[7]!="LocationName"
            || assetsFirstRow[8]!="AssetConditionId"
            || assetsFirstRow[9]!="AssetCondition"
            || assetsFirstRow[10]!="OwnerId"
            || assetsFirstRow[11]!="Owner"
            || assetsFirstRow[12]!="AssetType"
            ){
            errorMessage += getString(R.string.invalid_assets_sheet)
        }
        if (
            locationsFirstRow[0]!="UserId"
            || locationsFirstRow[1]!="ScopeRootLevel"
            || locationsFirstRow[2]!="LocationConfigurationId"
            || locationsFirstRow[3]!="LocationLevelName"
            || locationsFirstRow[4]!="TargetLevel"
            || locationsFirstRow[5]!="LocationId"
            || locationsFirstRow[6]!="Breadcrumb"
            || locationsFirstRow[7]!="LocationCode"
            || locationsFirstRow[8]!="InventoryOrderId"
            || locationsFirstRow[9]!="OrderNumber"
        ){
            errorMessage += getString(R.string.invalid_users_scope_sheet)
        }
        if(
            assetConditionsFirstRow[0]!="ConditionId"
            || assetConditionsFirstRow[1]!="ConditionName"
        ){
            errorMessage += getString(R.string.invalid_asset_conditions_sheet)

        }
        return errorMessage
    }

}