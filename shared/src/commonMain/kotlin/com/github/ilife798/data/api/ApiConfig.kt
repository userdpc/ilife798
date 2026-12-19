package com.github.ilife798.data.api

import com.github.ilife798.data.model.Account

// ApplicationType：设备控制走 App 通道 "1,1"，积分/钱包走小程序积分通道 "1,5"。
// 两个通道各自独立登录、各自持有 token，互不顶号。
const val APP_TYPE_DEVICE = "1,1"
const val APP_TYPE_POINTS = "1,5"

// 按 token 判定它属于哪个通道：与 appToken（1,1）相同走设备通道，否则走积分通道。
// 签名用的 uid 必须与 token 同通道，否则服务端算不出同一把 key，会返回「验签失败」。
fun Account.appTypeOf(token: String): String = if (appToken.isNotEmpty() && token == appToken) APP_TYPE_DEVICE else APP_TYPE_POINTS

fun Account.uidOf(token: String): String = if (appToken.isNotEmpty() && token == appToken) uid else pointsUid.ifEmpty { uid }

object ApiConfig {
    var baseUrl: String = ""
    var signSalt: String = ""
    var cid: String = ""

    // 版本号必须与签名方式配对：3.1.10 起服务端改用 BLAKE3-keyed 签名，
    // 且 30 积分视频等任务要求客户端版本不低于 3.1.10，因此对齐官方最新版 3.1.11。
    const val VERSION_CODE: String = "3.1.11"
    const val USER_AGENT: String = "Android_ilife798_$VERSION_CODE"

    // 积分通道（1,5）对应的是支付宝小程序，服务端认的版本号是 2.0.x；
    // 用 3.x 打 1,5 会被判成「版本过低」。与官方客户端保持一致。
    const val VERSION_CODE_POINTS: String = "2.0.178"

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
