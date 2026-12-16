package net.gbs.gbsassettracking.ui.main

import android.os.Bundle
import android.view.View
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputLayout
import net.gbs.gbsassettracking.R
import net.gbs.gbsassettracking.databinding.FragmentMainMenuBinding
import net.gbs.gbsassettracking.ui.BaseFragment

class MainMenuFragment : BaseFragment<FragmentMainMenuBinding>(FragmentMainMenuBinding::inflate) {
    override val title: String
        get() = getString(R.string.t_r_a_c_k_i_n_g_m_e_n_u)
    override val buttonList: List<MaterialButton>
        get() = listOf(binding.startTracking,binding.transferAsset)
    override val inputTextList: List<TextInputLayout>
        get() = listOf()
    override val toolbarType: ToolbarType
        get() = ToolbarType.LogoutOnly

    override fun onClick(v: View?) {
        when(v?.id){
            R.id.start_tracking ->{
                navController.navigate(R.id.action_mainMenuFragment_to_selectLocationFragment)
            }
            R.id.transfer_asset -> {
                navController.navigate(R.id.action_mainMenuFragment_to_transferMenuFragment)
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

    }

}