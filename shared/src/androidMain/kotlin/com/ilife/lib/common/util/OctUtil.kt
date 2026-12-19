package com.ilife.lib.common.util

import android.content.Context

// 官方 liboct.so 在 JNI_OnLoad 里用 RegisterNatives 把 native 方法注册到本类。
// 类名、方法名与方法签名必须与 so 内注册值逐字一致：
//   类 com/ilife/lib/common/util/OctUtil
//   方法 s
//   签名 (Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
// 任意一项不符，加载或调用都会抛 UnsatisfiedLinkError。
object OctUtil {
    private var loaded = false

    @JvmStatic
    external fun s(
        context: Context,
        params: String,
        token: String,
        urlPath: String,
        bucket: String,
    ): String

    // so 只提供 arm64-v8a / armeabi-v7a 两种架构，其它架构加载失败时返回 false，调用方回退 md5 签名
    fun ensureLoaded(): Boolean {
        if (loaded) return true
        loaded =
            try {
                System.loadLibrary("oct")
                true
            } catch (t: Throwable) {
                false
            }
        return loaded
    }
}
