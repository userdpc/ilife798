package com.github.ilife798.data.api

import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.Serializable

private const val MISSION_EXEC_TYPE = 101
private const val REFUND_TYPE = 23
private const val EXCHANGE_TYPE = 1
private const val RECHARGE_CATA = 1
private const val RECHARGE_NOTE = "钱包充值"

// score-send 的 addScoreType：服务端靠它判断这笔积分来源，缺字段会被直接拒收
//   1 = 每日签到  2 = 视频任务（adId 1705776998）  4 = 其余广告/资讯类任务
private const val ADD_SCORE_TYPE_SIGN_IN = 1
private const val ADD_SCORE_TYPE_VIDEO = 2
private const val ADD_SCORE_TYPE_MISSION = 4
const val VIDEO_TASK_AD_ID = "1705776998"

@Serializable
data class SmsCodeRequest(
    val un: String,
    val authCode: String,
    val s: String,
)

@Serializable
data class LoginRequest(
    // 登录体只允许 {openCode, authCode, un} 三个字段。
    // cid 是广告渠道 ID，一旦出现在登录体里，服务端会在建会话阶段直接回「请升级最新版应用」。
    // 官方在 openCode 为空时直接不带该字段，签名参数串也据此拼接，因此这里同样省略。
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    val openCode: String = "",
    val authCode: String,
    val un: String,
)

@Serializable
data class SetUseScoreRequest(
    val useScore: Int,
)

@Serializable
data class MissionExecRequest(
    val adId: String,
    val type: Int = MISSION_EXEC_TYPE,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    val addScore: Int? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    val addScoreType: Int? = null,
) {
    companion object {
        // 小程序通道只要 {adId, type}，服务端按自己的任务配置算分；带 addScore 反而会被判「版本过低」
        fun minimal(adId: String): MissionExecRequest = MissionExecRequest(adId)

        fun forChannel(
            adId: String,
            score: Int,
        ): MissionExecRequest =
            if (score > 0) {
                MissionExecRequest(
                    adId = adId,
                    addScore = score,
                    addScoreType = if (adId == VIDEO_TASK_AD_ID) ADD_SCORE_TYPE_VIDEO else ADD_SCORE_TYPE_MISSION,
                )
            } else {
                MissionExecRequest(adId)
            }
    }
}

// 签到请求体：字段名与官方一致为全小写 weekday，写错服务端会静默忽略（表现为「成功但不加分」）
@Serializable
data class SignInRequest(
    val weekday: Int,
    val adId: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    val addScore: Int? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    val addScoreType: Int? = null,
) {
    companion object {
        fun forChannel(
            weekday: Int,
            adId: String,
            score: Int,
        ): SignInRequest =
            if (score > 0) {
                SignInRequest(weekday = weekday, adId = adId, addScore = score, addScoreType = ADD_SCORE_TYPE_SIGN_IN)
            } else {
                SignInRequest(weekday = weekday, adId = adId)
            }
    }
}

@Serializable
data class RefundWalletRequest(
    val eid: String,
    val type: Int = REFUND_TYPE,
)

@Serializable
data class ExchangeScoreRequest(
    val ep: EndpointRef,
    val score: Int,
    val type: Int = EXCHANGE_TYPE,
)

@Serializable
data class EndpointRef(
    val id: String,
)

@Serializable
data class ProductRef(
    val id: String,
    val count: Int,
)

@Serializable
data class CreateRechargeOrderRequest(
    val cata: Int = RECHARGE_CATA,
    val contact: EndpointRef,
    val ep: EndpointRef,
    val note: String = RECHARGE_NOTE,
    val owner: EndpointRef,
    val prds: List<ProductRef>,
)
