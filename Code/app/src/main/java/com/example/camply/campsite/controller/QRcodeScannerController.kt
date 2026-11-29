package com.example.camply.campsite.controller

import com.example.camply.campsite.model.QRcodeScannerModel
import kotlin.coroutines.cancellation.CancellationException

/**
 * Handles QR scanning for entrants (US 01.12.01)
 *
 * @param campsiteExists Returns true if a campsite with the given ID exists
 */
class QRcodeScannerController(
    private val model: QRcodeScannerModel,
    private val campsiteExists: suspend (String) -> Boolean
) {
    /** Every campsite QR code starts with this link. */
    private val campsiteLink = "camply://campsite/"

    /** Call just before launching the camera/scanner. */
    fun onScanStarted() {
        model.reset()
    }

    /** Call with the barcode's raw value when the scanner returns a result. */
    suspend fun onQrCodeScanned(rawValue: String?) {
        model.errorCheck = rawValue

        val link = rawValue?.trim() ?: ""
        val campsiteId = link.removePrefix(campsiteLink)

        if (!link.startsWith(campsiteLink) || campsiteId.isEmpty() ||
            campsiteId.contains("/") || campsiteId.any { it.isWhitespace() }
        ) {
            model.errorMessage = "That QR code isn't a Camply campsite."
            return
        }

        model.checkCampsite = true
        try {
            if (campsiteExists(campsiteId)) {
                model.getCampsiteId = campsiteId
            } else {
                model.errorMessage = "This campsite no longer exists."
            }
        } catch (e: CancellationException) {
            throw e   // the scanner was closed mid-lookup; not an error
        } catch (e: Exception) {
            model.errorMessage = "Couldn't look up that campsite. Check your connection and try again."
        } finally {
            model.checkCampsite = false
        }
    }

    /** Back Handling */
    fun onScanCancelled() {
        model.checkCampsite = false
    }

    /** The scanner itself failed (camera unavailable, permission denied, etc.). */
    fun onScanFailed(error: Throwable) {
        model.checkCampsite = false
        model.errorMessage = "Couldn't open the scanner: ${error.localizedMessage ?: "unknown error"}"
    }

    /** Call after the view has navigated to the resolved campsite. */
    fun onNavigationHandled() {
        model.getCampsiteId = null
    }

    fun onErrorDismissed() {
        model.errorMessage = null
    }
}