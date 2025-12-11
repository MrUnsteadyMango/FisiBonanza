package com.example.fisibonanza.data.model

import com.google.firebase.firestore.ServerTimestamp
import java.util.Date
import java.util.UUID

data class Transaction(
    val id: String = UUID.randomUUID().toString(),  // ID único para el documento
    val amount: Double = 0.0,                       // Monto (positivo siempre)
    val type: String = "expense",                   // "income" o "expense"
    val description: String = "",                   // Descripción opcional
    val category: String = "General",               // Categoría (podés expandir después)
    @ServerTimestamp
    val date: Date? = null                          // Fecha automática del servidor
)