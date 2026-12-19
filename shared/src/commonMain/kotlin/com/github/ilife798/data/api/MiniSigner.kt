package com.github.ilife798.data.api

import com.github.ilife798.util.currentTimeMillis
import com.github.ilife798.util.md5

/**
 * 积分通道（ApplicationType 1,5，即支付宝小程序 2.0.x）的签名，与 App 通道的 BLAKE3 方案不同：
 *
 *   sign = md5(params + 桶原始十进制 + token 末 8 位 + uid 末 8 位 + MINI_SALT)   // 32 位小写
 *
 * 与 App 通道的三处差异（均已实测确认）：
 * 1. 盐不同：小程序用 MINI_SIGN_SALT，App 用 SIGN_SALT；
 * 2. token/uid 取「末 8 位」，App 通道的 BLAKE3 方案取「中间 8 位」；
 * 3. 领取链接不带 `&s=1`，请求体只有 {adId, type}，不带 addScore/addScoreType。
 */
object MiniSigner {
    private const val MINI_SALT = "K9xP2QnR5T8wY3fA7cE1gJ4mL6oU0sZ"

    /** 小程序登录：msg = "authCode={验证码}&un={手机号}" + MINI_SALT。 */
    fun login(
        phone: String,
        code: String,
    ): String = md5("authCode=$code&un=$phone$MINI_SALT")

    /** 小程序领取积分：msg = adId + 桶 + token 末 8 位 + uid 末 8 位 + MINI_SALT。 */
    fun sign(
        adId: String,
        token: String,
        uid: String,
        nowMillis: Long = currentTimeMillis(),
    ): String {
        val bucket = (nowMillis / 30000 * 30).toString()
        return md5(adId + bucket + tail8(token) + tail8(uid) + MINI_SALT)
    }

    private fun tail8(value: String): String = if (value.length >= 8) value.takeLast(8) else value
}
