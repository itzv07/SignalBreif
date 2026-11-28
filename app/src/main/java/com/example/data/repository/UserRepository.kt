package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.R
import com.example.data.remote.firestore.OperationType
import com.example.data.remote.firestore.handleFirestoreError
import com.example.domain.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class UserRepository(private val context: Context) {

    private val auth: FirebaseAuth = Firebase.auth
    private val firestore: FirebaseFirestore by lazy {
        FirebaseFirestore.getInstance(context.getString(R.string.firestore_database_id))
    }

    private val _currentUser = MutableStateFlow<FirebaseUser?>(auth.currentUser)
    val currentUser: StateFlow<FirebaseUser?> = _currentUser.asStateFlow()

    private val _userProfile = MutableStateFlow(
        UserProfile(
            userId = auth.currentUser?.uid ?: "user_default",
            email = auth.currentUser?.email ?: "venkatesherla021@gmail.com",
            displayName = auth.currentUser?.displayName ?: "Venky"
        )
    )
    val userProfile: StateFlow<UserProfile> = _userProfile.asStateFlow()

    init {
        auth.addAuthStateListener { firebaseAuth ->
            val user = firebaseAuth.currentUser
            _currentUser.value = user
            if (user != null) {
                loadUserProfile(user)
            }
        }
        if (auth.currentUser != null) {
            loadUserProfile(auth.currentUser!!)
        }
    }

    private fun loadUserProfile(user: FirebaseUser) {
        val uid = user.uid
        val docRef = firestore.collection("users").document(uid)
        docRef.addSnapshotListener { snapshot, error ->
            if (error != null) {
                handleFirestoreError(error, OperationType.READ, "users/$uid")
                return@addSnapshotListener
            }
            if (snapshot != null && snapshot.exists()) {
                val topics = (snapshot.get("selectedTopics") as? List<*>)?.mapNotNull { it as? String }
                    ?: _userProfile.value.selectedTopics
                val bio = snapshot.getString("bio") ?: _userProfile.value.bio
                val morning = snapshot.getBoolean("morningBriefEnabled") ?: true
                val evening = snapshot.getBoolean("eveningBriefEnabled") ?: true
                val breaking = snapshot.getBoolean("breakingAlertsEnabled") ?: true
                val briefingTime = snapshot.getString("briefingTime") ?: "8:00 AM"

                _userProfile.value = UserProfile(
                    userId = uid,
                    email = user.email ?: "",
                    displayName = user.displayName ?: "Venky",
                    bio = bio,
                    selectedTopics = topics,
                    morningBriefEnabled = morning,
                    eveningBriefEnabled = evening,
                    breakingAlertsEnabled = breaking,
                    briefingTime = briefingTime,
                    updatedAt = System.currentTimeMillis()
                )
            } else {
                // Seed initial profile in Firestore
                val initial = _userProfile.value.copy(
                    userId = uid,
                    email = user.email ?: "",
                    displayName = user.displayName ?: "Venky"
                )
                saveUserProfile(initial)
            }
        }
    }

    fun saveUserProfile(profile: UserProfile, onComplete: () -> Unit = {}) {
        _userProfile.value = profile
        val uid = auth.currentUser?.uid ?: return
        val docRef = firestore.collection("users").document(uid)

        val data = hashMapOf(
            "userId" to uid,
            "email" to profile.email,
            "displayName" to profile.displayName,
            "bio" to profile.bio,
            "selectedTopics" to profile.selectedTopics,
            "morningBriefEnabled" to profile.morningBriefEnabled,
            "eveningBriefEnabled" to profile.eveningBriefEnabled,
            "breakingAlertsEnabled" to profile.breakingAlertsEnabled,
            "briefingTime" to profile.briefingTime,
            "updatedAt" to System.currentTimeMillis()
        )

        docRef.set(data, SetOptions.merge())
            .addOnSuccessListener { onComplete() }
            .addOnFailureListener { e ->
                handleFirestoreError(e, OperationType.UPDATE, "users/$uid")
            }
    }

    fun updateSelectedTopics(topics: List<String>) {
        val current = _userProfile.value
        val updated = current.copy(selectedTopics = topics)
        saveUserProfile(updated)
    }

    fun updateBio(bio: String) {
        val current = _userProfile.value
        val updated = current.copy(bio = bio)
        saveUserProfile(updated)
    }

    fun updateBriefingPreferences(
        morning: Boolean,
        evening: Boolean,
        breaking: Boolean,
        briefingTime: String = _userProfile.value.briefingTime
    ) {
        val current = _userProfile.value
        val updated = current.copy(
            morningBriefEnabled = morning,
            eveningBriefEnabled = evening,
            breakingAlertsEnabled = breaking,
            briefingTime = briefingTime
        )
        saveUserProfile(updated)
    }
}
