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

# arouter
-keep public class com.alibaba.android.arouter.routes.**{*;}
-keep public class com.alibaba.android.arouter.facade.**{*;}
-keep class * implements com.alibaba.android.arouter.facade.template.ISyringe{*;}

# 如果使用了 byType 的方式获取 Service，需添加下面规则，保护接口
-keep interface * implements com.alibaba.android.arouter.facade.template.IProvider

# 如果使用了 单类注入，即不定义接口实现 IProvider，需添加下面规则，保护实现
-keep class * implements com.alibaba.android.arouter.facade.template.IProvider

# retrofit
# Retrofit does reflection on generic parameters. InnerClasses is required to use Signature and
# EnclosingMethod is required to use InnerClasses.
-keepattributes Signature, InnerClasses, EnclosingMethod

# Retrofit does reflection on method and parameter annotations.
-keepattributes RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations

# Retain service method parameters when optimizing.
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}

# Ignore annotation used for build tooling.
-dontwarn org.codehaus.mojo.animal_sniffer.IgnoreJRERequirement

# Ignore JSR 305 annotations for embedding nullability information.
-dontwarn javax.annotation.**

# Guarded by a NoClassDefFoundError try/catch and only used when on the classpath.
-dontwarn kotlin.Unit

# Top-level functions that can only be used by Kotlin.
-dontwarn retrofit2.KotlinExtensions
-dontwarn retrofit2.KotlinExtensions$*

# With R8 full mode, it sees no subtypes of Retrofit interfaces since they are created with a Proxy
# and replaces all potential values with null. Explicitly keeping the interfaces prevents this.
-if interface * { @retrofit2.http.* <methods>; }
-keep,allowobfuscation interface <1>

# AndroidX
-keep class com.google.android.material.** {*;}
-keep class android.databinding.** { *; }
-keep class androidx.** {*;}

-keep public class * extends androidx.**

-keep interface androidx.** {*;}

-dontwarn com.google.android.material.**
-dontwarn androidx.**

# bugly
-dontwarn com.tencent.bugly.**
-keep public class com.tencent.bugly.**{*;}

# tinker混淆规则 - 优化版
-dontwarn com.tencent.tinker.**
-keep class com.tencent.tinker.** { *; }

# 保护 Bugly 相关类
-dontwarn com.tencent.bugly.**
-keep public class com.tencent.bugly.**{*;}

# 保护 Tinker 的核心类和方法
-keep class com.tencent.tinker.loader.** { *; }
-keep class com.tencent.tinker.loader.shareutil.** { *; }
-keep class com.tencent.tinker.loader.hotplug.** { *; }

# 保护 Bugly 的 Tinker 相关类
-keep class com.tencent.bugly.beta.tinker.** { *; }

# 保护所有可能被混淆的类名模式 - 更精确的规则
-keep class k.b.a.a.** { *; }
-keepclassmembers class k.b.a.a.** { *; }

# 保护所有可能被 Tinker 使用的工具类
-keep class * implements com.tencent.tinker.loader.shareutil.** { *; }

# 保护 Tinker 的反射相关类
-keep class com.tencent.tinker.loader.shareutil.ShareReflectUtil { *; }
-keep class com.tencent.tinker.loader.shareutil.ShareTinkerInternals { *; }
-keep class com.tencent.tinker.loader.shareutil.SharePatchFileUtil { *; }
-keep class com.tencent.tinker.loader.shareutil.SharePatchInfo { *; }
-keep class com.tencent.tinker.loader.shareutil.ShareIntentUtil { *; }
-keep class com.tencent.tinker.loader.shareutil.ShareElfFile { *; }
-keep class com.tencent.tinker.loader.shareutil.ShareFileLockHelper { *; }
-keep class com.tencent.tinker.loader.shareutil.ShareResPatchInfo { *; }
-keep class com.tencent.tinker.loader.shareutil.ShareDexDiffPatchInfo { *; }

