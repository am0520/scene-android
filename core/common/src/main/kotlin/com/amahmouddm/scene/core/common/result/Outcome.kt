package com.amahmouddm.scene.core.common.result

sealed interface Outcome<out T, out E> {
    data class Success<T>(val data: T) : Outcome<T, Nothing>

    data class Failure<E>(val error: E) : Outcome<Nothing, E>
}
