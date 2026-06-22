# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# --- General safety net ---
# Keep generic-type / annotation metadata. This is cheap (it only retains
# metadata, not code) and is relied on by Kotlin's reflection, Retrofit's
# return-type inspection, and Firebase's internals.
-keepattributes Signature,InnerClasses,EnclosingMethod,*Annotation*,Exceptions

# Don't strip Kotlin's own metadata annotation - several libraries
# (including parts of Firebase) check it via reflection at runtime.
-keep class kotlin.Metadata { *; }

# Enums: prevents a classic, easy-to-hit R8 crash where values()/valueOf()
# get optimized in a way that breaks code relying on ordinal/name lookup.
-keepclassmembers class * extends java.lang.Enum {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Parcelable CREATOR fields must survive, or Bundle/Intent extras break.
-keep class * implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator *;
}

# --- Kotlin Parcelize ---
# Some libraries (like Giphy/Jitsi) might reference Parcelize annotations.
-dontwarn kotlinx.parcelize.**

# --- Firebase Firestore ---
# Firestore's toObject()/POJO mapping uses its own reflection-based mapper
# (not Gson), and it has no way to know in advance which app-defined classes
# will be passed to it - so, unlike Gson, this one genuinely needs a manual
# keep rule for every model class used with Firestore documents.
-keepclassmembers class com.example.telecure.models.** {
    <init>(...);
    <fields>;
}
-keep class com.example.telecure.models.** { *; }

# --- Retrofit / Gson (network/ layer) ---
# Retrofit 2.9.0+ and Gson 2.11+ both bundle their own consumer ProGuard
# rules automatically - manually duplicating rules for them is redundant and
# can actually block R8 from shrinking unused parts of those libraries.
# Nothing extra is needed here as long as those library versions are used.
-dontwarn retrofit2.Platform$Java8

# --- Jitsi Meet SDK ---
# Jitsi bundles a large amount of React Native bridging/reflection-based
# native code; keep it wholesale rather than risk a missing-class crash deep
# inside a vendored dependency we don't control.
-keep class org.jitsi.** { *; }
-dontwarn org.jitsi.**

# Additional Jitsi/React Native warnings that often surface in R8
-dontwarn com.facebook.react.**
-dontwarn okio.**
-dontwarn javax.annotation.**
