package com.amahmouddm.scene.core.common.result

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertSame

class OutcomeMapSuccessTest {

    @Test
    fun `transforms success data`() {
        // Arrange
        val outcome: Outcome<Int, String> = Outcome.Success(2)

        // Act
        val result = outcome.mapSuccess { value ->
            value * 3
        }

        // Assert
        assertEquals(
            expected = Outcome.Success(6),
            actual = result,
        )
    }

    @Test
    fun `returns failure unchanged`() {
        // Arrange
        val failure: Outcome<Int, String> = Outcome.Failure("Network error")

        // Act
        val result = failure.mapSuccess { value ->
            value * 3
        }

        // Assert
        assertSame(
            expected = failure,
            actual = result,
        )
    }

    @Test
    fun `does not invoke transform for failure`() {
        // Arrange
        val failure: Outcome<Int, String> = Outcome.Failure("Network error")

        var transformInvoked = false

        // Act
        failure.mapSuccess { value ->
            transformInvoked = true
            value * 3
        }

        // Assert
        assertFalse(transformInvoked)
    }
}
