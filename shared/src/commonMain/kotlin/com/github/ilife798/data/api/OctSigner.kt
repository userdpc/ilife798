package com.github.ilife798.data.api

// 官方 native 签名的平台封装：Android 侧调用 liboct.so，其余平台不可用（返回 null，调用方回退 md5）。
// 参数约定与官方 OctUtil.d 一致：
//   params  = 参与签名的参数串（形如 "a=1&b=2"，内部会排序后拼接）
//   token   = 当前会话 token（未登录时传空串）
//   urlPath = 接口路径（形如 "/api/v1/acc/login"，内部取小写去符号后的末 8 位）
expect object OctSigner {
    fun available(): Boolean

    fun sign(
        params: String,
        urlPath: String,
        token: String,
    ): String?
}
