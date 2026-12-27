package com.example.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ProgressStorePersistenceTest {
    private lateinit var context: Context

    @Before
    fun resetPreferences() {
        context = ApplicationProvider.getApplicationContext()
        context.getSharedPreferences("kasifci_profiles", Context.MODE_PRIVATE)
            .edit().clear().commit()
        context.getSharedPreferences("kucuk_kasif_progress", Context.MODE_PRIVATE)
            .edit().clear().commit()
    }

    @Test
    fun childProfilesKeepProgressAndAgeLevelSeparateAcrossSwitches() {
        val store = ProgressStore(context)
        val defaultProfileId = store.selectedProfileId.value

        store.setAgeLevel(AgeLevel.AGE_3_4)
        store.recordShapeMatch()
        assertTrue(store.createProfile("Ada"))
        val adaProfileId = store.selectedProfileId.value
        assertNotEquals(defaultProfileId, adaProfileId)

        store.setAgeLevel(AgeLevel.AGE_7_8)
        store.recordAnimalFed()
        assertEquals(1, store.progress.value.animalsFed)
        assertEquals(1, store.progress.value.stars)

        store.selectProfile(defaultProfileId)
        assertEquals(AgeLevel.AGE_3_4, store.progress.value.ageLevel)
        assertEquals(1, store.progress.value.shapesCompleted)
        assertEquals(0, store.progress.value.animalsFed)

        store.selectProfile(adaProfileId)
        assertEquals(AgeLevel.AGE_7_8, store.progress.value.ageLevel)
        assertEquals(0, store.progress.value.shapesCompleted)
        assertEquals(1, store.progress.value.animalsFed)
    }

    @Test
    fun selectedProfileAndItsProgressSurviveStoreRecreation() {
        val firstStore = ProgressStore(context)
        assertTrue(firstStore.createProfile("Deniz"))
        val selectedId = firstStore.selectedProfileId.value
        firstStore.setAgeLevel(AgeLevel.AGE_5_6)
        firstStore.recordShapeMatch()

        val reopenedStore = ProgressStore(context)
        assertEquals(selectedId, reopenedStore.selectedProfileId.value)
        assertEquals(AgeLevel.AGE_5_6, reopenedStore.progress.value.ageLevel)
        assertEquals(1, reopenedStore.progress.value.shapesCompleted)
        assertEquals(1, reopenedStore.progress.value.stars)
    }

    @Test
    fun profileLimitIncludesDefaultProfile() {
        val store = ProgressStore(context)
        assertTrue(store.createProfile("Ada"))
        assertTrue(store.createProfile("Deniz"))
        assertTrue(store.createProfile("Ece"))
        assertTrue(store.createProfile("Mert"))
        assertEquals(5, store.profiles.value.size)
        assertFalse(store.createProfile("Fazla"))
        assertEquals(5, store.profiles.value.size)
    }
}
