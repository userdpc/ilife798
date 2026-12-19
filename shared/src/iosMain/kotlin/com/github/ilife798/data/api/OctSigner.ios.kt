package com.github.ilife798.data.api

// 官方签名依赖 native 库，iOS 侧不提供，调用方回退 md5 签名。
actual object OctSigner {
    actual fun available(): Boolean = false

    actual fun sign(
        params: String,
        urlPath: String,
        token: String,
    ): String? = null
}
