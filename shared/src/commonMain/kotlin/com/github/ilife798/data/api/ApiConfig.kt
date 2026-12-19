package com.github.ilife798.data.api

// ApplicationType：设备控制使用设备登录凭据，积分/钱包使用积分登录凭据。
// 3.1.10 起服务端已停止 "1,5"（小程序积分通道），统一收敛到 App 通道 "1,1"，
// 否则部分接口直接返回「请升级到最新版本」。
const val APP_TYPE_DEVICE = "1,1"
const val APP_TYPE_POINTS = "1,1"

object ApiConfig {
    var baseUrl: String = ""
    var signSalt: String = ""
    var cid: String = ""
    const val USER_AGENT: String = "Android_ilife798_3.1.11"

    // 官方 3.1.11 只发两个版本头：user-agent 带版本名，VersionCode 也是版本名字符串（不是 31011 这种数字）
    const val VERSION_CODE: String = "3.1.11"

    fun init(
        gateway: String,
        salt: String,
        clientId: String,
    ) {
        baseUrl = gateway
        signSalt = salt
        // 客户端标识 cid 的格式就是 "Android_ilife798_<版本名>"，与 user-agent 完全一致；
        // 沿用注入的旧值（…_3.1.9）会被服务端当成旧客户端，直接回「请升级到最新版本」。
        cid = if (clientId.startsWith("Android_ilife798_3.1.11")) clientId else USER_AGENT
    }
}
