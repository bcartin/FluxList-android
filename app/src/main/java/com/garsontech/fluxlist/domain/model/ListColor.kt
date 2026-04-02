package com.garsontech.fluxlist.domain.model

enum class ListColor(val displayName: String, val colorValue: Long, val backgroundValue: Long) {
    BLUE("Blue", 0xFF007AFF, 0xFFE3F2FD),
    ORANGE("Orange", 0xFFFF9500, 0xFFFFF3E0),
    GREEN("Green", 0xFF34C759, 0xFFE8F5E9),
    PURPLE("Purple", 0xFFAF52DE, 0xFFF3E5F5),
    RED("Red", 0xFFFF3B30, 0xFFFFEBEE),
    CORAL("Coral", 0xFFFF6B6B, 0xFFFFE0E0),
    YELLOW("Yellow", 0xFFFFCC00, 0xFFFFFDE7),
    MINT("Mint", 0xFF00C7BE, 0xFFE0F7FA),
    TEAL("Teal", 0xFF30B0C7, 0xFFE0F2F1),
    PINK("Pink", 0xFFFF2D55, 0xFFFCE4EC)
}
