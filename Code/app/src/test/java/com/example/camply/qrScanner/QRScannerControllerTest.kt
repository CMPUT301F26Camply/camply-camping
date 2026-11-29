package com.example.camply.qrScanner

import com.example.camply.campsite.controller.QRcodeScannerController
import com.example.camply.campsite.model.QRcodeScannerModel
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** US 01.12.01: tests for QRcodeScannerController. */
class QRcodeScannerControllerTest {

    private val existingIds = setOf("abc123", "site_42")
    private val invalidCodeMessage = "That QR code isn't a Camply campsite."

    private fun newController(model: QRcodeScannerModel) =
        QRcodeScannerController(model) { id -> id in existingIds }

    @Test
    fun scan_successful() = runBlocking {
        val model = QRcodeScannerModel()
        newController(model).onQrCodeScanned("camply://campsite/abc123")

        assertEquals("abc123", model.getCampsiteId)
        assertNull(model.errorMessage)
        assertFalse(model.checkCampsite)
    }

    @Test
    fun scan_checkCampsiteIsTrueDuringLookup() = runBlocking {
        val model = QRcodeScannerModel()
        var checkingDuringLookup = false
        val controller = QRcodeScannerController(model) {
            checkingDuringLookup = model.checkCampsite
            true
        }

        controller.onQrCodeScanned("camply://campsite/abc123")

        assertTrue(checkingDuringLookup)
        assertFalse(model.checkCampsite)
    }

    @Test
    fun scan_nullCode_showsError() = runBlocking {
        val model = QRcodeScannerModel()
        newController(model).onQrCodeScanned(null)

        assertNull(model.getCampsiteId)
        assertEquals(invalidCodeMessage, model.errorMessage)
    }

    @Test
    fun scan_blankCode_showsError() = runBlocking {
        val model = QRcodeScannerModel()
        newController(model).onQrCodeScanned("   ")

        assertEquals(invalidCodeMessage, model.errorMessage)
    }

    @Test
    fun scan_invalidCode_doesNotLookUpCampsite() = runBlocking {
        val model = QRcodeScannerModel()
        var lookedUp = false
        val controller = QRcodeScannerController(model) {
            lookedUp = true
            true
        }

        controller.onQrCodeScanned("https://example.com/menu")

        assertFalse(lookedUp)
    }

    @Test
    fun scan_CampsiteDoesNotExist_showsError() = runBlocking {
        val model = QRcodeScannerModel()
        newController(model).onQrCodeScanned("camply://campsite/doesNotExist")

        assertNull(model.getCampsiteId)
        assertEquals("This campsite no longer exists.", model.errorMessage)
        assertFalse(model.checkCampsite)
    }

    @Test
    fun scanStarted_resetsModel() {
        val model = QRcodeScannerModel()
        model.checkCampsite = true
        model.errorCheck = "old"
        model.getCampsiteId = "abc123"
        model.errorMessage = "old error"

        newController(model).onScanStarted()

        assertFalse(model.checkCampsite)
        assertNull(model.errorCheck)
        assertNull(model.getCampsiteId)
        assertNull(model.errorMessage)
    }

    @Test
    fun scanCancelled_isNotAnError() {
        val model = QRcodeScannerModel()
        model.checkCampsite = true

        newController(model).onScanCancelled()

        assertFalse(model.checkCampsite)
        assertNull(model.errorMessage)
    }

    @Test
    fun scanFailed_showsErrorWithMessage() {
        val model = QRcodeScannerModel()
        newController(model).onScanFailed(RuntimeException("Camera unavailable"))

        assertFalse(model.checkCampsite)
        assertEquals("Couldn't open the scanner: Camera unavailable", model.errorMessage)
    }

    @Test
    fun navigationHandled_clearsCampsiteId() = runBlocking{
        val model = QRcodeScannerModel()
        val controller = newController(model)
        controller.onQrCodeScanned("camply://campsite/abc123")

        controller.onNavigationHandled()

        assertNull(model.getCampsiteId)
    }
}