# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

-dontwarn com.squareup.okhttp.**
-dontwarn org.jetbrains.anko.internals.AnkoInternals

-dontwarn org.codehaus.**
-dontwarn okio.**

# EventBus 3.0
-keepclassmembers class ** {
    public void onEvent*(**);
}

## EventBus 3.0 annotation
#-keepclassmembers class * {
#    @de.greenrobot.event.Subscribe <methods>;
#}
#-keep enum de.greenrobot.event.ThreadMode { *; }
#
## Only required if you use AsyncExecutor
#-keepclassmembers class * extends de.greenrobot.event.util.ThrowableFailureEvent {
#    <init>(java.lang.Throwable);
#}

-assumenosideeffects class android.util.Log{
   public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int i(...);
    public static int w(...);
    public static int d(...);
    public static int e(...);
}

-keepclassmembers class com.csplmrepair.microtek.data.model**{ *; }
-keepclassmembers class com.csplmrepair.microtek.ui.navdrawer.Leave_Application.AppliedLeaveModel{ *; }

-keep class androidx.appcompat.widget.**{ *; }

-keepclassmembers class net.sourceforge.zbar.ImageScanner { *; }
-keepclassmembers class net.sourceforge.zbar.Image { *; }
-keepclassmembers class net.sourceforge.zbar.Symbol { *; }
-keepclassmembers class net.sourceforge.zbar.SymbolSet { *; }

# Keep Retrofit interfaces
-keep interface retrofit2.** { *; }
-keep class com.csplmrepair.microtek.data.retrofit.** { *; }

# Keep lambdas and prevent obfuscation issues
-keepclassmembers class * {
    @retrofit2.http.* <methods>;
}
-dontwarn retrofit2.**
-dontwarn okio.**
-dontwarn javax.annotation.Nullable

-keepattributes Signature
-keepattributes *Annotation*
-keep class com.google.gson.** { *; }
-keep class retrofit2.** { *; }
-keep class okhttp3.** { *; }


-keep class dagger.** { *; }
-keep class javax.inject.** { *; }
-keep class * implements dagger.hilt.internal.GeneratedComponent { *; }

-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }

-keepattributes Signature
-keepattributes *Annotation*

-keep class com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.reflect.TypeToken

-keep class com.csplmrepair.microtek.data.model.** { *; }

