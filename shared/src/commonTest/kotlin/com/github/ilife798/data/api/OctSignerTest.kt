package com.github.ilife798.data.api

import kotlin.test.Test
import kotlin.test.assertEquals

class OctSignerTest {
    private fun hexBytes(s: String) = s.chunked(2).map { it.toInt(16).toByte() }.toByteArray()

    @Test
    fun blake3KeyedMatchesOfficialVectors() {
        // 向量取自官方 liboct.so 的实际输出
        val key = hexBytes("59733379783d6a37303030303030303130303030303030306163636c6f67696e")
        assertEquals(
            "de4f3a6d214ff973a27f2df4b4f23878",
            Blake3Keyed.hash16Hex(key, "authCode=000000&un=17306705423".encodeToByteArray()),
        )
        assertEquals(
            "a7f91ced0533c12cd59706f2dc38c2a8",
            Blake3Keyed.hash16Hex(ByteArray(32), ByteArray(0)),
        )
        assertEquals(
            "815f9b1b43fb1fadb3dada5fec54bdfc",
            Blake3Keyed.hash16Hex(ByteArray(32) { it.toByte() }, ByteArray(200) { it.toByte() }),
        )
    }

    @Test
    fun normalizers() {
        assertEquals("acclogin", OctSigner.path8("/api/v1/acc/login"))
        assertEquals("coresend", OctSigner.path8("/api/v1/acc/score/score-send"))
        assertEquals("devstart", OctSigner.path8("/api/v1/dev/start"))
        assertEquals("00000000", OctSigner.token8(""))
        assertEquals("73067054", OctSigner.token8("17306705423"))
        assertEquals("6789abcd", OctSigner.token8("abcdef0123456789abcdef0123456789"))
        assertEquals("authCode=456&un=123", OctSigner.sortParams("un=123&authCode=456"))
    }

    @Test
    fun loginSignMatchesOfficialNative() {
        // 官方 native 对 KEY=Ys3yx=j7 + 99999980 + 73067054 + acclogin 的实测输出
        assertEquals(
            "55731d3b75419c32829c2c42d2c7fd82",
            OctSigner.sign(
                "authCode=000000&un=17306705423",
                "/api/v1/acc/login",
                token = null,
                uid = null,
                fallbackToken = "17306705423",
                nowMillis = 1700000000000L,
            ),
        )
    }

    @Test
    fun loggedInSignAppendsBucketAndTails() {
        assertEquals(
            "e1711bc9ed2e5a36bf1d7a27ac38f777",
            OctSigner.sign(
                "1705776998",
                "/api/v1/acc/score/score-send",
                token = "abcdef0123456789abcdef0123456789",
                uid = "157907be4400b000",
                nowMillis = 1700000000000L,
            ),
        )
    }
}
