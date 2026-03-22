package com.fidelia.data.repository

import com.fidelia.data.model.QRToken
import com.fidelia.data.model.QRType
import com.fidelia.data.model.StampCard
import com.fidelia.data.model.Transaction
import com.fidelia.data.model.TransactionType
import com.google.firebase.Timestamp
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.functions.ktx.functions
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.tasks.await
import org.json.JSONObject
import java.util.Date
import java.util.UUID

class QRRepository {

    private val db = Firebase.firestore
    private val functions = Firebase.functions

    // ── Generar token QR (cliente genera su sello QR) ────────────
    suspend fun generateStampToken(userId: String): Result<String> = runCatching {
        val tokenId = UUID.randomUUID().toString()
        val expiresAt = Timestamp(Date(System.currentTimeMillis() + 60_000L)) // 60 segundos

        db.collection("qr_tokens").document(tokenId).set(
            mapOf(
                "tokenId"   to tokenId,
                "userId"    to userId,
                "type"      to QRType.STAMP.name,
                "expiresAt" to expiresAt,
                "used"      to false,
                "createdAt" to Timestamp.now()
            )
        ).await()

        buildQRPayload(tokenId, userId, QRType.STAMP.name)
    }

    // ── Generar token QR de canje ────────────────────────────────
    suspend fun generateRedeemToken(userId: String, businessId: String): Result<String> =
        runCatching {
            val tokenId = UUID.randomUUID().toString()
            val expiresAt = Timestamp(Date(System.currentTimeMillis() + 120_000L)) // 2 minutos

            db.collection("qr_tokens").document(tokenId).set(
                mapOf(
                    "tokenId"    to tokenId,
                    "userId"     to userId,
                    "type"       to QRType.REDEEM.name,
                    "businessId" to businessId,
                    "expiresAt"  to expiresAt,
                    "used"       to false,
                    "createdAt"  to Timestamp.now()
                )
            ).await()

            buildQRPayload(tokenId, userId, QRType.REDEEM.name)
        }

    // ── Procesar QR escaneado (dueño escanea) ───────────────────
    // ⚠️  En producción, usar Firebase Function para evitar fraude.
    //     Aquí la lógica corre en cliente sólo para el MVP demo.
    suspend fun processScannedQR(
        qrContent: String,
        ownerId: String,
        businessId: String,
        businessName: String
    ): Result<ScanResult> = runCatching {
        val payload = parseQRPayload(qrContent)
            ?: return@runCatching ScanResult(false, "QR inválido o malformado")

        val tokenDoc = db.collection("qr_tokens")
            .document(payload.tokenId)
            .get().await()

        if (!tokenDoc.exists())
            return@runCatching ScanResult(false, "Token no encontrado")

        val token = QRToken(
            tokenId   = tokenDoc.id,
            userId    = tokenDoc.getString("userId") ?: "",
            type      = tokenDoc.getString("type") ?: "",
            businessId= tokenDoc.getString("businessId") ?: "",
            expiresAt = tokenDoc.getTimestamp("expiresAt"),
            used      = tokenDoc.getBoolean("used") ?: false
        )

        if (token.used) return@runCatching ScanResult(false, "Token ya utilizado")
        if (token.userId != payload.userId)
            return@runCatching ScanResult(false, "Token inválido")

        val now = Timestamp.now()
        if (token.expiresAt != null && now.seconds > token.expiresAt.seconds)
            return@runCatching ScanResult(false, "QR expirado. Pide al cliente que genere uno nuevo")

        when (token.type) {
            QRType.STAMP.name  -> processStamp(token, businessId, businessName, ownerId)
            QRType.REDEEM.name -> processRedeem(token, businessId, businessName, ownerId)
            else -> ScanResult(false, "Tipo de QR desconocido")
        }
    }

