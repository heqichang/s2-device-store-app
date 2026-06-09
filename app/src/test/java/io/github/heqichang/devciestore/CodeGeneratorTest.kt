package io.github.heqichang.devciestore

import io.github.heqichang.devciestore.util.CodeGenerator
import org.junit.Test
import org.junit.Assert.*

/**
 * CodeGenerator 单元测试
 */
class CodeGeneratorTest {

    @Test
    fun testDeviceCodeStartsWithTSG() {
        val code = CodeGenerator.generateDeviceCode()
        assertTrue("识别码应以 TSG 开头", code.startsWith("TSG"))
    }

    @Test
    fun testDeviceCodeLengthIs11() {
        val code = CodeGenerator.generateDeviceCode()
        assertEquals("识别码总长度应为 11 位", 11, code.length)
    }

    @Test
    fun testDeviceCodeRandomPartContainsOnlyUppercaseAndDigits() {
        val code = CodeGenerator.generateDeviceCode()
        val randomPart = code.substring(3)
        assertTrue("随机部分应只包含大写字母和数字", randomPart.matches(Regex("[A-Z0-9]+")))
    }

    @Test
    fun testDeviceCodesAreUnique() {
        val codes = mutableSetOf<String>()
        repeat(100) {
            val code = CodeGenerator.generateDeviceCode()
            assertTrue("生成的识别码不应重复", codes.add(code))
        }
        assertEquals("应生成 100 个不重复的识别码", 100, codes.size)
    }
}
