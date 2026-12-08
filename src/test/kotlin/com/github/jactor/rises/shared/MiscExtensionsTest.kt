package com.github.jactor.rises.shared

import assertk.assertThat
import assertk.assertions.isEqualTo
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.fail

class MiscExtensionsTest {
    private val suspendedNullableValue: suspend () -> String? = { fail { "should not run" } }
    private val suspendedValue: suspend () -> String = { "suspended value" }
    private val nullValue: Any? = null

    @Test
    suspend fun `should run when not null`() {
        functionNullableValue().whenNotNull { fail { "should not run" } }
        functionWithNull().whenNotNull { assertThat(it).isEqualTo("function") }
        nullValue.doWhenNotNull { suspendedNullableValue.invoke() }
        "test not null".doWhenNotNull { assertThat(suspendedValue.invoke()).isEqualTo("suspended value") }
    }

    @Test
    fun `should run when true`() {
        false.whenTrue { fail { "should not run" } }
        true.whenTrue { } ?: fail { "should not be null" }
    }

    @Test
    fun `should run when false`() {
        true.whenFalse { fail { "should not run" } }
        false.whenFalse { } ?: fail { "should not be null" }
    }

    private fun functionWithNull(): String = "function"
    private fun functionNullableValue(): String? = null
}
