package com.example.camply.notification.controller

import com.example.camply.notification.model.NotificationPreferenceModel
import com.example.camply.notification.repository.NotificationPreferenceRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert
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
        Assert.assertTrue(NotificationPreferenceModel().deviceNotificationsEnabled)
    }

    @Test
    fun loadPreference_showsSavedOptOut() = runBlocking {
        val model = NotificationPreferenceModel()
        NotificationPreferenceController(model, FakeRepository(stored = false)).loadPreference("u1")
        Assert.assertFalse(model.deviceNotificationsEnabled)
    }

    @Test
    fun toggling_savesThePreferenceAndUpdatesTheModel() = runBlocking {
        val repository = FakeRepository()
        val model = NotificationPreferenceModel()
        NotificationPreferenceController(model, repository).onDeviceNotificationsToggled(
            "u1",
            false
        )
        Assert.assertFalse(repository.stored)
        Assert.assertFalse(model.deviceNotificationsEnabled)
        Assert.assertFalse(model.isSaving)
        Assert.assertNull(model.errorMessage)
    }

    @Test
    fun failedSave_keepsThePreviousPreferenceAndShowsAnError() = runBlocking {
        val model = NotificationPreferenceModel()
        NotificationPreferenceController(
            model,
            FakeRepository(fail = true)
        ).onDeviceNotificationsToggled("u1", false)
        Assert.assertTrue(model.deviceNotificationsEnabled)
        Assert.assertNotNull(model.errorMessage)
    }
}