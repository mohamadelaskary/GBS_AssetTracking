package net.gbs.gbsassettracking.ui.login

import android.os.Bundle
import android.transition.TransitionInflater
import android.view.View
import android.view.View.VISIBLE
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.findNavController
import androidx.navigation.fragment.FragmentNavigatorExtras
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputLayout
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import net.gbs.gbsassettracking.MainActivity.Companion.showToolbar
import net.gbs.gbsassettracking.R
import net.gbs.gbsassettracking.data.EncryptionHelper
import net.gbs.gbsassettracking.data.remote.dto.LoginResponse
import net.gbs.gbsassettracking.databinding.FragmentLoginBinding
import net.gbs.gbsassettracking.domain.model.InventoryOrder
import net.gbs.gbsassettracking.domain.model.User
import net.gbs.gbsassettracking.tools.Tools.errorDialog
import net.gbs.gbsassettracking.tools.Tools.getEditTextValue
import net.gbs.gbsassettracking.tools.Tools.showSuccessAlerter
import net.gbs.gbsassettracking.tools.Tools.toText
import net.gbs.gbsassettracking.ui.BaseFragment
import net.gbs.gbsassettracking.ui.state.BaseState

@AndroidEntryPoint
class LoginFragment : BaseFragment<FragmentLoginBinding>(FragmentLoginBinding::inflate) {



    private val loginViewModel: LoginViewModel by viewModels()
    override val title: String
        get() = getString(R.string.l_o_g_i_n)
    override val buttonList: List<MaterialButton>
        get() = listOf(binding.login,binding.settings)
    override val inputTextList: List<TextInputLayout>
        get() = listOf()
    override val toolbarType: ToolbarType
        get() = ToolbarType.Clean

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        observeLoginResponse()
    }
    companion object{
        var ordersList = mutableListOf<InventoryOrder>()
        var userId     = ""
    }
    private fun observeLoginResponse() {
        viewLifecycleOwner.lifecycleScope.launch {
            loginViewModel.loginState.collect {
                when(it){
                    is BaseState.errorState -> {
                        errorDialog(requireContext(),
                            it.message?.toText(requireContext()) ?: getString(R.string.something_went_wrong)
                        )
                        loadingDialog.hide()
                    }
                    BaseState.idleState -> {loadingDialog.hide()}
                    BaseState.loadingState -> loadingDialog.show()
                    is BaseState.successState<*> -> {
                        loadingDialog.hide()
                        showSuccessAlerter(
                            it.message?.toText(requireContext()) ?: getString(R.string.login_successful),
                            requireActivity()
                        )
                        val userData = it.data as? User
                        if (userData != null) {
                            ordersList.clear()
                            ordersList.addAll(userData.userOrders)
                            userId = userData.userId
                            if (userData.isMobileAdmin == true)
                                navController.navigate(R.id.action_loginFragment_to_adminMenuFragment)
                            else
                                navController.navigate(R.id.action_loginFragment_to_mainMenuFragment)
                        }
                    }
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sharedElementEnterTransition = TransitionInflater.from(context).inflateTransition(android.R.transition.move).apply {
            duration = 500 // milliseconds
        }
    }
    override fun onClick(v: View?) {
        when(v?.id){
           R.id.settings ->{
               navController.navigate(R.id.action_loginFragment_to_settingsFragment)
           }
            R.id.login ->{
                val userName = getEditTextValue(binding.userName)
                val password = getEditTextValue(binding.password)
                if(!isOnline())
                    EncryptionHelper.encrypt(password)
                if (isReadyToLogin(userName,password)){
                    loginViewModel.login(userName,password,isOnline())
                }
            }
        }
    }

    private fun isReadyToLogin(userName: String, password: String): Boolean {
        var isReady = true
        if (userName.isEmpty()) {
            binding.userName.error = getString(R.string.please_enter_user_name)
            isReady = false
        }
        if (password.isEmpty()) {
            binding.password.error = getString(R.string.please_enter_password)
            isReady = false
        }
        return isReady
    }


    @OptIn(DelicateCoroutinesApi::class)
    override fun onResume() {
        super.onResume()
        showToolbar(requireActivity())
     //   binding.viewsContent.visibility = VISIBLE
        GlobalScope.launch(Dispatchers.Main) {
            delay(500)
            binding.viewsContent.visibility = VISIBLE
        }
    }

}