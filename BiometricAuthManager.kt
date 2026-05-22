package com.antigravity.os.remote.security

import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import kotlinx.coroutines.suspendCancellableCoroutine
import timber.log.Timber
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Manages biometric authentication (fingerprint, face) for app-level locking.
 *
 * Referenced by [`SettingsViewModel`](app/src/main/java/com/antigravity/os/remote/ui/screens/settings/SettingsViewModel.kt)
 * when the user toggles biometric lock in settings, and by
 * [`MainActivity`](app/src/main/java/com/antigravity/os/remote/ui/MainActivity.kt)
 * on app foreground to gate access.
 */
class BiometricAuthManager(private val context: Context) {

    // --- Availability ---

    /**
     * Check whether the device supports and has enrolled biometric credentials.
     */
    fun canAuthenticate(): BiometricAvailability {
        val biometricManager = BiometricManager.from(context)
        return when (biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)) {
            BiometricManager.BIOMETRIC_SUCCESS -> BiometricAvailability.Available
            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE -> BiometricAvailability.NoHardware
            BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE -> BiometricAvailability.HardwareUnavailable
            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> BiometricAvailability.NotEnrolled
            BiometricManager.BIOMETRIC_ERROR_SECURITY_UPDATE_REQUIRED -> BiometricAvailability.SecurityUpdateRequired
            else -> BiometricAvailability.Unavailable
        }
    }

    // --- Authenticate ---

    /**
     * Launch the biometric prompt and suspend until the user authenticates or cancels.
     *
     * @param activity The host FragmentActivity (required for BiometricPrompt).
     * @param title Dialog title shown to the user.
     * @param subtitle Optional subtitle.
     * @return true if authentication succeeded, false if cancelled.
     * @throws SecurityException if biometrics are unavailable or auth fails.
     */
    suspend fun authenticate(
        activity: FragmentActivity,
        title: String = "Authenticate",
        subtitle: String = "Verify your identity to access Anti-Gravity OS Remote"
    ): BiometricResult = suspendCancellableCoroutine { continuation ->

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle(subtitle)
            .setNegativeButtonText("Cancel")
            .setAllowedAuthenticators(
                BiometricManager.Authenticators.BIOMETRIC_STRONG
            )
            .build()

        val executor = ContextCompat.getMainExecutor(context)

        val prompt = BiometricPrompt(activity, executor, object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                Timber.d("Biometric authentication succeeded")
                if (continuation.isActive) {
                    continuation.resume(BiometricResult.Success)
                }
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                Timber.w("Biometric error: $errorCode - $errString")
                if (continuation.isActive) {
                    if (errorCode == BiometricPrompt.ERROR_NEGATIVE_BUTTON ||
                        errorCode == BiometricPrompt.ERROR_USER_CANCELED ||
                        errorCode == BiometricPrompt.ERROR_CANCELED) {
                        continuation.resume(BiometricResult.Cancelled)
                    } else {
                        continuation.resume(BiometricResult.Error(errString.toString(), errorCode))
                    }
                }
            }

            override fun onAuthenticationFailed() {
                Timber.w("Biometric authentication failed - invalid biometric")
                // This is called on individual failed attempts; the prompt stays open.
                // We don't resume here so the user gets multiple attempts.
            }
        })

        prompt.authenticate(promptInfo)

        continuation.invokeOnCancellation {
            prompt.cancelAuthentication()
        }
    }
}

/**
 * Represents the outcome of a biometric authentication attempt.
 */
sealed class BiometricResult {
    data object Success : BiometricResult()
    data object Cancelled : BiometricResult()
    data class Error(val message: String, val errorCode: Int) : BiometricResult()
}

/**
 * Device biometric capability status.
 */
enum class BiometricAvailability {
    Available,
    NoHardware,
    HardwareUnavailable,
    NotEnrolled,
    SecurityUpdateRequired,
    Unavailable
}