package com.medrussia.app.data.util

/**
 * Standardized Central Error Messages & Copy Matrix for MedRussia Android.
 * Follows security best practices (anti-enumeration) and consistent UX guidelines.
 */
object AppErrorMessages {

    // 🌐 1. Network / Connectivity
    object Network {
        const val NO_INTERNET = "No internet connection — Please check your connection and try again."
        const val CONNECTION_LOST = "Connection lost — Please check your internet connection."
        const val SERVER_UNREACHABLE = "Unable to connect — Please try again in a moment."
        const val REQUEST_TIMEOUT = "Request timed out — Please try again."
        const val SERVER_ERROR = "Something went wrong — We're having trouble connecting to our servers."
    }

    // 🔐 2. Login / Authentication
    object Auth {
        // Uniform message to prevent account enumeration
        const val INVALID_CREDENTIALS = "Invalid email or password — Please check your credentials and try again."
        const val EMAIL_NOT_VERIFIED = "Email not verified — Please verify your email before signing in."
        const val ACCOUNT_DISABLED = "Account unavailable — This account is currently unavailable."
        const val SESSION_EXPIRED = "Session expired — Please sign in again."
        const val ALREADY_LOGGED_IN = "You're already signed in."
    }

    // 📝 3. Registration
    object Registration {
        const val ACCOUNT_EXISTS = "Account already exists — Try signing in instead."
        const val INVALID_EMAIL = "Enter a valid email address."
        const val WEAK_PASSWORD = "Password is too weak — Use at least 8 characters."
        const val PASSWORD_MISMATCH = "Passwords don't match — Please try again."
        const val REQUIRED_FIELD = "This field is required."
        const val INVALID_PHONE = "Enter a valid phone number."
        const val REGISTRATION_FAILED = "Couldn't create your account — Please try again."
    }

    // 📧 4. Email Verification / Password Reset
    object Verification {
        const val VERIFICATION_SENT = "Verification email sent — Check your inbox."
        const val VERIFICATION_FAILED = "Couldn't verify your email — Please try again."
        const val RESET_EMAIL_SENT = "Password reset email sent — Check your inbox."
        const val RESET_FAILED = "Couldn't reset your password — Please try again."
        const val INVALID_OR_EXPIRED_LINK = "This link is invalid or has expired."
    }

    // 📁 5. Documents / KYC
    object Documents {
        const val UPLOAD_FAILED = "Upload failed — Please try again."
        const val FILE_TOO_LARGE = "File is too large — Please choose a smaller file."
        const val UNSUPPORTED_FORMAT = "Unsupported file type — Please select a PDF, JPG, or PNG."
        const val PERMISSION_DENIED = "Unable to access this document."
        const val DOWNLOAD_FAILED = "Couldn't download the document — Please try again."
        const val DOCUMENT_MISSING = "Document unavailable — It may have been removed or moved."
    }

    // 🎓 6. Application
    object Application {
        const val SAVE_FAILED = "Couldn't save your changes — Please try again."
        const val APPLICATION_UNAVAILABLE = "Application unavailable — Please try again later."
        const val UNAUTHORIZED = "You don't have permission to perform this action."
        const val ALREADY_SUBMITTED = "Application already submitted."
        const val INVALID_DATA = "Some information is invalid — Please review your details."
    }

    // 🤖 7. AI Counselor
    object AiCounselor {
        const val AI_UNAVAILABLE = "AI counselor is temporarily unavailable — Please try again later."
        const val AI_TIMEOUT = "The response took too long — Please try again."
        const val AI_REQUEST_FAILED = "Couldn't get a response — Please try again."
        const val RATE_LIMITED = "Too many requests — Please wait a moment and try again."
        const val EMPTY_RESPONSE = "No response received — Please try asking again."
    }

    // 🔒 8. Security / Authorization
    object Security {
        const val UNAUTHORIZED = "You're not authorized to perform this action."
        const val FORBIDDEN = "Access denied — You don't have permission to access this resource."
        const val RESOURCE_UNAVAILABLE = "This information is unavailable."
        const val SUSPICIOUS_REQUEST = "Request could not be completed."
        const val SESSION_INVALID = "Your session is no longer valid — Please sign in again."
    }

    // 📱 9. Generic App Errors
    object Generic {
        const val UNEXPECTED_ERROR = "Something went wrong — Please try again."
        const val DATA_LOADING_FAILED = "Couldn't load this information — Pull to refresh and try again."
        const val EMPTY_DATA = "Nothing to show yet."
        const val FEATURE_UNAVAILABLE = "This feature is temporarily unavailable."
        const val UPDATE_REQUIRED = "Update required — Please install the latest version of MedRussia."
    }

    /**
     * Maps raw exceptions to standardized user-friendly error messages.
     */
    fun mapExceptionToMessage(e: Throwable?): String {
        if (e == null) return Generic.UNEXPECTED_ERROR
        val msg = e.message ?: ""
        return when {
            msg.contains("timeout", ignoreCase = true) -> Network.REQUEST_TIMEOUT
            msg.contains("network", ignoreCase = true) || msg.contains("connection", ignoreCase = true) || msg.contains("unreachable", ignoreCase = true) -> Network.NO_INTERNET
            msg.contains("email not confirmed", ignoreCase = true) || msg.contains("email_not_confirmed", ignoreCase = true) -> Auth.EMAIL_NOT_VERIFIED
            msg.contains("invalid login credentials", ignoreCase = true) || msg.contains("user not found", ignoreCase = true) || msg.contains("invalid password", ignoreCase = true) -> Auth.INVALID_CREDENTIALS
            msg.contains("already registered", ignoreCase = true) || msg.contains("unique", ignoreCase = true) -> Registration.ACCOUNT_EXISTS
            msg.contains("rate limit", ignoreCase = true) || msg.contains("429", ignoreCase = true) -> AiCounselor.RATE_LIMITED
            msg.contains("jwt", ignoreCase = true) || msg.contains("session", ignoreCase = true) || msg.contains("expired", ignoreCase = true) -> Auth.SESSION_EXPIRED
            else -> msg.takeIf { it.isNotBlank() && !it.contains("Exception", ignoreCase = true) } ?: Generic.UNEXPECTED_ERROR
        }
    }
}
