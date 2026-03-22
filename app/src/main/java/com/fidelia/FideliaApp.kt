package com.fidelia

import android.app.Application
import com.fidelia.data.repository.AuthRepository
import com.fidelia.data.repository.BusinessRepository
import com.fidelia.data.repository.QRRepository

class FideliaApp : Application() {

    val authRepository: AuthRepository by lazy { AuthRepository() }
    val businessRepository: BusinessRepository by lazy { BusinessRepository() }
    val qrRepository: QRRepository by lazy { QRRepository() }

    override fun onCreate() {
        super.onCreate()
    }
}

