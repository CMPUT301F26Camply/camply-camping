package com.example.camply.lottery.view

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.camply.lottery.controller.UpdateLotteryController
import com.example.camply.lottery.model.ALBERTA
import com.example.camply.lottery.model.Lottery
import com.example.camply.lottery.model.UpdateLotteryModel
import com.example.camply.shared.view.SecondaryButton
import java.time.LocalDate

/**
 * Displays the owner's open lotteries and their current settings.
 * Provides navigation to lottery creation, editing and shared lotteries.
 *
 * @param model Observable state containing the owner's lotteries and campsites.
 * @param controller Handles loading lotteries and their associated campsites.
 */
class UpdateLotteryView(
    private val model: UpdateLotteryModel,
    private val controller: UpdateLotteryController
) {

    /**
     * Displays the owner's lotteries and available management actions.
     *
     * @param ownerId Firebase UID of the signed in owner.
     * @param onAddLottery Opens the lottery creation form.
     * @param onBack Returns to the previous screen.
     * @param onOpenSharedLotteries Opens the shared lottery listing.
     * @param onEditLottery Opens the selected lottery for editing.
     */
    @Composable
    fun Display(
        ownerId: String,
        onAddLottery: () -> Unit,
        onBack: () -> Unit,
        onOpenSharedLotteries: () -> Unit = {},
        onEditLottery: (Lottery) -> Unit
    ) {
        LaunchedEffect(ownerId) {
            controller.loadLotteries(ownerId)
        }

        LotteryList(
            ownerId,
            onAddLottery,
            onBack,
            onOpenSharedLotteries,
            onEditLottery
        )
    }

    /**
     * Displays the owner's lotteries and available management actions.
     *
     * @param ownerId Firebase UID of the signed in owner.
     * @param onAddLottery Opens the lottery creation form.
     * @param onBack Returns to the previous screen.
     * @param onOpenSharedLotteries Opens the shared lottery listing.
     * @param onEditLottery Opens the selected lottery for editing.
     */
    @Composable
    private fun LotteryList(
        ownerId: String,
        onAddLottery: () -> Unit,
        onBack: () -> Unit,
        onOpenSharedLotteries: () -> Unit,
        onEditLottery: (Lottery) -> Unit
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = 16.dp)
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "My Lotteries",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Text(
                        text = "View and manage your open lotteries",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(
                    onClick = onAddLottery,
                    modifier = Modifier
                        .size(52.dp)
                        .background(
                            MaterialTheme.colorScheme.primary,
                            RoundedCornerShape(14.dp)
                        )
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Create lottery",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }

            if (model.isLoading) {
                Text(
                    "Loading lotteries...",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            model.errorMessage?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            if (!model.isLoading &&
                model.errorMessage == null &&
                model.lotteries.isEmpty()
            ) {
                Text(
                    text = "No open lotteries. Press the '+' button to create one.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 20.dp)
                )
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(model.lotteries, key = { it.id }) { lottery ->
                    LotteryCard(lottery, ownerId, onEditLottery)
                }
            }

            SecondaryButton(text = "Shared lotteries", onClick = onOpenSharedLotteries)

            Spacer(Modifier.height(8.dp))

            SecondaryButton(text = "Back", onClick = onBack)

            Spacer(Modifier.height(12.dp))
        }
    }

    /**
     * Displays a lottery's settings, waitlist count and available editing action.
     *
     * @param lottery The lottery being displayed.
     * @param ownerId Firebase UID of the signed-in owner.
     * @param onEditLottery Opens the displayed lottery for editing.
     */
    @Composable
    private fun LotteryCard(
        lottery: Lottery,
        ownerId: String,
        onEditLottery: (Lottery) -> Unit
    ) {
        val canEdit = lottery.canEdit(ownerId, LocalDate.now(ALBERTA))

        val names = model.lotteryCampsites
            .filter { it.id in lottery.campsiteIds }
            .joinToString(", ") { it.name }
            .ifBlank { "${lottery.campsiteIds.size} campsite(s)" }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    MaterialTheme.colorScheme.surface,
                    RoundedCornerShape(18.dp)
                )
                .border(
                    1.dp,
                    MaterialTheme.colorScheme.outlineVariant,
                    RoundedCornerShape(18.dp)
                )
                .padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {

                Text(
                    names,
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    "Registration: ${lottery.registrationStart} to ${lottery.registrationEnd}",
                    style = MaterialTheme.typography.bodySmall
                )

                Text(
                    "Booking: ${lottery.bookingStart} to ${lottery.bookingEnd}",
                    style = MaterialTheme.typography.bodySmall
                )

                Text(
                    "Stay: ${lottery.lotteryStart} to ${lottery.lotteryEnd}",
                    style = MaterialTheme.typography.bodySmall
                )

                Text(
                    "Winners: ${lottery.numberOfWinners}",
                    style = MaterialTheme.typography.bodySmall
                )

                val waitlistText = lottery.waitlistCapacity?.let {
                    "${lottery.waitlistCount} / $it"
                } ?: "${lottery.waitlistCount} joined (unlimited)"

                Text(
                    text = "Waitlist: $waitlistText",
                    style = MaterialTheme.typography.bodySmall
                )

                if (!canEdit) {
                    Text(
                        text = "Lottery settings locked",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (canEdit) {
                IconButton(
                    onClick = { onEditLottery(lottery) },
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit lottery for ${lottery.campsiteIds.size} campsite(s)",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}