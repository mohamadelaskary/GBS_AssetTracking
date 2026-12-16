package net.gbs.gbsassettracking.ui.import_export.import_data_from_files

import android.view.View
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputLayout
import net.gbs.gbsassettracking.R
import net.gbs.gbsassettracking.databinding.FragmentImportDataFromFilesBinding
import net.gbs.gbsassettracking.ui.BaseFragment

class ImportDataFromFilesFragment : BaseFragment<FragmentImportDataFromFilesBinding>(
    FragmentImportDataFromFilesBinding::inflate
) {
    override val title: String
        get() = getString(R.string.i_m_p_o_r_t_d_a_t_a)
    override val buttonList: List<MaterialButton>
        get() = listOf()
    override val inputTextList: List<TextInputLayout>
        get() = listOf()
    override val toolbarType: ToolbarType
        get() = ToolbarType.Both

    override fun onClick(v: View?) {

    }


}