package com.github.ilife798.data.api

object Signer {
    private const val LOGIN_PATH = "/api/v1/acc/login"
    private const val SCORE_SEND_PATH = "/api/v1/acc/score/score-send"
    private const val DEV_START_PATH = "/api/v1/dev/start"
    private const val DEV_END_PATH = "/api/v1/dev/end"
    private const val HEX = "0123456789ABCDEF"

    /**
     * 登录签名：官方把手机号当作 fallbackToken 传给 OctUtil，
     * 未登录时密钥里的 token8 = 手机号中间 8 位，参数串为 "authCode={验证码}&un={手机号}"。
     */
    fun login(
        phone: String,
        code: String,
        mini: Boolean = false,
    ): String {
        if (mini) return MiniSigner.login(phone, code)
        return OctSigner.sign(
            params = "authCode=$code&un=$phone",
            urlPath = LOGIN_PATH,
            token = null,
            uid = null,
            fallbackToken = phone,
        )
    }

    /** App 通道领取签名：msg = adId + 桶 + token 末 8 位 + uid 末 8 位。 */
    fun sign(
        adId: String,
        token: String,
        uid: String,
    ): String = OctSigner.sign(adId, SCORE_SEND_PATH, token, uid)

    /** 积分通道（小程序）领取签名：md5 + MINI_SALT，走 [MiniSigner]。 */
    fun miniSign(
        adId: String,
        token: String,
        uid: String,
    ): String = MiniSigner.sign(adId, token, uid)

    /** 设备启动签名：参数串与官方一致，args 为空时不带该字段。 */
    fun devStart(
        did: String,
        ptype: Int,
        args: String,
        token: String,
        uid: String,
    ): String {
        val params =
            if (args.isEmpty()) {
                "did=$did&upgrade=true&ptype=$ptype&rcp=false&cnt=1"
            } else {
                "did=$did&upgrade=true&ptype=$ptype&args=${encodeArg(args)}&rcp=false&cnt=1"
            }
        return OctSigner.sign(params, DEV_START_PATH, token, uid)
    }

    /** 设备停止签名。 */
    fun devEnd(
        did: String,
        token: String,
        uid: String,
    ): String = OctSigner.sign("did=$did&rcp=false", DEV_END_PATH, token, uid)

    /** 官方用 URLEncoder.encode，空格是 %20 而不是 +。 */
    private fun encodeArg(value: String): String =
        buildString {
            for (byte in value.encodeToByteArray()) {
                val c = byte.toInt() and 0xFF
                val ch = c.toChar()
                val keep =
                    ch in 'a'..'z' || ch in 'A'..'Z' || ch in '0'..'9' ||
                        ch == '-' || ch == '_' || ch == '.' || ch == '*'
                if (keep) {
                    append(ch)
                } else {
                    append('%').append(HEX[c shr 4]).append(HEX[c and 0x0F])
                }
            }
        }
}
