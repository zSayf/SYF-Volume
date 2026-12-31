package com.agentkosticka.amply.permissions

import org.junit.Assert.*
import org.junit.Test

class VolumeKeyPermissionTest {
    @Test fun enabledListMatchesOnlyTheExactComponent() {
        val full = "com.zsayf.syfvolume/com.agentkosticka.amply.service.VolumeKeyService"
        assertTrue(containsService("other/.Service:$full", full, full))
        assertTrue(containsService("app/.Keys", "app/app.Keys", "app/.Keys"))
        assertFalse(containsService("other/.Keys:${full}Old", full, full))
        assertFalse(containsService("", full, full))
    }

    @Test fun enabledServiceIsNeverPromptedForPermissionWhileBinding() {
        assertEquals("Enabled, waiting for Android to connect", volumeKeyStatus(true, false))
        assertEquals("Accessibility connected", volumeKeyStatus(true, true))
        assertEquals("Accessibility connected", volumeKeyStatus(false, true))
        assertEquals("Enable accessibility service", volumeKeyStatus(false, false))
    }
}
