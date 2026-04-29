package com.xiloapps.sweetfocus.data.sessionimmersion

import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SharedPreferencesSessionImmersionStoreTest {

    @Test
    fun store_persistsAndRestoresSessionImmersionState() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val store = SharedPreferencesSessionImmersionStore(context)
        store.clearForTesting()

        val expected = SessionImmersionUiState(
            autoAdvancePhases = true,
            transitionSoundEnabled = false,
            vibrationEnabled = false,
            ambientEnabled = true,
            ambientSoundPreset = AmbientSoundPreset.FOREST,
            ambientVolume = 73
        )

        store.setSessionImmersionState(expected)

        val restored = store.getSessionImmersionState()
        assertTrue(restored.autoAdvancePhases)
        assertFalse(restored.transitionSoundEnabled)
        assertFalse(restored.vibrationEnabled)
        assertTrue(restored.ambientEnabled)
        assertEquals(AmbientSoundPreset.FOREST, restored.ambientSoundPreset)
        assertEquals(73, restored.ambientVolume)
    }
}
