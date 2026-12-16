package net.gbs.gbsassettracking.ui.splash

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import net.gbs.gbsassettracking.R
import net.gbs.gbsassettracking.databinding.FragmentSplashBinding
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.FragmentNavigatorExtras
import androidx.lifecycle.lifecycleScope
import net.gbs.gbsassettracking.MainActivity.Companion.hideToolbar


class SplashFragment : Fragment() {

    private lateinit var binding: FragmentSplashBinding
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentSplashBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onResume() {
        super.onResume()
        hideToolbar(requireActivity())
        viewLifecycleOwner.lifecycleScope.launch {
            delay(3000) // 3 seconds
            val extras = FragmentNavigatorExtras(
                 binding.splashLogo to getString(R.string.gbs_logo) // name must match transitionName
            )
            findNavController().navigate(R.id.action_splashFragment_to_loginFragment,null,null,extras)
        }
    }

}