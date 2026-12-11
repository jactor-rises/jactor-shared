package com.github.jactor.rises.shared.security

import assertk.assertThat
import assertk.assertions.isEqualTo
import org.junit.jupiter.api.Test
import java.util.UUID

class JwtTokenTest {
    @Test
    fun `creates a bearer authorization header from the token value`() {
        val jwtToken = JwtToken(id = UuidV7.generate(), tokenValue = "signed-token")

        assertThat(jwtToken.createBearerToken()).isEqualTo("Bearer signed-token")
    }
}
