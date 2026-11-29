package com.example.camply.notification.controller

import com.example.camply.notification.controller.NotificationPreferenceController
import com.example.camply.notification.model.NotificationPreferenceModel
import com.example.camply.notification.repository.NotificationPreferenceRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Tests the device notification opt-out (US 01.10.01). */
class NotificationPreferenceControllerTest {

    private class FakeRepository(var stored: Boolean = true, var fail: Boolean = false) :
        NotificationPreferenceRepository {
        override suspend fun isDeviceNotificationsEnabled(userId: String): Boolean {
            if (fail) throw IllegalStateException("offline")
            return stored
        }

        override suspend fun setDeviceNotificationsEnabled(userId: String, enabled: Boolean) {
            if (fail) throw IllegalStateException("offline")
            stored = enabled
        }
    }

    @Test
    fun defaultsToEnabled() {
        assertTrue(NotificationPreferenceModel().deviceNotificationsEnabled)
    }

    @Test
    fun loadPreference_showsSavedOptOut() = runBlocking {
        val model = NotificationPreferenceModel()
        NotificationPreferenceController(model, FakeRepository(stored = false)).loadPreference("u1")
        assertFalse(model.deviceNotificationsEnabled)
    }

    @Test
    fun toggling_savesThePreferenceAndUpdatesTheModel() = runBlocking {
        val repository = FakeRepository()
        val model = NotificationPreferenceModel()
        NotificationPreferenceController(model, repository).onDeviceNotificationsToggled("u1", false)
        assertFalse(repository.stored)
        assertFalse(model.deviceNotificationsEnabled)
        assertFalse(model.isSaving)
        assertNull(model.errorMessage)
    }

    @Test
    fun failedSave_keepsThePreviousPreferenceAndShowsAnError() = runBlocking {
        val model = NotificationPreferenceModel()
        NotificationPreferenceController(model, FakeRepository(fail = true)).onDeviceNotificationsToggled("u1", false)
        assertTrue(model.deviceNotificationsEnabled)
        assertNotNull(model.errorMessage)
    }

    @Test
    fun popUpsAreHeldBackUntilThePreferenceHasLoaded() = runBlocking {
        val model = NotificationPreferenceModel()
        assertFalse(model.canShowDeviceNotifications)
        NotificationPreferenceController(model, FakeRepository(stored = true)).loadPreference("u1")
        assertTrue(model.canShowDeviceNotifications)
    }

    @Test
    fun optedOutUser_neverCanShowPopUps() = runBlocking {
        val model = NotificationPreferenceModel()
        NotificationPreferenceController(model, FakeRepository(stored = false)).loadPreference("u1")
        assertFalse(model.canShowDeviceNotifications)
    }

    @Test
    fun failedLoad_keepsPopUpsHeldBack() = runBlocking {
        val model = NotificationPreferenceModel()
        NotificationPreferenceController(model, FakeRepository(fail = true)).loadPreference("u1")
        assertFalse(model.canShowDeviceNotifications)
    }
}