    private suspend fun processStamp(
        token: QRToken,
        businessId: String,
        businessName: String,
        ownerId: String
    ): ScanResult {
        val batch = db.batch()

        // Marcar token como usado
        val tokenRef = db.collection("qr_tokens").document(token.tokenId)
        batch.update(tokenRef, "used", true)

        // Obtener datos del cliente
        val customerDoc = db.collection("users").document(token.userId).get().await()
        val customerName = customerDoc.getString("displayName") ?: "Cliente"

        // Obtener negocio para saber stampGoal
        val bizDoc = db.collection("businesses").document(businessId).get().await()
        val stampGoal = (bizDoc.getLong("stampGoal") ?: 10).toInt()
        val logoUrl = bizDoc.getString("logoUrl") ?: ""
        val rewardDesc = bizDoc.getString("rewardDescription") ?: ""

        // Actualizar tarjeta de sellos
        val cardRef = db.collection("users")
            .document(token.userId)
            .collection("stamp_cards")
            .document(businessId)

        val cardDoc = cardRef.get().await()
        val currentStamps = if (cardDoc.exists()) (cardDoc.getLong("currentStamps") ?: 0).toInt() else 0
        val newStamps = currentStamps + 1

        batch.set(
            cardRef,
            mapOf(
                "businessId"        to businessId,
                "businessName"      to businessName,
                "logoUrl"           to logoUrl,
                "currentStamps"     to newStamps,
                "stampGoal"         to stampGoal,
                "rewardDescription" to rewardDesc,
                "updatedAt"         to Timestamp.now()
            )
        )

        // Crear transacción
        val txRef = db.collection("transactions").document()
        batch.set(
            txRef,
            mapOf(
                "businessId"   to businessId,
                "businessName" to businessName,
                "customerId"   to token.userId,
                "customerName" to customerName,
                "type"         to TransactionType.STAMP.name,
                "stampsAmount" to 1,
                "timestamp"    to Timestamp.now()
            )
        )

        batch.commit().await()
        return ScanResult(true, "✓ Sello otorgado a $customerName ($newStamps/$stampGoal)")
    }

    private suspend fun processRedeem(
        token: QRToken,
        businessId: String,
        businessName: String,
        ownerId: String
    ): ScanResult {
        val cardRef = db.collection("users")
            .document(token.userId)
            .collection("stamp_cards")
            .document(businessId)

        val cardDoc = cardRef.get().await()
        if (!cardDoc.exists()) return ScanResult(false, "El cliente no tiene tarjeta de sellos")

        val currentStamps = (cardDoc.getLong("currentStamps") ?: 0).toInt()
        val stampGoal = (cardDoc.getLong("stampGoal") ?: 10).toInt()

        if (currentStamps < stampGoal)
            return ScanResult(false, "El cliente no tiene suficientes sellos ($currentStamps/$stampGoal)")

        val customerDoc = db.collection("users").document(token.userId).get().await()
        val customerName = customerDoc.getString("displayName") ?: "Cliente"

        val batch = db.batch()

        // Marcar token como usado
        batch.update(db.collection("qr_tokens").document(token.tokenId), "used", true)

        // Resetear sellos
        batch.update(cardRef, "currentStamps", 0)

        // Crear transacción de canje
        val txRef = db.collection("transactions").document()
        batch.set(
            txRef,
            mapOf(
                "businessId"   to businessId,
                "businessName" to businessName,
                "customerId"   to token.userId,
                "customerName" to customerName,
                "type"         to TransactionType.REDEEM.name,
                "stampsAmount" to stampGoal,
                "timestamp"    to Timestamp.now()
            )
        )

        batch.commit().await()
        return ScanResult(true, "🎁 Recompensa canjeada para $customerName")
    }

    // ── Helpers ──────────────────────────────────────────────────
    private fun buildQRPayload(tokenId: String, userId: String, type: String): String =
        JSONObject()
            .put("tokenId", tokenId)
            .put("userId", userId)
            .put("type", type)
            .put("ts", System.currentTimeMillis())
            .toString()

    fun parseQRPayload(raw: String): QRPayloadParsed? = runCatching {
        val json = JSONObject(raw)
        QRPayloadParsed(
            tokenId = json.getString("tokenId"),
            userId  = json.getString("userId"),
            type    = json.getString("type"),
            ts      = json.getLong("ts")
        )
    }.getOrNull()

    data class QRPayloadParsed(val tokenId: String, val userId: String, val type: String, val ts: Long)
    data class ScanResult(val success: Boolean, val message: String)
}

