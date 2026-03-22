package com.fidelia.data.repository

import android.content.Context
import com.fidelia.data.model.UserProfile
import com.fidelia.data.model.UserRole
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class AuthRepository {

    private val auth: FirebaseAuth = Firebase.auth
    private val db = Firebase.firestore

    // ── Estado de autenticación como Flow ────────────────────────
    val authStateFlow: Flow<FirebaseUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { trySend(it.currentUser) }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    val currentUser: FirebaseUser? get() = auth.currentUser

    // ── Registro con email/contraseña ────────────────────────────
    suspend fun registerWithEmail(
        email: String,
        password: String,
        name: String,
        role: UserRole
    ): Result<UserProfile> = runCatching {
        val result = auth.createUserWithEmailAndPassword(email, password).await()
        val uid = result.user!!.uid
        val profile = UserProfile(
            uid = uid,
            email = email,
            displayName = name,
            role = role,
            createdAt = Timestamp.now()
        )
        saveUserProfile(profile)
        profile
    }

    // ── Login con email/contraseña ────────────────────────────────
    suspend fun signInWithEmail(email: String, password: String): Result<UserProfile> =
        runCatching {
            auth.signInWithEmailAndPassword(email, password).await()
            getUserProfile(auth.currentUser!!.uid)
                ?: throw Exception("Perfil no encontrado")
        }

    // ── Login con Google ─────────────────────────────────────────
    suspend fun signInWithGoogle(account: GoogleSignInAccount): Result<UserProfile> =
        runCatching {
            val credential = GoogleAuthProvider.getCredential(account.idToken, null)
            val result = auth.signInWithCredential(credential).await()
            val user = result.user!!
            val existing = getUserProfile(user.uid)
            if (existing != null) {
                existing
            } else {
                val profile = UserProfile(
                    uid = user.uid,
                    email = user.email ?: "",
                    displayName = user.displayName ?: "",
                    photoUrl = user.photoUrl?.toString() ?: "",
                    role = UserRole.CUSTOMER,
                    createdAt = Timestamp.now()
                )
                saveUserProfile(profile)
                profile
            }
        }

    // ── Obtener perfil ───────────────────────────────────────────
    suspend fun getUserProfile(uid: String): UserProfile? = runCatching {
        val doc = db.collection("users").document(uid).get().await()
        if (!doc.exists()) return@runCatching null
        val roleStr = doc.getString("role") ?: UserRole.CUSTOMER.name
        UserProfile(
            uid = doc.id,
            email = doc.getString("email") ?: "",
            displayName = doc.getString("displayName") ?: "",
            photoUrl = doc.getString("photoUrl") ?: "",
            role = UserRole.valueOf(roleStr),
            createdAt = doc.getTimestamp("createdAt")
        )
    }.getOrNull()

    // ── Guardar perfil ───────────────────────────────────────────
    private suspend fun saveUserProfile(profile: UserProfile) {
        db.collection("users").document(profile.uid).set(
            mapOf(
                "uid"         to profile.uid,
                "email"       to profile.email,
                "displayName" to profile.displayName,
                "photoUrl"    to profile.photoUrl,
                "role"        to profile.role.name,
                "createdAt"   to profile.createdAt
            )
        ).await()
    }

    // ── Google Sign-In Client ─────────────────────────────────────
    fun getGoogleSignInClient(context: Context, webClientId: String): GoogleSignInClient {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(webClientId)
            .requestEmail()
            .build()
        return GoogleSignIn.getClient(context, gso)
    }

    fun signOut() = auth.signOut()
}

