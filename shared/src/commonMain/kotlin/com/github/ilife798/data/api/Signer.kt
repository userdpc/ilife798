package com.github.ilife798.data.api

object Signer {
    // 官方登录接口的签名路径，签名内部会取该路径小写去符号后的末 8 位
    private const val LOGIN_PATH = "/api/v1/acc/login"
    private const val SCORE_SEND_PATH = "/api/v1/acc/score/score-send"

    /** 登录签名：参数串为 "authCode={验证码}&un={手机号}"，未登录时 token 为空。 */
    fun login(
        phone: String,
        code: String,
    ): String = OctSigner.sign("authCode=$code&un=$phone", LOGIN_PATH, "")

    /** 积分领取签名：参数串只含 adId，token 参与密钥构成。 */
    fun sign(
        adId: String,
        token: String,
        @Suppress("UNUSED_PARAMETER") uid: String,
    ): String = OctSigner.sign(adId, SCORE_SEND_PATH, token)
}
