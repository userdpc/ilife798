package com.github.ilife798.data.api

import com.github.ilife798.util.currentTimeMillis

/**
 * 官方 OctUtil 签名算法的纯 Kotlin 复刻（对照 3.1.11 官方 dex 的 OctUtil.d 逐行还原）：
 *
 *   key  = "Ys3yx=j7" + 桶8 + token8 + 路径8      （固定 32 字节）
 *   sign = hex( BLAKE3-keyed(key, msg) [0..15] )
 *
 * 其中：
 *   桶8    = 30 * (毫秒 / 30000) 的十进制串，左补 0 到 8 位后取末 8 位
 *   token8 = 有效 token 空白时取 fallbackToken；长度 ≥ 8 取中间 8 位，否则左补 0 到 8 位
 *   路径8  = 路径小写去非 [a-z0-9] 后左补 0 到 8 位，取末 8 位
 *
 * msg 分两种（官方 d() 的 if 分支）：
 *   fallbackToken 非空（登录）      → msg = 参数串排序后拼接
 *   fallbackToken 为空（已登录请求）→ msg = 参数串排序后拼接 + 桶原始十进制 + token 末 8 位 + uid 末 8 位
 *
 * 登录时官方把手机号当作 fallbackToken 传进去，所以密钥里的 token8 是手机号中间 8 位，
 * 而不是空串补零——这正是早期「验签失败」的原因。
 */
object OctSigner {
    private const val KEY_PREFIX = "Ys3yx=j7"

    fun sign(
        params: String,
        urlPath: String,
        token: String? = null,
        uid: String? = null,
        fallbackToken: String? = null,
        nowMillis: Long = currentTimeMillis(),
    ): String {
        val bucket = bucketRaw(nowMillis)
        val effectiveToken = if (token.isNullOrBlank()) fallbackToken.orEmpty() else token
        val msg =
            if (fallbackToken.isNullOrBlank()) {
                sortParams(params) + bucket + tokenTail(token) + tokenTail(uid)
            } else {
                sortParams(params)
            }
        val key = (KEY_PREFIX + bucket8(bucket) + token8(effectiveToken) + path8(urlPath)).encodeToByteArray()
        return Blake3Keyed.hash16Hex(key, msg.encodeToByteArray())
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

    private fun tokenTail(token: String?): String = token?.takeLast(8).orEmpty()

    private fun bucketRaw(nowMillis: Long): String = ((nowMillis / 30000) * 30).toString()

    private fun bucket8(bucket: String): String = bucket.padStart(8, '0').takeLast(8)
}
