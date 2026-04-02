package com.garsontech.fluxlist.domain.model

enum class ProTier(val productId: String) {
    MONTHLY("com.garsontech.fluxlist.monthly"),
    YEARLY("com.garsontech.fluxlist.yearly"),
    LIFETIME("com.garsontech.fluxlist.pro")
}
