# Arrow Bloom ProGuard / R8 rules.
-keepattributes *Annotation*
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

-keepclassmembers class * {
    @androidx.compose.runtime.Composable <methods>;
}
-keep class kotlin.Metadata { *; }

-keepclassmembers class kotlinx.coroutines.** { volatile <fields>; }
-dontwarn kotlinx.coroutines.**

-keep public class com.google.android.gms.ads.** { public *; }
-dontwarn com.google.android.gms.ads.**
-dontwarn com.google.android.gms.**

-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

-keep class com.aweagle.arrowbloom.ui.** { *; }
-keep class com.aweagle.arrowbloom.engine.** { *; }
-keep class com.aweagle.arrowbloom.monetize.** { *; }
-keep class com.aweagle.arrowbloom.data.** { *; }
-keep class com.aweagle.arrowbloom.engagement.** { *; }
-keep class com.aweagle.arrowbloom.achievement.** { *; }
-keep class com.aweagle.arrowbloom.cosmetics.** { *; }

-keep class com.google.ads.mediation.vungle.VungleMediationAdapter { *; }
-keep class com.google.ads.mediation.mintegral.MintegralMediationAdapter { *; }
-keep class com.google.ads.mediation.facebook.FacebookMediationAdapter { *; }
-dontwarn com.facebook.infer.annotation.Nullsafe
-dontwarn com.facebook.infer.annotation.Nullsafe$Mode
