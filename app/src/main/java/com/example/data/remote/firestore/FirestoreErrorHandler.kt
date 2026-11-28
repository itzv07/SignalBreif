package com.example.data.remote.firestore

import android.util.Log

enum class OperationType {
    CREATE, READ, UPDATE, DELETE, LIST
}

fun handleFirestoreError(exception: Exception, operation: OperationType, path: String) {
    Log.e(
        "FirestoreError",
        "Firestore operation failed [${operation.name}] at path '$path': ${exception.message}",
        exception
    )
}
