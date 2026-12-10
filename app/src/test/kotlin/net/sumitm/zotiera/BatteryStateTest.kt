package net.sumitm.zotiera

import net.sumitm.zotiera.ui.screens.BatteryState
import net.sumitm.zotiera.ui.screens.batteryState
import org.junit.Assert.assertEquals
import org.junit.Test

class BatteryStateTest {
    @Test
    fun mapsAndroidBatteryFlagsWithRestrictionTakingPrecedence() {
        assertEquals(BatteryState.OPTIMIZED, batteryState(ignoring = false, restricted = false))
        assertEquals(BatteryState.UNRESTRICTED, batteryState(ignoring = true, restricted = false))
        assertEquals(BatteryState.RESTRICTED, batteryState(ignoring = false, restricted = true))
        assertEquals(BatteryState.RESTRICTED, batteryState(ignoring = true, restricted = true))
    }
}
