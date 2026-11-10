# Add project specific ProGuard rules here.
-keepclassmembers class * {
    @androidx.room.* *;
}
-keep class com.easyquiz.domain.** { *; }
-keep class com.easyquiz.network.dto.** { *; }
-keep class com.easyquiz.database.entity.** { *; }
