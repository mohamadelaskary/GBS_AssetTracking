package net.gbs.gbsassettracking.tools
import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.result.ActivityResultCaller
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment

/**
 * Handles READ/WRITE storage permissions across all Android versions (API 21 → 34+).
 *
 * Usage:
 *   val manager = StoragePermissionManager(this) { granted ->
 *       if (granted) openFilePicker()
 *   }
 *   // In your button click:
 *   manager.requestIfNeeded()
 */
class StoragePermissionManager(
    private val caller: ActivityResultCaller,
    private val onResult: (granted: Boolean) -> Unit
) {

    private val permissionLauncher: ActivityResultLauncher<Array<String>> =
        caller.registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { results ->
            val allGranted = results.values.all { it }
            onResult(allGranted)
        }

    private fun getContext(): Context? {
        return (caller as? Context) ?: (caller as? Fragment)?.context
    }

    /**
     * Call this from your button click.
     * Automatically checks version and either proceeds or requests permission.
     */
    fun requestIfNeeded() {
        val context = getContext() ?: return
        when {
            // Android 13+ (API 33+): No storage permission needed for SAF/file picker
            // For media files specifically, use READ_MEDIA_* permissions
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> {
                // SAF (file picker) doesn't need any permission on API 33+
                // We go ahead directly — permission is implicitly granted via picker
                onResult(true)
            }

            // Android 6–12 (API 23–32): Runtime permissions required
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.M -> {
                val permissions = getRequiredPermissions()
                val notGranted = permissions.filter { !isGranted(context, it) }

                if (notGranted.isEmpty()) {
                    onResult(true)
                } else {
                    permissionLauncher.launch(notGranted.toTypedArray())
                }
            }

            // Android < 6 (API < 23): Permissions are granted at install time
            else -> onResult(true)
        }
    }

    /**
     * Returns true if all required permissions are currently granted.
     */
    fun hasPermission(): Boolean {
        val context = getContext() ?: return false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) return true
        return getRequiredPermissions().all { isGranted(context, it) }
    }

    private fun isGranted(context: Context, permission: String): Boolean =
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

    private fun getRequiredPermissions(): List<String> {
        val permissions = mutableListOf<String>()
        // READ_EXTERNAL_STORAGE is needed up to API 32
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.S_V2) {
            permissions.add(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
        // WRITE_EXTERNAL_STORAGE is needed up to API 28
        // (API 29+ uses MediaStore or requestLegacyExternalStorage which still needs WRITE but MediaStore is preferred)
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {
            permissions.add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        }
        return permissions
    }
}