# 保护 Tinker 的异常类
-keep class com.tencent.tinker.loader.TinkerRuntimeException { *; }
-keep class com.tencent.tinker.loader.TinkerUncaughtHandler { *; }

# 保护 Tinker 的加载器类
-keep class com.tencent.tinker.loader.TinkerLoader { *; }
-keep class com.tencent.tinker.loader.TinkerDexLoader { *; }
-keep class com.tencent.tinker.loader.TinkerResourceLoader { *; }
-keep class com.tencent.tinker.loader.TinkerSoLoader { *; }
-keep class com.tencent.tinker.loader.SystemClassLoaderAdder { *; }
-keep class com.tencent.tinker.loader.TinkerDexOptimizer { *; }

# 保护 Tinker 的热插拔相关类
-keep class com.tencent.tinker.loader.hotplug.ActivityStubManager { *; }
-keep class com.tencent.tinker.loader.hotplug.ActivityStubs { *; }
-keep class com.tencent.tinker.loader.hotplug.interceptor.** { *; }
-keep class com.tencent.tinker.loader.hotplug.interceptor.ServiceBinderInterceptor { *; }
-keep class com.tencent.tinker.loader.hotplug.interceptor.TinkerHackInstrumentation { *; }

# 保护所有可能被混淆的类名模式 - 更广泛的保护
-keep class k.** { *; }
-keep class com.tencent.** { *; }

# 保护 Tinker 的内部工具类 - 防止方法被混淆
-keepclassmembers class com.tencent.tinker.** {
    public *;
    protected *;
    private *;
}

# 保护所有可能被 Tinker 使用的内部类
-keep class * extends com.tencent.tinker.** { *; }
-keep class * implements com.tencent.tinker.** { *; }

# 保护所有可能被混淆的类名模式
-keep class k.** { *; }
-keep class com.tencent.** { *; }

# app specific
-keep class org.devio.as.proj.main.HiApplication
#-keep class org.devio.as.proj.common.appinfo.HiAppInfo { *; }
#-keep class org.devio.as.proj.biz_home.home.HomeTabFragment{
#*;
#}
#-keep class org.devio.as.proj.biz_home.home.HomeTabFragment$Companion{
#  *;
#}
-keep class org.devio.as.proj.biz_home.model** { *; }
-keepclassmembers class * extends androidx.lifecycle.ViewModel {
   *;
}

# Gson
-keepclassmembers public class com.google.gson.**
-keepclassmembers public class com.google.gson.** {public private protected *;}
-keep @interface com.google.gson.annotations.SerializedName
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

# kotlin
-keep class kotlin.** { *; }
-keep class kotlin.Metadata { *; }
-dontwarn kotlin.**
-keepclassmembers class **$WhenMappings {
    <fields>;
}
-keepclassmembers class kotlin.Metadata {
    public <methods>;
}
-assumenosideeffects class kotlin.jvm.internal.Intrinsics {
    static void checkParameterIsNotNull(java.lang.Object, java.lang.String);
}

-keepclasseswithmembernames class * {
    native <methods>;
}

-keepclassmembers class * extends android.app.Activity {
   public void *(android.view.View);
}
-keepclassmembers class * implements android.os.Parcelable {
  public static final android.os.Parcelable$Creator *;
}
-keep class **.R$* {*;}
-keepclassmembers enum * { *;}

-keepclassmembers class * {
   public <init> (org.json.JSONObject);
}

-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
-keep class **.R$*{
public static final int *;
}

-keep class **.BR$*{
public static final int *;
}

# Room
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# Glide
#-keep public class * implements com.bumptech.glide.module.GlideModule
#-keep class * extends com.bumptech.glide.module.AppGlideModule {
# <init>(...);
#}
-keep public enum com.bumptech.glide.load.ImageHeaderParser$** {
  **[] $VALUES;
  public *;
}
#-keep class com.bumptech.glide.load.data.ParcelFileDescriptorRewinder$InternalRewinder {
#  *** rewind();
#}

# MultiDex
-keep class androidx.multidex.** { *; }