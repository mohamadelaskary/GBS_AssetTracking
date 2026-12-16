package net.gbs.gbsassettracking.ui.admin_menu

import android.view.View
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputLayout
import net.gbs.gbsassettracking.R
import net.gbs.gbsassettracking.databinding.FragmentAdminMenuBinding
import net.gbs.gbsassettracking.ui.BaseFragment

class AdminMenuFragment : BaseFragment<FragmentAdminMenuBinding>(FragmentAdminMenuBinding::inflate) {
    override val title: String
        get() = getString(R.string.m_a_i_n_m_e_n_u)
    override val buttonList: List<MaterialButton>
        get() = listOf(binding.adminMenu,binding.trackingMenu)
    override val inputTextList: List<TextInputLayout>
        get() = listOf()
    override val toolbarType: ToolbarType
        get() = ToolbarType.Both

    override fun onClick(v: View?) {
        when(v?.id){
             R.id.admin_menu ->{
                 navController.navigate(R.id.action_adminMenuFragment_to_importExportMenuFragment)
             }
            R.id.tracking_menu ->{
                navController.navigate(R.id.action_adminMenuFragment_to_mainMenuFragment)
            }
        }
    }
}