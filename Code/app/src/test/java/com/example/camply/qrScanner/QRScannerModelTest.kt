package com.example.camply.qrScanner

import com.example.camply.campsite.model.QRcodeScannerModel

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

/** US 01.12.01: tests for QRcodeScannerModel. */
class QRcodeScannerModelTest {

    @Test
    fun initialState_isEmpty() {
        val model = QRcodeScannerModel()
        assertFalse(model.checkCampsite)
        assertNull(model.errorCheck)
        assertNull(model.getCampsiteId)
        assertNull(model.errorMessage)
    }

    @Test
    fun reset_clearsAllFields() {
        val model = QRcodeScannerModel()
        model.checkCampsite = true
        model.errorCheck = "camply://campsite/abc123"
        model.getCampsiteId = "abc123"
        model.errorMessage = "Some error"

        model.reset()

        assertFalse(model.checkCampsite)
        assertNull(model.errorCheck)
        assertNull(model.getCampsiteId)
        assertNull(model.errorMessage)
    }
}