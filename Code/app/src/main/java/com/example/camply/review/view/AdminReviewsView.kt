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
import com.example.camply.review.controller.AdminReviewController
import com.example.camply.review.model.AdminReviewModel
import com.example.camply.review.model.Review
import com.example.camply.shared.view.CardLabel
import com.example.camply.shared.view.CenteredMessage
import com.example.camply.shared.view.DangerButton
import com.example.camply.shared.view.OrangeCard
import com.google.firebase.Timestamp
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * Shows a campsite's reviews on the admin's campsite details screen and lets the admin
 * remove reviews that violate app policy (US 03.10.01).
 *
 * Not a lazy list because the details screen already scrolls.
 *
 * @param model The model containing the reviews and removal state.
 * @param controller The controller used to load and remove reviews.
 */
class AdminReviewsView(
    private val model: AdminReviewModel,
    private val controller: AdminReviewController
) {

    /**
     * Loads and displays a campsite's reviews.
     *
     * @param campsiteId The campsite's Firestore document ID.
     */
    @Composable
    fun Display(campsiteId: String) {
        val scope = rememberCoroutineScope()
        val error = model.loadError

        LaunchedEffect(campsiteId) { controller.loadReviews(campsiteId) }

        OrangeCard {
            CardLabel(if (model.isLoading || error != null) "Reviews" else "Reviews (${model.reviews.size})")
            Spacer(Modifier.height(8.dp))

            when {
                model.isLoading -> Box(
                    Modifier.fillMaxWidth().padding(16.dp),
                    contentAlignment = Alignment.Center
                ) { CircularProgressIndicator(color = MaterialTheme.colorScheme.primary) }

                error != null -> CenteredMessage(error, "Try again") {
                    scope.launch { controller.loadReviews(campsiteId) }
                }

                model.reviews.isEmpty() -> Text(
                    "No reviews yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                else -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    model.reviews.forEach { review ->
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        ReviewItem(review)
                    }
                }
            }
        }

        model.pendingRemoval?.let { RemovalDialog(it) }
    }

    // One review with its author, date, text and remove button.
    @Composable
    private fun ReviewItem(review: Review) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                review.authorName.ifBlank { "Unknown entrant" },
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            review.createdAt?.let {
                Text(
                    formatDate(it),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                review.text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(6.dp))
            DangerButton("Remove review", onClick = { controller.onRemoveRequested(review) })
        }
    }

    // Asks the admin to confirm, and shows a failed removal so they can try again.
    @Composable
    private fun RemovalDialog(review: Review) {
        val scope = rememberCoroutineScope()

        AlertDialog(
            onDismissRequest = controller::onDismissRemoval,
            title = { Text("Remove this review?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "${review.authorName.ifBlank { "Unknown entrant" }}: \"${preview(review.text)}\"",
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

    private fun formatDate(timestamp: Timestamp): String =
        SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(timestamp.toDate())

    private fun preview(text: String): String =
        if (text.length <= PREVIEW_LENGTH) text else text.take(PREVIEW_LENGTH).trimEnd() + "…"

    private companion object {
        const val PREVIEW_LENGTH = 80
    }
}
