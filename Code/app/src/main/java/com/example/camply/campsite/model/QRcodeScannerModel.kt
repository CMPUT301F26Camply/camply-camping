package com.example.camply.campsite.model

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Model for the QR code scanner (US 01.12.01).
 *
 */
class QRcodeScannerModel {
    /** True while a scanned code is being checked against the campsite list. */
    var checkCampsite by mutableStateOf(false)

    /** Raw text from the most recent scan, kept for debugging and error messages. */
    var errorCheck by mutableStateOf<String?>(null)

    /** Set when a scan resolves to a real campsite. Cleared after navigation. */
    var getCampsiteId by mutableStateOf<String?>(null)

    /** Message to show when a scan fails or the code isn't a valid Camply campsite. */
    var errorMessage by mutableStateOf<String?>(null)

    fun reset() {
        checkCampsite = false
        errorCheck = null
        getCampsiteId = null
        errorMessage = null
    }
}