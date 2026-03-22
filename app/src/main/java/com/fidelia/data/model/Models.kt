package com.fidelia.data.model

import com.google.firebase.Timestamp

// ── Enums ────────────────────────────────────────────────────────

enum class UserRole { CUSTOMER, OWNER }

enum class TransactionType { STAMP, REDEEM }

enum class QRType { STAMP, REDEEM }

// ── Domain models ────────────────────────────────────────────────

data class UserProfile(
    val uid: String = "",
    val email: String = "",
    val displayName: String = "",
    val photoUrl: String = "",
    val role: UserRole = UserRole.CUSTOMER,
    val createdAt: Timestamp? = null
)

data class Business(
    val id: String = "",
    val ownerId: String = "",
    val name: String = "",
    val description: String = "",
    val logoUrl: String = "",
    val stampGoal: Int = 10,
    val rewardDescription: String = "¡Recompensa gratis!",
    val active: Boolean = true,
    val createdAt: Timestamp? = null
)

/** Tarjeta de sellos de un cliente para un negocio específico */
data class StampCard(
    val businessId: String = "",
    val businessName: String = "",
    val logoUrl: String = "",
    val currentStamps: Int = 0,
    val stampGoal: Int = 10,
    val rewardDescription: String = ""
) {
    val progress: Float get() = if (stampGoal > 0) currentStamps.toFloat() / stampGoal else 0f
    val canRedeem: Boolean get() = currentStamps >= stampGoal
}

data class Transaction(
    val id: String = "",
    val businessId: String = "",
    val businessName: String = "",
    val customerId: String = "",
    val customerName: String = "",
    val type: TransactionType = TransactionType.STAMP,
    val stampsAmount: Int = 1,
    val timestamp: Timestamp? = null
)

data class Promotion(
    val id: String = "",
    val businessId: String = "",
    val businessName: String = "",
    val title: String = "",
    val description: String = "",
    val imageUrl: String = "",
    val validUntil: Timestamp? = null,
    val active: Boolean = true,
    val createdAt: Timestamp? = null
)

/** Token QR almacenado en Firestore - validación antifraude */
data class QRToken(
    val tokenId: String = "",
    val userId: String = "",
    val type: String = QRType.STAMP.name,   // "STAMP" | "REDEEM"
    val businessId: String = "",             // solo para REDEEM
    val expiresAt: Timestamp? = null,
    val used: Boolean = false,
    val createdAt: Timestamp? = null
)

/** Payload serializado dentro del QR */
data class QRPayload(
    val tokenId: String,
    val userId: String,
    val type: String,
    val ts: Long
)

/** Métricas para el dashboard del dueño */
data class OwnerMetrics(
    val stampsSent: Int = 0,
    val totalCustomers: Int = 0,
    val redeemedToday: Int = 0,
    val stampsToday: Int = 0
)

