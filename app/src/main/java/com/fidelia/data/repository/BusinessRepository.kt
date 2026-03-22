package com.fidelia.data.repository

import com.fidelia.data.model.Business
import com.fidelia.data.model.OwnerMetrics
import com.fidelia.data.model.Promotion
import com.fidelia.data.model.StampCard
import com.fidelia.data.model.Transaction
import com.fidelia.data.model.TransactionType
import com.google.firebase.Timestamp
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.tasks.await
import java.util.Calendar

class BusinessRepository {

    private val db = Firebase.firestore

    // ─────────────────────────────────────────────────────────────
    // NEGOCIOS
    // ─────────────────────────────────────────────────────────────

    suspend fun getAllBusinesses(): Result<List<Business>> = runCatching {
        val snap = db.collection("businesses")
            .whereEqualTo("active", true)
            .get().await()
        snap.documents.map { doc ->
            Business(
                id = doc.id,
                ownerId = doc.getString("ownerId") ?: "",
                name = doc.getString("name") ?: "",
                description = doc.getString("description") ?: "",
                logoUrl = doc.getString("logoUrl") ?: "",
                stampGoal = (doc.getLong("stampGoal") ?: 10).toInt(),
                rewardDescription = doc.getString("rewardDescription") ?: "",
                active = doc.getBoolean("active") ?: true
            )
        }
    }

    suspend fun getBusinessByOwner(ownerId: String): Result<Business?> = runCatching<Business?> {
        val snap = db.collection("businesses")
            .whereEqualTo("ownerId", ownerId)
            .limit(1)
            .get().await()
        if (snap.isEmpty) return@runCatching null
        val doc = snap.documents.first()
        Business(
            id = doc.id,
            ownerId = doc.getString("ownerId") ?: "",
            name = doc.getString("name") ?: "",
            description = doc.getString("description") ?: "",
            logoUrl = doc.getString("logoUrl") ?: "",
            stampGoal = (doc.getLong("stampGoal") ?: 10).toInt(),
            rewardDescription = doc.getString("rewardDescription") ?: ""
        )
    }

    suspend fun createBusiness(business: Business): Result<String> = runCatching {
        val ref = db.collection("businesses").add(
            mapOf(
                "ownerId"           to business.ownerId,
                "name"              to business.name,
                "description"       to business.description,
                "logoUrl"           to business.logoUrl,
                "stampGoal"         to business.stampGoal,
                "rewardDescription" to business.rewardDescription,
                "active"            to true,
                "createdAt"         to Timestamp.now()
            )
        ).await()
        ref.id
    }

    // ─────────────────────────────────────────────────────────────
    // TARJETAS DE SELLOS (por cliente)
    // ─────────────────────────────────────────────────────────────

    suspend fun getStampCards(customerId: String): Result<List<StampCard>> = runCatching {
        val snap = db.collection("users")
            .document(customerId)
            .collection("stamp_cards")
            .get().await()
        snap.documents.map { doc ->
            StampCard(
                businessId = doc.id,
                businessName = doc.getString("businessName") ?: "",
                logoUrl = doc.getString("logoUrl") ?: "",
                currentStamps = (doc.getLong("currentStamps") ?: 0).toInt(),
                stampGoal = (doc.getLong("stampGoal") ?: 10).toInt(),
                rewardDescription = doc.getString("rewardDescription") ?: ""
            )
        }
    }

    suspend fun getStampCard(customerId: String, businessId: String): Result<StampCard?> =
        runCatching<StampCard?> {
            val doc = db.collection("users")
                .document(customerId)
                .collection("stamp_cards")
                .document(businessId)
                .get().await()
            if (!doc.exists()) return@runCatching null
            StampCard(
                businessId = doc.id,
                businessName = doc.getString("businessName") ?: "",
                logoUrl = doc.getString("logoUrl") ?: "",
                currentStamps = (doc.getLong("currentStamps") ?: 0).toInt(),
                stampGoal = (doc.getLong("stampGoal") ?: 10).toInt(),
                rewardDescription = doc.getString("rewardDescription") ?: ""
            )
        }

    // ─────────────────────────────────────────────────────────────
    // TRANSACCIONES
    // ─────────────────────────────────────────────────────────────

    suspend fun getTransactionsByBusiness(
        businessId: String,
        limit: Long = 50
    ): Result<List<Transaction>> = runCatching {
        val snap = db.collection("transactions")
            .whereEqualTo("businessId", businessId)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .limit(limit)
            .get().await()
        snap.documents.map { doc ->
            Transaction(
                id = doc.id,
                businessId = doc.getString("businessId") ?: "",
                businessName = doc.getString("businessName") ?: "",
                customerId = doc.getString("customerId") ?: "",
                customerName = doc.getString("customerName") ?: "",
                type = TransactionType.valueOf(doc.getString("type") ?: TransactionType.STAMP.name),
                stampsAmount = (doc.getLong("stampsAmount") ?: 1).toInt(),
                timestamp = doc.getTimestamp("timestamp")
            )
        }
    }

    // ─────────────────────────────────────────────────────────────
    // PROMOCIONES
    // ─────────────────────────────────────────────────────────────

    suspend fun getActivePromotions(): Result<List<Promotion>> = runCatching {
        val snap = db.collection("promotions")
            .whereEqualTo("active", true)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .get().await()
        snap.documents.map { doc ->
            Promotion(
                id = doc.id,
                businessId = doc.getString("businessId") ?: "",
                businessName = doc.getString("businessName") ?: "",
                title = doc.getString("title") ?: "",
                description = doc.getString("description") ?: "",
                imageUrl = doc.getString("imageUrl") ?: "",
                validUntil = doc.getTimestamp("validUntil"),
                active = doc.getBoolean("active") ?: true,
                createdAt = doc.getTimestamp("createdAt")
            )
        }
    }

    suspend fun createPromotion(promotion: Promotion): Result<String> = runCatching {
        val ref = db.collection("promotions").add(
            mapOf(
                "businessId"   to promotion.businessId,
                "businessName" to promotion.businessName,
                "title"        to promotion.title,
                "description"  to promotion.description,
                "imageUrl"     to promotion.imageUrl,
                "validUntil"   to promotion.validUntil,
                "active"       to true,
                "createdAt"    to Timestamp.now()
            )
        ).await()
        ref.id
    }

    // ─────────────────────────────────────────────────────────────
    // DASHBOARD MÉTRICAS
    // ─────────────────────────────────────────────────────────────

    suspend fun getOwnerMetrics(businessId: String): Result<OwnerMetrics> = runCatching {
        val todayStart = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0)
        }.time
        val startTimestamp = Timestamp(todayStart)

        val allTx = db.collection("transactions")
            .whereEqualTo("businessId", businessId)
            .get().await()

        val todayTx = db.collection("transactions")
            .whereEqualTo("businessId", businessId)
            .whereGreaterThan("timestamp", startTimestamp)
            .get().await()

        val totalCustomers = allTx.documents.map { it.getString("customerId") }.toSet().size
        val stampsToday = todayTx.documents.count {
            it.getString("type") == TransactionType.STAMP.name
        }
        val redeemedToday = todayTx.documents.count {
            it.getString("type") == TransactionType.REDEEM.name
        }

        OwnerMetrics(
            stampsSent = allTx.documents.count { it.getString("type") == TransactionType.STAMP.name },
            totalCustomers = totalCustomers,
            stampsToday = stampsToday,
            redeemedToday = redeemedToday
        )
    }
}

