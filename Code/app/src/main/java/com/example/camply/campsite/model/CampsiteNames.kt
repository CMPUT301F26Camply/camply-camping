package com.example.camply.campsite.model

import kotlin.coroutines.cancellation.CancellationException

// CampsiteNames.kt - Shared lookup of campsite names for lottery screens.
// Outstanding issues: none.

/**
 * Looks up the names of several campsites for display.
 *
 * A failed or missing lookup only skips that campsite's name, so the rest of a list still loads.
 *
 * @param campsiteIds The IDs of the campsites to look up.
 * @return The names of the campsites that could be found, in the order of [campsiteIds].
 */
suspend fun CampsiteRepository.getCampsiteNames(campsiteIds: List<String>): List<String> =
    campsiteIds.mapNotNull { campsiteId ->
        try {
            getCampsite(campsiteId)?.name
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
    }