package com.github.ilife798.data.api

import com.github.ilife798.util.currentTimeMillis
import com.github.ilife798.util.md5

object Signer {
    /**
     * 登录签名：md5("authCode={验证码}&un={手机号}{盐}")，作为 acc/login 的 sign 查询参数。
     */
    fun login(
        phone: String,
        code: String,
    ): String = md5("authCode=$code&un=$phone${ApiConfig.signSalt}")

    fun sign(
        adId: String,
        token: String,
        uid: String,
    ): String {
        // 官方 OctUtil 的时间桶是 30 秒粒度：30 * (now / 30000)
        val timeBucket = 30 * (currentTimeMillis() / 30000)
        val tokenTail = if (token.length >= 8) token.substring(token.length - 8) else token
        val uidTail = if (uid.length >= 8) uid.substring(uid.length - 8) else uid
        val raw = "$adId${timeBucket}${tokenTail}${uidTail}${ApiConfig.signSalt}"
        return md5(raw)
    }
}
