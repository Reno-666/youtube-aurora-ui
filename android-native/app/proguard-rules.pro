-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
-keep class com.reno666.youtubeaurora.model.** { *; }
-keep class com.reno666.youtubeaurora.data.local.** { *; }
-keepclassmembers class com.reno666.youtubeaurora.player.YouTubeJsBridge {
    @android.webkit.JavascriptInterface <methods>;
}
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**
