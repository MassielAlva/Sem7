package com.example.sem7

import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

class ItemViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    private val itemsCollection: CollectionReference = db.collection("items")

    val items = mutableStateListOf<Item>()
    
    private val _messageFlow = MutableSharedFlow<String>()
    val messageFlow = _messageFlow.asSharedFlow()

    init {
        listenToItems()
    }

    private fun listenToItems() {
        itemsCollection.addSnapshotListener { snapshot, e ->
            if (e != null) {
                Log.e("FIRESTORE_DEBUG", "Error: ${e.code} - ${e.message}")
                if (e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                    viewModelScope.launch {
                        _messageFlow.emit("Error: Revisa las REGLAS en la consola de Firebase")
                    }
                }
                return@addSnapshotListener
            }
            if (snapshot != null) {
                val list = snapshot.toObjects(Item::class.java)
                items.clear()
                items.addAll(list)
            }
        }
    }

    fun addItem(name: String, description: String) {
        val item = hashMapOf(
            "name" to name,
            "description" to description
        )
        
        itemsCollection.add(item)
            .addOnSuccessListener {
                viewModelScope.launch { _messageFlow.emit("¡Guardado correctamente!") }
            }
            .addOnFailureListener { e ->
                Log.e("FIRESTORE_DEBUG", "Fallo: ${e.message}")
                viewModelScope.launch {
                    _messageFlow.emit("Error de permisos: Verifica las Reglas en la consola")
                }
            }
    }
}