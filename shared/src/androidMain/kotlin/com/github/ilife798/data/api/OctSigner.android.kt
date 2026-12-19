package com.github.ilife798.data.api

import com.github.ilife798.ApplicationContext
import com.ilife.lib.common.util.OctUtil

// 官方 native 签名（liboct.so）的 Android 实现，逐项对齐官方 OctUtil：
//   a() 时间桶：30 * (now / 30000)，padStart(8,'0') 后取末 8 位
//   b() token：空白取空串，长度 >= 8 取中间 8 位，否则 padStart(8,'0')
//   c() 接口路径：trim + 小写 + 去除非 [a-z0-9] 字符，padStart(8,'0') 后取末 8 位
//   f() 参数串：按 & 切分后排序再拼回
actual object OctSigner {
    actual fun available(): Boolean = OctUtil.ensureLoaded()

    actual fun sign(
        params: String,
        urlPath: String,
        token: String,
    ): String? {
        if (!available()) return null
        return try {
            OctUtil.s(
                ApplicationContext.instance,
                sortParams(params),
                tokenMiddle8(token),
                pathTail8(urlPath),
                timeBucket8(),
            )
        } catch (t: Throwable) {
            null
        }
    }

    private fun sortParams(params: String): String = params.split("&").sorted().joinToString("&")

    private fun tokenMiddle8(token: String): String =
        when {
            token.isBlank() -> ""
            token.length >= 8 -> token.substring((token.length - 8) / 2, (token.length - 8) / 2 + 8)
            else -> token.padStart(8, '0')
        }

    private fun pathTail8(urlPath: String): String =
        urlPath
            .trim()
            .lowercase()
            .replace(Regex("[^a-z0-9]"), "")
            .padStart(8, '0')
            .takeLast(8)

    private fun timeBucket8(): String =
        (30 * (System.currentTimeMillis() / 30000))
            .toString()
            .padStart(8, '0')
            .takeLast(8)
}
