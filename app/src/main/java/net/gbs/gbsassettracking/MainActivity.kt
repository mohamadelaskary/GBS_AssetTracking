package net.gbs.gbsassettracking

import android.annotation.SuppressLint
import android.app.Activity
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.findNavController
import com.honeywell.aidc.AidcManager
import com.honeywell.aidc.BarcodeReader
import dagger.hilt.android.AndroidEntryPoint
import net.gbs.gbsassettracking.data.local.LanguageManager
import net.gbs.gbsassettracking.databinding.ActivityMainBinding
import net.gbs.gbsassettracking.tools.Tools

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    private var manager: AidcManager? = null
    private lateinit var binding: ActivityMainBinding

    companion object {
        var barcodeReader: BarcodeReader? = null
        var deviceSerialNumber = ""
        var onSessionExpired: (() -> Unit)? = null
        var onAccessRemoved: (() -> Unit)? = null
        fun hideBackButton(activity: Activity) {
            (activity as MainActivity).binding.back.visibility = View.INVISIBLE
        }

        fun showBackButton(activity: Activity) {
            (activity as MainActivity).binding.back.visibility = View.VISIBLE
        }

        fun hideLogOutButton(activity: Activity) {
            (activity as MainActivity).binding.logout.visibility = View.INVISIBLE
        }
        fun hideToolbar(activity: Activity) {
            (activity as MainActivity).binding.toolBar.visibility = View.INVISIBLE
        }

        fun showToolbar(activity: Activity) {
            (activity as MainActivity).binding.toolBar.visibility = View.VISIBLE
        }

        fun showLogOutButton(activity: Activity) {
            (activity as MainActivity).binding.logout.visibility = View.VISIBLE
        }

        fun changeTitle(activity: Activity, title: String) {
            (activity as MainActivity).binding.title.text = title
        }

        const val LIGHT_MODE = "light_mode"
        const val DARK_MODE = "dark_mode"
        const val ENGLISH_CODE = "en"
        const val ARABIC_CODE = "ar"
        const val LANG_CODE = "lang_code"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        if (LanguageManager.getLanguage(this) == LanguageManager.ARABIC_KEY) {
            window.decorView.layoutDirection=View.LAYOUT_DIRECTION_RTL
        } else {
            window.decorView.layoutDirection=View.LAYOUT_DIRECTION_LTR
        }
        WindowCompat.setDecorFitsSystemWindows(window, false)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }


        deviceSerialNumber = getSerialViaReflection()
        Log.d("MainActivity", "onCreate: $deviceSerialNumber")

        onSessionExpired = {
            Tools.errorDialog(this, "Your session has expired. Please log in again.")
            logOut()
        }
        onAccessRemoved = {
            Tools.errorDialog(this, "Your access has been removed. Contact your administrator.")
            logOut()
        }

        binding.back.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        binding.logout.setOnClickListener {
            logOut()
        }

        AidcManager.create(this) { aidcManager ->
            manager = aidcManager
            barcodeReader = manager!!.createBarcodeReader()
        }
    }

    private fun logOut() {
        val navController = findNavController(R.id.myNavhostfragment)
        navController.navigateUp()
        navController.navigate(R.id.loginFragment)
    }

    fun changeTitle(title: String) {
        binding.title.text = title
    }


    @SuppressLint("PrivateApi")
    fun getSerialViaReflection(): String {
        return try {
            val systemProps = Class.forName("android.os.SystemProperties")
            val get = systemProps.getMethod("get", String::class.java)

            var serial = get.invoke(null, "ro.boot.serialno") as String
            if (serial.isEmpty()) serial = get.invoke(null, "ro.serialno") as String
            if (serial.isEmpty()) serial = get.invoke(null, "ro.hsm.extserial.num") as String

            serial
        } catch (e: Exception) {
            ""
        }
    }
}