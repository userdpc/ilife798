package com.github.ilife798.data.api

import com.github.ilife798.util.currentTimeMillis
import com.github.ilife798.util.md5

object Signer {
    // 官方登录接口的签名路径，native 签名内部会取该路径小写去符号后的末 8 位
    private const val LOGIN_PATH = "/api/v1/acc/login"
    private const val SCORE_SEND_PATH = "/api/v1/acc/score/score-send"

    /**
     * 登录签名：官方 3.1.10 起使用 native 签名，参数串为 "authCode={验证码}&un={手机号}"。
     * native 库不可用（iOS / 非 arm 架构）时回退到旧版 md5 公式。
     */
    fun login(
        phone: String,
        code: String,
    ): String {
        val params = "authCode=$code&un=$phone"
        return OctSigner.sign(params, LOGIN_PATH, "") ?: md5("$params${ApiConfig.signSalt}")
    }

    fun sign(
        adId: String,
        token: String,
        uid: String,
    ): String {
        // 官方积分领取接口只把 adId 放进签名参数串，token 与路径由 native 侧参与计算
        OctSigner.sign(adId, SCORE_SEND_PATH, token)?.let { return it }
        // 官方 OctUtil 的时间桶是 30 秒粒度：30 * (now / 30000)
        val timeBucket = 30 * (currentTimeMillis() / 30000)
        val tokenTail = if (token.length >= 8) token.substring(token.length - 8) else token
        val uidTail = if (uid.length >= 8) uid.substring(uid.length - 8) else uid
        val raw = "$adId${timeBucket}${tokenTail}${uidTail}${ApiConfig.signSalt}"
        return md5(raw)
    }
}
