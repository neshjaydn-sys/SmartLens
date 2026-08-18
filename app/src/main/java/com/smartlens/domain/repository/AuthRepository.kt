package com.smartlens.domain.repository

import com.smartlens.domain.models.AuthResult
import com.smartlens.domain.models.AuthState
import com.smartlens.domain.models.User
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val authState: Flow<AuthState>
    
    fun getCurrentUser(): Flow<User?>
    
    suspend fun signIn(email: String, password: String): AuthResult<User>
    
    suspend fun signUp(name: String, email: String, password: String): AuthResult<User>
    
    suspend fun signInWithGoogle(idToken: String): AuthResult<User>
    
    suspend fun sendPasswordResetEmail(email: String): AuthResult<Unit>
    
    suspend fun signOut()
}
