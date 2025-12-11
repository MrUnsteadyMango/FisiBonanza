package com.example.fisibonanza.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

object AuthRepository {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()

    suspend fun registerWithEmail(
        email: String,
        password: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val uid = result.user?.uid ?: throw Exception("UID nulo")

            // Crear documento vacío del usuario (para transacciones futuras)
            db.collection("users").document(uid)
                .set(mapOf("createdAt" to System.currentTimeMillis()))
                .await()

            onSuccess()
        } catch (e: Exception) {
            onError(e.message ?: "Error al registrar")
        }
    }

    suspend fun loginWithEmail(
        email: String,
        password: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        try {
            auth.signInWithEmailAndPassword(email, password).await()
            onSuccess()
        } catch (e: Exception) {
            onError(e.message ?: "Error al iniciar sesión")
        }
    }

    fun signOut() {
        auth.signOut()
    }

    fun isUserAuthenticated(): Boolean = auth.currentUser != null

    fun getCurrentUserId(): String? = auth.currentUser?.uid
}