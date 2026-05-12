# Add project specific ProGuard rules here.
# By default, the flags in this file are appended to flags specified
# in /android_sdk/tools/proguard.proguard-android.txt
# You can edit the include path and order by changing the proguardFiles
# directive in build.gradle.
#
# For more details, see
#   https://developer.android.com/guide/components/intents-filters.html#Types of application mistakes

# Add any project specific keep options here:

# If your project uses methods to manipulate resource references at compile time,
# you must keep the class members that are referenced this way.
# This is relevant for ButterKnife, Picasso and many other libraries.
# Also, see the Android Gradle plugin's 'consumer-rules.pro' for more details.

# Keep Kotlin coroutines
-keep class kotlinx.coroutines.** { *; }

# Keep Hilt
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }

# Keep ML Kit
-keep class com.google.mlkit.** { *; }

# Keep Room
-keep class * extends androidx.room.RoomDatabase { *; }
-keep class * extends androidx.room.RoomOpenHelper { *; }

# Keep Timber
-keep class timber.log.Timber { *; }

# Keep Gson (if used)
-keep class com.google.gson.** { *; }

# Keep OkHttp (if used)
-keep class okhttp3.** { *; }
-keep interface okhttp3.** { *; }

# Keep Retrofit (if used)
-keep class retrofit2.** { *; }
-keep interface retrofit2.** { *; }

# Keep WorkManager
-keep class androidx.work.** { *; }

# Don't obfuscate model classes
-keep class com.taobao.coinassistant.domain.model.** { *; }
-keep class com.taobao.coinassistant.data.local.entity.** { *; }

# Keep all native method names and their calling classes
-keepclasseswithmembernames class * {
    native <methods>;
}

# Keep all classes that contain @Keep annotation
-keep class androidx.annotation.Keep
-keep @androidx.annotation.Keep class * { *; }

# Keep all classes that are referenced in the Android manifest
-keep public class * extends android.app.Activity
-keep public class * extends android.app.Application
-keep public class * extends android.app.Service
-keep public class * extends android.content.BroadcastReceiver
-keep public class * extends android.content.ContentProvider
-keep public class * extends android.app.backup.BackupAgentHelper
-keep public class * extends android.preference.Preference
-keep public class * extends android.view.View
-keep public class com.android.vending.licensing.ILicensingService

# Keep the support library
-keep class android.support.** { *; }
-keep interface android.support.** { *; }

# Keep the AndroidX library
-keep class androidx.** { *; }
-keep interface androidx.** { *; }
