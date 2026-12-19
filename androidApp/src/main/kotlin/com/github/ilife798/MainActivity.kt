package com.github.ilife798

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.github.ilife798.data.api.ApiConfig
import com.github.ilife798.data.api.OctSigner
import com.github.ilife798.update.onNotificationPermissionResult

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        ApplicationContext.instance = applicationContext
        ActivityHolder.current = this
        AppStorage.instance = PersistentStorage(applicationContext)
        DeviceTile.controller = AndroidDeviceTileController(applicationContext)
        ApiConfig.init(
            gateway = BuildConfig.API_GATEWAY,
            salt = BuildConfig.SIGN_SALT,
            clientId = BuildConfig.API_CID,
        )

        handleIntent(intent)

        runSignSelfTest()

        setContent {
            App()
        }
    }

    // 临时自检：用假验证码探一次登录，服务端回「短信验证码错误」说明签名已被接受，
    // 回「验签失败」或「请升级最新版应用」说明本地签名不对。结果直接以 Toast 显示。
    private fun runSignSelfTest() {
        Thread {
            val params = "authCode=000000&un=17306705423"
            val sign = OctSigner.sign(params, "/api/v1/acc/login", "")
            val dev = probeLogin(sign, "1,1")
            val pts = probeLogin(sign, "1,5")
            val lines =
                listOf(
                    "native=${OctSigner.available()} len=${sign?.length ?: -1}",
                    "sign=${sign?.take(12)}",
                    "1,1: $dev",
                    "1,5: $pts",
                )
            val text = lines.joinToString("\n")
            runOnUiThread { android.widget.Toast.makeText(this, text, android.widget.Toast.LENGTH_LONG).show() }
        }.start()
    }

    private fun probeLogin(sign: String?, appType: String): String {
        return try {
            val url = java.net.URL("${BuildConfig.API_GATEWAY}/acc/login?sign=${sign.orEmpty()}")
            val conn = url.openConnection() as java.net.HttpURLConnection
            conn.requestMethod = "POST"
            conn.doOutput = true
            conn.connectTimeout = 15000
            conn.readTimeout = 15000
            conn.setRequestProperty("Content-Type", "application/json")
            conn.setRequestProperty("User-Agent", "Android_ilife798_3.1.11")
            conn.setRequestProperty("VersionCode", "3.1.11")
            conn.setRequestProperty("ApplicationType", appType)
            conn.outputStream.use {
                it.write("""{"openCode":"","authCode":"000000","un":"17306705423"}""".toByteArray())
            }
            val body = conn.inputStream.bufferedReader().readText()
            val msg = Regex("\"msg\":\"([^\"]*)\"").find(body)?.groupValues?.get(1) ?: body.take(24)
            val code = Regex("\"code\":(-?\\d+)").find(body)?.groupValues?.get(1) ?: "?"
            "code=$code $msg"
        } catch (t: Throwable) {
            "错误 ${t.message?.take(20)}"
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        AppLifecycle.notifyResumed()
    }

    override fun onStop() {
        super.onStop()
        AppLifecycle.notifyStopped()
    }

    @Suppress("DEPRECATION", "OVERRIDE_DEPRECATION")
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray,
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        onNotificationPermissionResult(requestCode)
    }

    private fun handleIntent(intent: Intent?) {
        when (intent?.action) {
            IntentActions.ACTION_SCAN -> {
                AppRequests.scan.request()
            }

            IntentActions.ACTION_START_DEVICE -> {
                intent.getStringExtra(IntentActions.EXTRA_DEVICE_ID)?.let { AppRequests.startDevice.request(it) }
            }

            IntentActions.ACTION_RUN_TASKS -> {
                AppRequests.runTasks.request()
            }

            IntentActions.ACTION_SHOW_UPDATE -> {
                AppRequests.showUpdate.request()
            }

            IntentActions.ACTION_OPEN_HOME -> {
                AppRequests.openHome.request()
            }

            IntentActions.ACTION_STOP_DEVICE -> {
                intent.getStringExtra(IntentActions.EXTRA_DEVICE_ID)?.let { AppRequests.stopDevice.request(it) }
            }

            IntentActions.ACTION_OPEN_TASKS -> {
                AppRequests.openTasks.request()
            }

            IntentActions.ACTION_STOP_TASKS -> {
                AppRequests.stopTasks.request()
            }
        }
    }

    override fun onDestroy() {
        if (ActivityHolder.current === this) {
            ActivityHolder.current = null
        }
        super.onDestroy()
    }
}
