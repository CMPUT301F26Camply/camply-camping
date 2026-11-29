package com.example.camply.review.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.camply.review.controller.AdminRatingController
import com.example.camply.review.model.AdminRating
import com.example.camply.review.model.AdminRatingModel
import com.example.camply.shared.view.CardLabel
import com.example.camply.shared.view.CenteredMessage
import com.example.camply.shared.view.DangerButton
import com.example.camply.shared.view.OrangeCard
import com.example.camply.shared.view.SecondaryButton
import kotlinx.coroutines.launch
import java.util.Locale

/**
 * Shows a campsite's average rating on the admin's campsite details screen. Selecting it
 * lists the individual ratings so the admin can remove ones that violate app policy (US 03.09.01).
 *
 * Not a lazy list because the details screen already scrolls.
 *
 * @param model The model containing the ratings and removal state.
 * @param controller The controller used to load and remove ratings.
 */
class AdminRatingsView(
    private val model: AdminRatingModel,
    private val controller: AdminRatingController
) {

    /**
     * Loads and displays a campsite's ratings.
     *
     * @param campsiteId The campsite's Firestore document ID.
     */
    @Composable
    fun Display(campsiteId: String) {
        val scope = rememberCoroutineScope()
        val error = model.loadError

        LaunchedEffect(campsiteId) { controller.loadRatings(campsiteId) }

        OrangeCard {
            CardLabel("Ratings")
            Spacer(Modifier.height(8.dp))

            when {
                model.isLoading -> Box(
                    Modifier.fillMaxWidth().padding(16.dp),
                    contentAlignment = Alignment.Center
                ) { CircularProgressIndicator(color = MaterialTheme.colorScheme.primary) }

                error != null -> CenteredMessage(error, "Try again") {
                    scope.launch { controller.loadRatings(campsiteId) }
                }

                model.ratings.isEmpty() -> Text(
                    "No ratings yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                else -> {
                    Text(
                        summaryText(model.averageRating, model.ratings.size),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(8.dp))
                    SecondaryButton(
                        if (model.isShowingRatings) "Hide ratings" else "View ratings",
                        onClick = controller::onToggleRatings
                    )
                    if (model.isShowingRatings) {
                        Spacer(Modifier.height(12.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            model.ratings.forEach { rating ->
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                RatingItem(rating)
                            }
                        }
                    }
                }
            }
        }

        model.pendingRemoval?.let { RemovalDialog(it) }
    }

    // One rating with its entrant's name, value and remove button.
    @Composable
    private fun RatingItem(rating: AdminRating) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                rating.name ?: "Unknown entrant",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                "${rating.value} / 5",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(6.dp))
            DangerButton("Remove rating", onClick = { controller.onRemoveRequested(rating) })
        }
    }

    // Asks the admin to confirm, and shows a failed removal so they can try again.
    @Composable
    private fun RemovalDialog(rating: AdminRating) {
        val scope = rememberCoroutineScope()

        AlertDialog(
            onDismissRequest = controller::onDismissRemoval,
            title = { Text("Remove this rating?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "${rating.name ?: "Unknown entrant"}'s rating of ${rating.value} / 5 " +
                            "will be removed and the campsite's average updated.",
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        "This can't be undone.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    model.removeError?.let {
                        Text(it, color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { scope.launch { controller.onConfirmRemoval() } },
                    enabled = !model.isRemoving
                ) {
                    Text(
                        if (model.isRemoving) "Removing…" else "Remove",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = controller::onDismissRemoval, enabled = !model.isRemoving) {
                    Text("Cancel")
                }
            }
        )
    }

    private fun summaryText(average: Double, count: Int): String =
        String.format(Locale.US, "%.1f / 5", average) +
            " · $count ${if (count == 1) "rating" else "ratings"}"
}
