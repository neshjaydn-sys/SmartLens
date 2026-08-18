package com.smartlens.domain.models

sealed interface AuthResult<out T> {
    data class Success<T>(val data: T) : AuthResult<T>
    data class Error(val message: String) : AuthResult<Nothing>
    data object Loading : AuthResult<Nothing>
}
