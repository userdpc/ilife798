package com.github.ilife798.data.api

import com.github.ilife798.util.currentTimeMillis

/**
 * 官方 3.1.10+ 签名算法（纯 Kotlin 实现，已对照官方 liboct.so 逐位验证）：
 *
 *   sign = hex( BLAKE3-keyed( key, msg ) [0..15] )
 *   key  = "Ys3yx=j7" + 时间桶8 + token8 + 路径8        （固定 32 字节 ASCII）
 *   msg  = 参数串按 "&" 拆分排序后重新拼接
 *
 * 其中：
 *   时间桶8 = 30 * (毫秒 / 30000)，补零到 8 位后取末 8 位
 *   token8  = token 长度 ≥ 8 时取中间 8 位，否则左补 '0' 到 8 位
 *   路径8   = 路径转小写、去掉非 [a-z0-9] 后左补 '0' 到 8 位，取末 8 位
 */
object OctSigner {
    private const val KEY_PREFIX = "Ys3yx=j7"

    fun sign(
        params: String,
        urlPath: String,
        token: String,
        nowMillis: Long = currentTimeMillis(),
    ): String {
        val key = (KEY_PREFIX + timeBucket8(nowMillis) + token8(token) + path8(urlPath)).encodeToByteArray()
        return Blake3Keyed.hash16Hex(key, sortParams(params).encodeToByteArray())
    }

    fun sortParams(params: String): String {
        if (params.isEmpty()) return ""
        return params.split('&').sorted().joinToString("&")
    }

    fun path8(urlPath: String): String {
        val kept = StringBuilder()
        for (c in urlPath.lowercase()) {
            if (c in 'a'..'z' || c in '0'..'9') kept.append(c)
        }
        return kept.toString().padStart(8, '0').takeLast(8)
    }

    fun token8(token: String): String {
        val t = token.trim()
        if (t.length >= 8) {
            val start = (t.length - 8) / 2
            return t.substring(start, start + 8)
        }
        return t.padStart(8, '0').takeLast(8)
    }

    fun timeBucket8(nowMillis: Long): String = ((nowMillis / 30000) * 30).toString().padStart(8, '0').takeLast(8)
}
