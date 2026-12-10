package net.sumitm.zotiera.ui.screens

internal enum class BatteryState {
    RESTRICTED,
    UNRESTRICTED,
    OPTIMIZED,
}

internal fun batteryState(ignoring: Boolean, restricted: Boolean): BatteryState = when {
    restricted -> BatteryState.RESTRICTED
    ignoring -> BatteryState.UNRESTRICTED
    else -> BatteryState.OPTIMIZED
}
