package com.github.ilife798.data.api

/**
 * BLAKE3 keyed hash 的纯 Kotlin 实现（覆盖官方签名用到的单 chunk 场景，消息 ≤ 1024 字节）。
 *
 * 官方 3.1.10+ 签名算法为：sign = hex(BLAKE3-keyed(key, msg)[0..15])。
 */
object Blake3Keyed {
    private const val CHUNK_START = 1
    private const val CHUNK_END = 2
    private const val ROOT = 8
    private const val KEYED_HASH = 16
    private const val BLOCK_LEN = 64
    private const val CHUNK_LEN = 1024

    private val IV =
        intArrayOf(
            0x6A09E667,
            0xBB67AE85.toInt(),
            0x3C6EF372,
            0xA54FF53A.toInt(),
            0x510E527F,
            0x9B05688C.toInt(),
            0x1F83D9AB,
            0x5BE0CD19,
        )

    private val PERM = intArrayOf(2, 6, 3, 10, 7, 0, 4, 13, 1, 11, 12, 5, 9, 14, 15, 8)

    private fun rotr(
        x: Int,
        n: Int,
    ): Int = (x ushr n) or (x shl (32 - n))

    private fun g(
        s: IntArray,
        a: Int,
        b: Int,
        c: Int,
        d: Int,
        mx: Int,
        my: Int,
    ) {
        s[a] = s[a] + s[b] + mx
        s[d] = rotr(s[d] xor s[a], 16)
        s[c] = s[c] + s[d]
        s[b] = rotr(s[b] xor s[c], 12)
        s[a] = s[a] + s[b] + my
        s[d] = rotr(s[d] xor s[a], 8)
        s[c] = s[c] + s[d]
        s[b] = rotr(s[b] xor s[c], 7)
    }

    private fun round(
        s: IntArray,
        m: IntArray,
    ) {
        g(s, 0, 4, 8, 12, m[0], m[1])
        g(s, 1, 5, 9, 13, m[2], m[3])
        g(s, 2, 6, 10, 14, m[4], m[5])
        g(s, 3, 7, 11, 15, m[6], m[7])
        g(s, 0, 5, 10, 15, m[8], m[9])
        g(s, 1, 6, 11, 12, m[10], m[11])
        g(s, 2, 7, 8, 13, m[12], m[13])
        g(s, 3, 4, 9, 14, m[14], m[15])
    }

    private fun compress(
        cv: IntArray,
        block: IntArray,
        counter: Long,
        blockLen: Int,
        flags: Int,
    ): IntArray {
        val s = IntArray(16)
        for (i in 0 until 8) s[i] = cv[i]
        s[8] = IV[0]
        s[9] = IV[1]
        s[10] = IV[2]
        s[11] = IV[3]
        s[12] = (counter and 0xFFFFFFFFL).toInt()
        s[13] = ((counter ushr 32) and 0xFFFFFFFFL).toInt()
        s[14] = blockLen
        s[15] = flags
        var m = block.copyOf()
        for (r in 0 until 7) {
            round(s, m)
            if (r < 6) {
                val next = IntArray(16)
                for (i in 0 until 16) next[i] = m[PERM[i]]
                m = next
            }
        }
        val out = IntArray(16)
        for (i in 0 until 8) {
            out[i] = s[i] xor s[i + 8]
            out[i + 8] = s[i + 8] xor cv[i]
        }
        return out
    }

    private fun wordsLE(
        b: ByteArray,
        off: Int,
        len: Int,
    ): IntArray {
        val w = IntArray(16)
        for (i in 0 until len) {
            val v = b[off + i].toInt() and 0xFF
            w[i ushr 2] = w[i ushr 2] or (v shl ((i and 3) * 8))
        }
        return w
    }

    fun keyWords(key: ByteArray): IntArray {
        require(key.size == 32) { "key must be 32 bytes" }
        val w = IntArray(8)
        for (i in 0 until 8) {
            w[i] =
                (key[i * 4].toInt() and 0xFF) or
                ((key[i * 4 + 1].toInt() and 0xFF) shl 8) or
                ((key[i * 4 + 2].toInt() and 0xFF) shl 16) or
                ((key[i * 4 + 3].toInt() and 0xFF) shl 24)
        }
        return w
    }

    /** 返回 32 字节摘要 */
    fun hash(
        key: ByteArray,
        msg: ByteArray,
    ): ByteArray {
        require(msg.size <= CHUNK_LEN) { "message too long for single chunk" }
        var cv = keyWords(key)
        val blocks = if (msg.isEmpty()) 1 else (msg.size + BLOCK_LEN - 1) / BLOCK_LEN
        var off = 0
        for (i in 0 until blocks) {
            val len = minOf(BLOCK_LEN, msg.size - off)
            val block = wordsLE(msg, off, len)
            var flags = KEYED_HASH
            if (i == 0) flags = flags or CHUNK_START
            val last = i == blocks - 1
            if (last) flags = flags or CHUNK_END or ROOT
            val out = compress(cv, block, 0L, len, flags)
            if (last) {
                val res = ByteArray(32)
                for (j in 0 until 8) {
                    val w = out[j]
                    res[j * 4] = (w and 0xFF).toByte()
                    res[j * 4 + 1] = ((w ushr 8) and 0xFF).toByte()
                    res[j * 4 + 2] = ((w ushr 16) and 0xFF).toByte()
                    res[j * 4 + 3] = ((w ushr 24) and 0xFF).toByte()
                }
                return res
            }
            cv = out.copyOfRange(0, 8)
            off += BLOCK_LEN
        }
        error("unreachable")
    }

    /** 返回前 16 字节的小写十六进制（32 字符），即官方签名长度 */
    fun hash16Hex(
        key: ByteArray,
        msg: ByteArray,
    ): String {
        val h = hash(key, msg)
        val digits = "0123456789abcdef"
        val sb = StringBuilder(32)
        for (i in 0 until 16) {
            val v = h[i].toInt() and 0xFF
            sb.append(digits[v ushr 4]).append(digits[v and 0xF])
        }
        return sb.toString()
    }
}
