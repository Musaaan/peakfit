package com.musaan0129.peakfit.ui.features.listadventure

import androidx.lifecycle.ViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.firestore
import com.musaan0129.peakfit.data.model.Adventure
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class ListAdventureViewModel : ViewModel() {
    private val _activities = MutableStateFlow<List<Adventure>>(emptyList())
    val activities = _activities.asStateFlow()

    init {
        fetchUserActivities()
    }

    private fun fetchUserActivities() {
        val userId = Firebase.auth.currentUser?.uid ?: return
        Firebase.firestore.collection("users").document(userId).collection("activities")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, _ ->
                val list = snapshot?.mapNotNull { it.toObject(Adventure::class.java) } ?: emptyList()
                _activities.value = list
            }
    }
}