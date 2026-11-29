package com.example.camply.lottery.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.camply.campsite.view.CampsiteSummaryCard
import com.example.camply.lottery.controller.LotteryBookingController
import com.example.camply.lottery.model.LotteryBookingModel
import com.example.camply.shared.view.CamplyScreen
import com.example.camply.shared.view.SecondaryButton

/**
 * Lets the winner of a multiple campsite lottery choose which campsite to book (US 01.04.02).
 *
 * Reuses [CampsiteSummaryCard] so each choice looks like it does when browsing campsites.
 *
 * @param model The model holding the campsites the winner can choose from.
 * @param controller The controller that records the chosen campsite.
 */
class LotteryCampsiteChoiceView(
    private val model: LotteryBookingModel,
    private val controller: LotteryBookingController
) {
    private val summaryCard = CampsiteSummaryCard()

    /**
     * Displays the campsites of the winning lottery.
     *
     * @param loadPhotoPreview Loads a campsite's cover photo preview, or returns null if unavailable.
     * @param onBack Called when the winner leaves without choosing.
     */
    @Composable
    fun Display(
        loadPhotoPreview: suspend (String, String) -> ByteArray?,
        onBack: () -> Unit
    ) {
        CamplyScreen(title = "Choose a campsite") {
            Text(
                "This lottery includes several campsites. Choose the one you want to book.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(model.campsiteChoices, key = { it.id }) { campsite ->
                    summaryCard.Display(
                        campsite = campsite,
                        loadPhotoPreview = loadPhotoPreview,
                        onClick = { controller.onCampsiteChosen(campsite) }
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            SecondaryButton("Back", onBack)
        }
    }
}