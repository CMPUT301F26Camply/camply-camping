package com.example.camply.lottery.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.camply.campsite.model.Campsite
import com.example.camply.lottery.controller.SharedLotteryController
import com.example.camply.lottery.model.Lottery
import com.example.camply.lottery.model.SharedLotteryModel
import com.example.camply.shared.view.CamplyScreen
import com.example.camply.shared.view.CardLabel
import com.example.camply.shared.view.CenteredMessage
import com.example.camply.shared.view.ErrorMessage
import com.example.camply.shared.view.OrangeCard
import com.example.camply.shared.view.PrimaryButton
import com.example.camply.shared.view.SecondaryButton
import kotlinx.coroutines.launch
import java.time.LocalDate
import com.example.camply.lottery.model.ALBERTA

/**
 * Displays the open shared lotteries and lets an owner add their own campsites (US 02.04.08).
 *
 * @param model The model containing the screen state.
 * @param controller The controller that loads shared lotteries and adds campsites.
 */
class SharedLotteryView(
    private val model: SharedLotteryModel,
    private val controller: SharedLotteryController
) {

    /**
     * Loads and displays the shared lotteries.
     *
     * @param ownerId The signed-in owner's Firebase user ID.
     * @param onBack Called when the owner leaves the screen.
     */
    @Composable
    fun Display(ownerId: String, onBack: () -> Unit) {
        // Kept here because a card's own scope ends when the list refreshes after an add.
        val scope = rememberCoroutineScope()
        val error = model.errorMessage

        LaunchedEffect(ownerId) { controller.loadSharedLotteries(ownerId) }

        CamplyScreen(title = "Shared lotteries") {
            when {
                model.isLoading -> Box(
                    Modifier.fillMaxWidth().padding(32.dp),
                    contentAlignment = Alignment.Center
                ) { CircularProgressIndicator(color = MaterialTheme.colorScheme.primary) }

                error != null -> CenteredMessage(error, "Try again") {
                    scope.launch { controller.loadSharedLotteries(ownerId) }
                }

                model.lotteries.isEmpty() ->
                    CenteredMessage("No shared lotteries are open to new campsites right now.")

                else -> LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(model.lotteries, key = { it.id }) { lottery ->
                        SharedLotteryCard(ownerId, lottery) { chosen ->
                            scope.launch { controller.contributeCampsite(ownerId, lottery, chosen) }
                        }
                    }
                }
            }

            model.confirmation?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
            }
            model.actionError?.let {
                Spacer(Modifier.height(8.dp))
                ErrorMessage(it)
            }
            Spacer(Modifier.height(12.dp))
            SecondaryButton("Back", onBack)
        }
    }

    // One lottery with its campsites, dates, and a button for each of the owner's campsites not in it.
    @Composable
    private fun SharedLotteryCard(ownerId: String, lottery: Lottery, onContribute: (Campsite) -> Unit) {
        val available = model.campsitesAvailableFor(lottery)
        val owners = maxOf(1, lottery.participantOwnerIds.size)

        val today = LocalDate.now(ALBERTA)
        val canContribute = lottery.canAcceptContributions(today) &&
                (lottery.ownerId != ownerId || lottery.canEdit(ownerId, today))

        OrangeCard {
            CardLabel(if (lottery.ownerId == ownerId) "Hosted by you" else "Shared lottery")
            Spacer(Modifier.height(4.dp))
            Text(
                model.namesOf(lottery).joinToString(", ").ifEmpty { "Campsite unavailable" },
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "Stay: ${lottery.lotteryStart} to ${lottery.lotteryEnd}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                "Registration: ${lottery.registrationStart} to ${lottery.registrationEnd}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                if (owners == 1) "1 owner participating" else "$owners owners participating",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))

            if (available.isEmpty()) {
                Text(
                    if (model.ownedCampsites.isEmpty()) {
                        "You have no campsites to add."
                    } else {
                        "All of your campsites are already part of this lottery."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!canContribute) {
                        Text(
                            text = if (!lottery.canAcceptContributions(today)) {
                                "This lottery is no longer accepting campsite contributions."
                            } else {
                                "The editing notice period has passed."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    available.forEach { campsite ->
                        PrimaryButton(
                            "Add ${campsite.name}",
                            onClick = { onContribute(campsite) },
                            enabled = !model.isContributing && canContribute
                        )
                    }
                }
            }
        }
    }
}