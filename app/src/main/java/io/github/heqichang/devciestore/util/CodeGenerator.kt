package io.github.heqichang.devciestore.util

import kotlin.random.Random

/**
 * 识别码生成工具类
 * 用于生成设备识别码等唯一标识码
 */
object CodeGenerator {

    /**
     * 识别码前缀
     */
    private const val PREFIX = "TSG"

    /**
     * 随机部分长度
     */
    private const val RANDOM_LENGTH = 8

    /**
     * 允许的字符集合：大写字母 A-Z 和数字 0-9
     */
    private val ALLOWED_CHARS = ('A'..'Z') + ('0'..'9')

    /**
     * 生成设备识别码
     * 格式为：前缀 "TSG" + 8位随机字母数字
     * 总长度为 11 位
     *
     * @return 生成的设备识别码字符串
     */
    fun generateDeviceCode(): String {
        val randomPart = StringBuilder(RANDOM_LENGTH)
        repeat(RANDOM_LENGTH) {
            randomPart.append(ALLOWED_CHARS[Random.nextInt(ALLOWED_CHARS.size)])
        }
        return PREFIX + randomPart.toString()
    }
}
