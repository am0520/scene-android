package com.amahmouddm.scene.core.common.result

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertSame
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest

class SafeCallTest {

    @Test
    fun `returns success when call succeeds`() = runTest {
        // Arrange
        val expected = "Hello"

        // Act
        val result = safeCall(
            mapError = { "" },
        ) {
            expected
        }

        // Assert
        assertEquals(
            expected = Outcome.Success(expected),
            actual = result,
        )
    }

    @Test
    fun `returns failure when call throws exception`() = runTest {
        // Arrange
        val exception = IllegalStateException()

        // Act
        val result = safeCall<String, String>(
            mapError = { "" },
        ) {
            throw exception
        }

        // Assert
        assertIs<Outcome.Failure<String>>(
            value = result,
        )
    }

    @Test
    fun `a cancellation exception propagates unchanged`() = runTest {
        // Arrange
        val exception = CancellationException()

        // Act
        val result = assertFailsWith<CancellationException> {
            safeCall<String, String>(
                mapError = { "" },
            ) {
                throw exception
            }
        }

        // Assert
        assertSame(
            expected = exception,
            actual = result,
        )
    }
}
