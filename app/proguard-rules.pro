# ProGuard rules for MedRussia
# Add project-specific rules here.

# Supabase / Ktor / Serialization rules (often needed)
-keepattributes Signature, Annotation, *Annotation*
-keep class io.github.jan.supabase.** { *; }
-keep class io.ktor.** { *; }
-keep class kotlinx.serialization.** { *; }
-keepclassmembers class * {
    @kotlinx.serialization.Serializable *;
}

# Ktor-specific fixes for Android
-dontwarn java.lang.management.**
