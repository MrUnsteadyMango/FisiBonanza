package com.example.fisibonanza.data.repository

import com.example.fisibonanza.data.model.Transaction
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await
import java.util.Calendar
import java.util.Date

object TransactionRepository {
    private val db = FirebaseFirestore.getInstance()

    private fun getUserTransactionsCollection(uid: String) =
        db.collection("users").document(uid).collection("transactions")

    suspend fun addTransaction(
        uid: String,
        transaction: Transaction,
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        try {
            getUserTransactionsCollection(uid)
                .document(transaction.id)
                .set(transaction)
                .await()
            onSuccess()
        } catch (e: Exception) {
            onError(e.message ?: "Error al guardar transacción")
        }
    }

    suspend fun getAllTransactions(uid: String): List<Transaction> {
        return try {
            val snapshot = getUserTransactionsCollection(uid)
                .orderBy("date", Query.Direction.DESCENDING)
                .get()
                .await()
            snapshot.toObjects(Transaction::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getMonthlySummary(uid: String): Pair<Double, Double> {
        val calendar = Calendar.getInstance()
        val startOfMonth = calendar.apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val endOfMonth = calendar.apply {
            add(Calendar.MONTH, 1)
            add(Calendar.MILLISECOND, -1)
        }.timeInMillis

        return try {
            val snapshot = getUserTransactionsCollection(uid)
                .whereGreaterThanOrEqualTo("date", Date(startOfMonth))
                .whereLessThan("date", Date(endOfMonth))
                .get()
                .await()

            var income = 0.0
            var expense = 0.0

            snapshot.documents.forEach { doc ->
                val trans = doc.toObject(Transaction::class.java) ?: return@forEach
                if (trans.type == "income") income += trans.amount
                else expense += trans.amount
            }

            Pair(income, expense)
        } catch (e: Exception) {
            Pair(0.0, 0.0)
        }
    }

    suspend fun deleteTransaction(uid: String, transactionId: String) {
        try {
            getUserTransactionsCollection(uid)
                .document(transactionId)
                .delete()
                .await()
        } catch (e: Exception) {
            // Silencioso o log
        }
    }
}