package com.github.jactor.rises.shared.security

import assertk.assertThat
import assertk.assertions.isEqualTo
import com.github.jactor.rises.shared.UuidV7
import org.junit.jupiter.api.Test

class JwtTokenTest {
    @Test
    fun `creates a bearer authorization header from the token value`() {
        val jwtToken = JwtToken(id = UuidV7.generate(), tokenValue = "signed-token")

        assertThat(jwtToken.createBearerToken()).isEqualTo("Bearer signed-token")
    }
}
