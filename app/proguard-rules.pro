# Arrow Bloom ProGuard / R8 rules (offline-safe internal build).
-keepattributes *Annotation*
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

-keepclassmembers class * {
    @androidx.compose.runtime.Composable <methods>;
}
-keep class kotlin.Metadata { *; }

-keepclassmembers class kotlinx.coroutines.** { volatile <fields>; }
-dontwarn kotlinx.coroutines.**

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
