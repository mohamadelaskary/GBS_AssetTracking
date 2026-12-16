package net.gbs.gbsassettracking.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.View.OnClickListener
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.NavController
import androidx.navigation.Navigation

import androidx.viewbinding.ViewBinding
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputLayout
import net.gbs.gbsassettracking.MainActivity
import net.gbs.gbsassettracking.MainActivity.Companion.hideBackButton
import net.gbs.gbsassettracking.MainActivity.Companion.hideLogOutButton
import net.gbs.gbsassettracking.MainActivity.Companion.showBackButton
import net.gbs.gbsassettracking.MainActivity.Companion.showLogOutButton
import net.gbs.gbsassettracking.data.local.TrackingModeManager
import net.gbs.gbsassettracking.tools.LoadingDialog
import net.gbs.gbsassettracking.tools.Tools.clearInputLayoutError

abstract class BaseFragment<
//        VM : ViewModel,
        VB : ViewBinding>(private val bindingInflater: (LayoutInflater, ViewGroup?, Boolean) -> VB) : Fragment(),OnClickListener {
    lateinit var loadingDialog: LoadingDialog
//    lateinit var viewModel: VM
    lateinit var binding: VB

    abstract val title:String
    abstract val buttonList:List<MaterialButton>
    abstract val inputTextList:List<TextInputLayout>
    abstract val toolbarType : ToolbarType

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = bindingInflater(inflater, container, false)
        return binding.root
    }

    protected lateinit var navController: NavController
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        navController = Navigation.findNavController(view)
        loadingDialog = LoadingDialog(requireContext())
//        val parameterizedType = javaClass.genericSuperclass as? ParameterizedType
//
//        // now get first actual class, which is the class of VM (ProfileVM in this case)
//        @Suppress("UNCHECKED_CAST")
//        val vmClass = parameterizedType?.actualTypeArguments?.getOrNull(0) as? Class<VM>?
//        if (vmClass != null)
//            viewModel = ViewModelProvider(
//                this
//            )[vmClass]
//        else
//            Log.i("BaseFragment", "could not find VM class for $this")

        buttonList.forEach {
            it.setOnClickListener(this)
        }
        clearInputLayoutError(inputTextList)

    }



    override fun onResume() {
        super.onResume()
        changeTitle(title)
        when(toolbarType){
            ToolbarType.BackOnly -> {
                showBackButton(requireActivity())
                hideLogOutButton(requireActivity())
            }
            ToolbarType.LogoutOnly -> {
                hideBackButton(requireActivity())
                showLogOutButton(requireActivity())
            }
            ToolbarType.Clean -> {
                hideBackButton(requireActivity())
                hideLogOutButton(requireActivity())
            }
            ToolbarType.Both -> {
                showBackButton(requireActivity())
                showLogOutButton(requireActivity())
            }
        }
    }

    private fun changeTitle(title:String){
        (requireActivity() as MainActivity).changeTitle(title)
    }

    abstract override fun onClick(v: View?)

    enum class ToolbarType {
        BackOnly,LogoutOnly,Clean,Both
    }

    fun isOnline(): Boolean{
        val trackingMode = TrackingModeManager.getTrackingMode(requireContext())
        return when(trackingMode){
            TrackingModeManager.ONLINE_MODE -> {
                 true
            }
            else -> {false}
        }
    }
}