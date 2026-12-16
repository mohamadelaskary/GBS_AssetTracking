package net.gbs.gbsassettracking.tools

import android.app.Activity
import android.content.Context
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.NavHostFragment
import com.google.android.material.textfield.TextInputLayout
import com.tapadoo.alerter.Alerter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import net.gbs.gbsassettracking.R
import net.gbs.gbsassettracking.domain.model.ResponseMessage
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

object Tools {
    fun save(context: Context, data: String,key: String) {
        val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        prefs.edit().putString(key, data).apply()
    }

    fun get(context: Context, key: String,default:String): String {
        val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        return prefs.getString(key, default)!!
    }
    fun isValidUrl(url: String): Boolean {
        return try {
            url.toHttpUrlOrNull()
            true
        } catch (e: Exception) {
            false
        }
    }
    fun getEditTextText(inputLayout: TextInputLayout): String {
        return inputLayout.editText?.text.toString().trim()
    }

    suspend fun testBaseUrl(url: String): Result<Boolean> {
        return withContext(Dispatchers.IO) {
            try {
                val client = OkHttpClient.Builder()
                    .connectTimeout(3, TimeUnit.SECONDS)
                    .readTimeout(3, TimeUnit.SECONDS)
                    .build()
                Log.d("Tools", "testBaseUrl: $url")
                val request = Request.Builder()
                    .url(url)
                    .get()
                    .build()

                val response = client.newCall(request).execute()

                if (response.isSuccessful) {
                    Result.success(true)
                } else {
                    Result.failure(Exception("Server responded with ${response.code}"))
                }

            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    fun clearInputLayoutError(inputLayouts: List<TextInputLayout>) {
        for (inputLayout in inputLayouts) {
            inputLayout.editText!!.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence,
                    start: Int,
                    count: Int,
                    after: Int
                ) {
                    inputLayout.error = null
                }

                override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
                    inputLayout.error = null
                }

                override fun afterTextChanged(s: Editable) {
                    inputLayout.error = null
                }
            })
        }
    }
    fun back(fragment: Fragment?) {
        val navController = NavHostFragment.findNavController(fragment!!)
        navController.popBackStack()
    }
    fun getEditTextValue(userName: TextInputLayout):String {
        return userName.editText?.text.toString().trim()
    }

    fun errorDialog(context: Context,message:String){
        return CustomDialog(context, message, R.drawable.ic_warning_alert).show()
    }
    fun showSuccessAlerter(message: String, activity: Activity) {
        Alerter.create(activity).setText(message)
            .setIcon(R.drawable.ic_done)
            .setBackgroundColorInt(activity.resources.getColor(R.color.alerter_success_color))
            .setDuration(1000)
            .setTextAppearance(R.style.alerter_text_appearance)
            .setEnterAnimation(com.tapadoo.alerter.R.anim.alerter_slide_in_from_top)
            .setExitAnimation(com.tapadoo.alerter.R.anim.alerter_slide_out_to_top)
            .show()
    }
    fun multiChoiceDialog(context:Context,title:String,message:String,positiveButtonText:String,negativeButtonText:String,onDialogButtonsClicked: MultipleChoiceDialog.OnDialogButtonsClicked): MultipleChoiceDialog{
        return MultipleChoiceDialog(context,title,message,positiveButtonText,negativeButtonText,onDialogButtonsClicked)
    }
    fun ResponseMessage.toText(context: Context): String {
        return when(this) {
            is ResponseMessage.Dynamic -> value
            is ResponseMessage.Resource -> context.getString(resId)
        }
    }
}