package com.github.ilife798.data.api

// ApplicationType：设备控制使用设备登录凭据，积分/钱包使用积分登录凭据。
// 3.1.10 起服务端已停止 "1,5"（小程序积分通道），统一收敛到 App 通道 "1,1"。
const val APP_TYPE_DEVICE = "1,1"
const val APP_TYPE_POINTS = "1,1"

object ApiConfig {
    var baseUrl: String = ""
    var signSalt: String = ""
    var cid: String = ""

    // 版本号必须与签名方式配对：自称 3.1.11 时服务端要求官方 native 库（liboct.so）的签名，
    // md5 签名会被判「验签失败」；自称 3.1.9 时服务端接受本项目的 md5 签名。
    const val VERSION_CODE: String = "3.1.9"
    const val USER_AGENT: String = "Android_ilife798_$VERSION_CODE"

    fun init(
        gateway: String,
        salt: String,
        clientId: String,
    ) {
        baseUrl = gateway
        signSalt = salt
        // 注意：cid 不得进入登录体，否则服务端会回「请升级最新版应用」，此处仅作配置留存。
        cid = clientId
    }
}
