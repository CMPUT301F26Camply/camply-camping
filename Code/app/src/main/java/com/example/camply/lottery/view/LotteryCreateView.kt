package com.example.camply.lottery.view

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.camply.campsite.model.Campsite
import com.example.camply.campsite.model.DateRange
import com.example.camply.lottery.controller.LotteryCreateController
import com.example.camply.lottery.model.ALBERTA
import com.example.camply.lottery.model.Lottery
import com.example.camply.lottery.model.LotteryCreateModel
import com.example.camply.shared.view.CamplyCalendar
import com.example.camply.shared.view.CamplyScreen
import com.example.camply.shared.view.CamplySelectionButton
import com.example.camply.shared.view.CamplyTextField
import com.example.camply.shared.view.CenteredMessage
import com.example.camply.shared.view.ErrorMessage
import com.example.camply.shared.view.OrangeCard
import com.example.camply.shared.view.PrimaryButton
import com.example.camply.shared.view.SecondaryButton
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale


// LotteryCreateView.kt - Lottery Creation and Editing UI Redesign
//
// Contributor: Filip Kosmajac (fkosmajac)
// AI Assistance Reference:
// OpenAI ChatGPT (GPT-6.2)
// https://chatgpt.com/
//
// Purpose of AI assistance:
// AI was used to help redesign and consolidate the existing lottery creation
// and editing interfaces into a single reusable form that matches the updated
// Camply interface. This included generating and restructuring the UI into
// separate composable sections, integrating existing shared UI components,
// improving campsite and date selection, and implementing a review and confirmation
// step before saving a lottery.
//
// Prompt summary:
// "Can you help me fully redesign LotteryCreateView.kt to match the updated
// Camply theme, reusable UI components and the structure of our other
// redesigned screens, particularly CampsiteFormView.kt? I want to consolidate
// lottery creation and editing into one reusable form instead of maintaining
// two separate implementations. Organize the form into individual sections
// for campsite selection, registration dates, booking dates, stay dates,
// winner count, optional waitlist capacity and shared lottery settings.
// Reuse our existing CamplyCalendar for selecting date ranges rather than
// implementing separate date pickers. The form should support single and
// multiple campsite selection, preselected campsites when opened from a
// campsite, and existing lottery settings when editing. Use the existing
// Camply components, theme colors, validation feedback and saving indicator.
//
// I also want a separate review step within the same view where owners can
// confirm all selected campsites, date ranges and lottery settings before
// saving. The owner should be able to return to the form without losing
// their changes. When editing a shared lottery, account for existing
// contributed campsites and display the participating owners accurately."
//
// Additional follow-up prompts were used to refine the review layout,
// editing restrictions, contributed campsite selection and removal,
// participant counts, navigation behavior, validation feedback, and
// saving states.
//
// Changes from the original implementation:
// - Consolidated lottery creation and editing into one reusable form.
// - Replaced the original two-page form with a sectioned scrollable layout.
// - Reused existing Camply components and MaterialTheme styling.
// - Replaced individual date pickers with the shared CamplyCalendar.
// - Added support for displaying and deselecting contributed campsites.
// - Added a read only review and confirmation step before saving.
// - Added a summary of campsites being removed when editing.
// - Added editing restriction feedback and disabled controls when locked.
// - Improved validation feedback and saving progress indication.
// - Organized the view into smaller reusable and documented composables.


/**
 * Reusable form for creating and editing campsite lotteries.
 * Supports single and multiple campsite selection, registration, booking
 * and stay periods, winner count, optional waitlist capacity and sharing.
 * A read only review step displays the proposed settings before saving.
 * US 02.04.01 through US 02.04.08.
 *
 * @param model Observable form state initialized before opening the screen.
 * @param controller Handles form actions, validation and saving.
 */
class LotteryCreateView(
    private val model: LotteryCreateModel,
    private val controller: LotteryCreateController
) {
    /**
     * Displays the lottery form using the shared Camply theme and components.
     * The caller initializes the form for creation or editing before opening it.
     * Form values are stored in the model and validation is handled by the models.
     * Reviewing does not write to Firestore; confirmation uses the existing controller.
     *
     * @param ownerId Firebase UID of the signed-in owner.
     * @param onDone Returns to the previous screen after saving or cancelling.
     * @param partnerCampsites Existing contributed campsites, used to display their names.
     */
    @Composable
    fun Display(
        ownerId: String,
        onDone: () -> Unit,
        partnerCampsites: List<Campsite> = emptyList()
    ) {
        val scope = rememberCoroutineScope()
        val existing = model.editingLottery
        val isEditing = model.isEditing
        val scrollState = rememberScrollState()
        val reviewScrollState = rememberScrollState()
        var reviewLottery by remember(ownerId, existing?.id) { mutableStateOf<Lottery?>(null) }
        var showErrors by remember(ownerId, existing?.id) { mutableStateOf(true) }
        var loading by remember(ownerId, existing?.id) { mutableStateOf(true) }
        var saving by remember(ownerId, existing?.id) { mutableStateOf(false) }

        // Load the owner's choices without resetting preselected or existing values.
        LaunchedEffect(ownerId, existing?.id) {
            loading = true
            try {
                controller.loadOwnedCampsites(ownerId)
            } finally {
                loading = false
            }
        }

        val locked = existing != null && !existing.canEdit(ownerId, LocalDate.now(ALBERTA))
        val enabled = !loading && !saving && !locked
        val hasContributors = existing?.hasContributingOwners() == true
        val ownedCampsites = model.ownedCampsites.filter { it.ownerId == ownerId }
        val reviewing = reviewLottery

        // Return to the form instead of triggering the caller's navigation back action.
        BackHandler(enabled = saving || (reviewing != null && model.savedId == null)) {
            if (!saving) reviewLottery = null
        }

        val title = when {
            model.savedId != null -> if (isEditing) "Edit lottery" else "Create lottery"
            reviewing != null -> if (isEditing) "Review changes" else "Review lottery"
            isEditing -> "Edit lottery"
            else -> "Create lottery"
        }
        CamplyScreen(title = title) {
            if (model.savedId != null) {
                CenteredMessage(
                    text = if (isEditing) "Lottery updated." else "Lottery created.",
                    actionLabel = "Back to lotteries",
                    onAction = onDone
                )
            } else if (reviewing != null) {
                Text(
                    "Review your settings before confirming. Nothing has been saved yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(16.dp))
                Column(
                    modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(reviewScrollState),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (locked) {
                        OrangeCard {
                            ErrorMessage("This lottery is no longer available for editing.")
                        }
                    }
                    LotteryFormSummary(
                        lottery = reviewing,
                        ownedCampsites = ownedCampsites,
                        partnerCampsites = partnerCampsites,
                        originalIds = existing?.campsiteIds.orEmpty()
                    )
                }
                Spacer(Modifier.height(12.dp))
                LotteryFormActions(
                    secondaryText = "Back to form",
                    primaryText = if (isEditing) "Save changes" else "Create lottery",
                    saving = saving,
                    canContinue = enabled,
                    primaryTag = "lottery_save_button",
                    onBack = { reviewLottery = null },
                    onContinue = {
                        if (!saving) {
                            // Do not confirm values that differ from those actually reviewed.
                            if (model.toLottery(ownerId) != reviewing) {
                                model.showError("The lottery form has changed. Please review it again.")
                                showErrors = true
                                reviewLottery = null
                                scope.launch { scrollState.scrollTo(0) }
                            } else {
                                saving = true
                                scope.launch {
                                    try {
                                        controller.saveLottery(ownerId)
                                    } finally {
                                        saving = false
                                    }
                                    if (model.savedId == null) {
                                        showErrors = true
                                        reviewLottery = null
                                        scrollState.scrollTo(0)
                                    }
                                }
                            }
                        }
                    }
                )
            } else {
                Text(
                    text = if (isEditing) "Update your lottery before registration begins."
                    else "Set up a lottery for one or more of your campsites.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "* Required fields",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(16.dp))

                // Scroll the form independently of the bottom actions.
                Column(
                    modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(scrollState),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (locked) {
                        OrangeCard {
                            ErrorMessage("This lottery is no longer available for editing.")
                        }
                    }

                    model.errorMessage?.takeIf { showErrors && it.isNotBlank() }?.let { message ->
                        OrangeCard(modifier = Modifier.testTag("lottery_form_errors")) {
                            LotteryFormSectionHeading("Check your lottery", "Review the following messages.")
                            Spacer(Modifier.height(12.dp))
                            message.lines().filter { it.isNotBlank() }.forEach {
                                ErrorMessage(it)
                                Spacer(Modifier.height(6.dp))
                            }
                        }
                    }

                    LotteryFormCampsitesSection(
                        ownedCampsites = ownedCampsites,
                        partnerCampsites = partnerCampsites,
                        selectedIds = model.selectedCampsiteIds.toList(),
                        originalIds = existing?.campsiteIds.orEmpty(),
                        loading = loading,
                        enabled = enabled,
                        onToggle = controller::onCampsiteSelected
                    )

                    LotteryFormDateSection(
                        title = "Registration period *",
                        subtitle = "When entrants can join the lottery waitlist. Winners are drawn after this period ends.",
                        dates = DateRange(model.registrationStart, model.registrationEnd),
                        enabled = enabled,
                        onConfirm = { dates ->
                            controller.onRegistrationStart(dates.from)
                            controller.onRegistrationEnd(dates.to)
                        }
                    )

                    LotteryFormDateSection(
                        title = "Booking period *",
                        subtitle = "When lottery winners can book their reservations.",
                        dates = DateRange(model.bookingStart, model.bookingEnd),
                        enabled = enabled,
                        onConfirm = { dates ->
                            controller.onBookingStart(dates.from)
                            controller.onBookingEnd(dates.to)
                        }
                    )

                    LotteryFormDateSection(
                        title = "Stay period *",
                        subtitle = "The physical stay dates winners can reserve within.",
                        dates = DateRange(model.stayFrom, model.stayTo),
                        enabled = enabled,
                        onConfirm = { dates ->
                            controller.onStayFrom(dates.from)
                            controller.onStayTo(dates.to)
                        }
                    )

                    LotteryFormSettingsSection(
                        winnerCount = model.winnerCount,
                        hasWaitlistCapacity = model.hasWaitlistCapacity,
                        waitlistCapacity = model.waitlistCapacity,
                        enabled = enabled,
                        onWinnerCountChange = controller::onWinnerCount,
                        onCapacityEnabledChange = controller::onHasWaitlistCapacityChanged,
                        onCapacityChange = controller::onWaitlistCapacityChanged
                    )

                    LotteryFormSharingSection(
                        shared = model.shared,
                        hasContributors = hasContributors,
                        enabled = enabled && !hasContributors,
                        onSharedChange = controller::onSharedChanged
                    )
                    Spacer(Modifier.height(4.dp))
                }

                Spacer(Modifier.height(12.dp))
                LotteryFormActions(
                    secondaryText = "Cancel",
                    primaryText = if (isEditing) "Review changes" else "Review lottery",
                    saving = saving,
                    canContinue = enabled,
                    primaryTag = "lottery_review_button",
                    onBack = onDone,
                    onContinue = {
                        val errors = model.validationCheck(ownerId, LocalDate.now(ALBERTA))
                        if (errors.isNotEmpty()) {
                            model.showError(errors.joinToString("\n"))
                            showErrors = true
                            scope.launch { scrollState.scrollTo(0) }
                        } else {
                            showErrors = false
                            reviewLottery = model.toLottery(ownerId)
                            scope.launch { reviewScrollState.scrollTo(0) }
                        }
                    }
                )
            }
        }

        if (saving) LotteryFormSavingDialog(isEditing = isEditing)
    }
}

/**
 * Displays the owner's campsite choices and any existing contributed campsites.
 * Existing contributed campsites can be deselected or restored by an eligible host.
 *
 * @param ownedCampsites Campsites available for selection by the current owner.
 * @param partnerCampsites Contributed campsite records used for display.
 * @param selectedIds Currently selected campsite IDs.
 * @param originalIds Campsites already included in the lottery before editing.
 * @param loading Whether the owner's campsites are being loaded.
 * @param enabled Whether the owner may change their selection.
 * @param onToggle Toggles a campsite selection using its document ID.
 */
@Composable
private fun LotteryFormCampsitesSection(
    ownedCampsites: List<Campsite>,
    partnerCampsites: List<Campsite>,
    selectedIds: List<String>,
    originalIds: List<String>,
    loading: Boolean,
    enabled: Boolean,
    onToggle: (String) -> Unit
) {
    OrangeCard {
        LotteryFormSectionHeading(
            title = "Campsites *",
            subtitle = "Select one or more campsites to include in this lottery."
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = "${selectedIds.size} selected",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(8.dp))

        if (loading) {
            CircularProgressIndicator(modifier = Modifier.size(24.dp))
        } else {
            if (ownedCampsites.isEmpty()) {
                Text("No owned campsites available.", style = MaterialTheme.typography.bodySmall)
            }

            // Keep the repository order stable while the owner toggles their selection.
            ownedCampsites.forEach { campsite ->
                val selected = campsite.id in selectedIds
                CamplySelectionButton(
                    text = campsite.name,
                    subtitle = if (selected) "Selected · ${campsite.location}" else campsite.location,
                    selected = selected,
                    onClick = { onToggle(campsite.id) },
                    enabled = enabled,
                    modifier = Modifier.fillMaxWidth().testTag("lottery_campsite_${campsite.id}")
                )
                Spacer(Modifier.height(8.dp))
            }

            val unavailableIds = selectedIds.filter { id -> ownedCampsites.none { it.id == id } }
            // Keep original contributions visible even after deselecting them.
            val contributedIds = originalIds.distinct().filter { id ->
                ownedCampsites.none { it.id == id }
            }
            val invalidSelections = unavailableIds.filterNot { it in originalIds }
            invalidSelections.forEach { id ->
                CamplySelectionButton(
                    text = "Unavailable campsite",
                    subtitle = "Remove selection ($id)",
                    selected = true,
                    onClick = { onToggle(id) },
                    enabled = enabled,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
            }
            if (contributedIds.isNotEmpty()) {
                HorizontalDivider()
                Spacer(Modifier.height(12.dp))
                Text("Other existing campsites", style = MaterialTheme.typography.titleSmall)
                Text(
                    "Deselect an existing campsite to remove it when changes are saved. Select it again to restore it.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                contributedIds.forEach { id ->
                    val campsite = partnerCampsites.firstOrNull { it.id == id }
                    val selected = id in selectedIds
                    Spacer(Modifier.height(8.dp))
                    CamplySelectionButton(
                        text = campsite?.name ?: "Campsite ($id)",
                        subtitle = if (selected) {
                            campsite?.let { "Included · ${it.location}" }
                                ?: "Included · details unavailable"
                        } else {
                            "Marked for removal"
                        },
                        selected = selected,
                        onClick = { onToggle(id) },
                        enabled = enabled,
                        modifier = Modifier.fillMaxWidth().testTag("lottery_contributed_campsite_$id")
                    )
                }
            }
        }
    }
}

/**
 * Displays one date range and opens the shared calendar to edit it.
 * The confirmed range is forwarded to the controller; dismissing changes nothing.
 *
 * @param title Heading of the date section.
 * @param subtitle Explanation of what the date range means.
 * @param dates Current date range from the form model.
 * @param enabled Whether the date range may be edited.
 * @param onConfirm Receives the confirmed date range.
 */
@Composable
private fun LotteryFormDateSection(
    title: String,
    subtitle: String,
    dates: DateRange,
    enabled: Boolean,
    onConfirm: (DateRange) -> Unit
) {
    var showCalendar by remember { mutableStateOf(false) }
    val hasDates = dates.from.isNotBlank() && dates.to.isNotBlank()

    OrangeCard {
        LotteryFormSectionHeading(title, subtitle)
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LotteryFormDateSummary("Start date", dates.from, Modifier.weight(1f))
            LotteryFormDateSummary("End date", dates.to, Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        SecondaryButton(
            text = if (hasDates) "Change dates" else "Select dates",
            enabled = enabled,
            onClick = { showCalendar = true }
        )
    }

    if (showCalendar && enabled) {
        Dialog(
            onDismissRequest = { showCalendar = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth().padding(horizontal = 20.dp),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LotteryFormSectionHeading(title.removeSuffix(" *"), "Select a start date and an end date.")
                    CamplyCalendar(
                        initialDates = dates,
                        onConfirm = { range ->
                            onConfirm(range)
                            showCalendar = false
                        }
                    )
                    SecondaryButton("Cancel", onClick = { showCalendar = false })
                }
            }
        }
    }
}

/**
 * Shows one endpoint of a selected date range.
 *
 * @param label Description of the date.
 * @param date Current ISO date, or empty if not selected.
 * @param modifier Modifier applied to the summary.
 */
@Composable
private fun LotteryFormDateSummary(label: String, date: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(date.ifBlank { "Not selected" }, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

/**
 * Displays the winner count and optional waitlist limit (US 02.04.05, US 02.04.07).
 *
 * @param winnerCount Current winner count input.
 * @param hasWaitlistCapacity Whether a limit is enabled.
 * @param waitlistCapacity Current capacity input.
 * @param enabled Whether the settings can be changed.
 * @param onWinnerCountChange Updates the winner count input.
 * @param onCapacityEnabledChange Toggles the optional waitlist limit.
 * @param onCapacityChange Updates the capacity input.
 */
@Composable
private fun LotteryFormSettingsSection(
    winnerCount: String,
    hasWaitlistCapacity: Boolean,
    waitlistCapacity: String,
    enabled: Boolean,
    onWinnerCountChange: (String) -> Unit,
    onCapacityEnabledChange: (Boolean) -> Unit,
    onCapacityChange: (String) -> Unit
) {
    OrangeCard {
        LotteryFormSectionHeading("Lottery settings", "Choose how many winners and entrants the lottery allows.")
        Spacer(Modifier.height(16.dp))
        CamplyTextField(
            value = winnerCount,
            onValueChange = onWinnerCountChange,
            label = "Number of winners *",
            enabled = enabled,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth().testTag("lottery_winner_count")
        )
        Spacer(Modifier.height(16.dp))
        HorizontalDivider()
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Limit waitlist capacity", style = MaterialTheme.typography.titleSmall)
                Text(
                    if (hasWaitlistCapacity) "Only a limited number of entrants may join."
                    else "Unlimited entrants may join the waitlist.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = hasWaitlistCapacity,
                onCheckedChange = onCapacityEnabledChange,
                enabled = enabled,
                modifier = Modifier.testTag("lottery_capacity_toggle")
            )
        }
        if (hasWaitlistCapacity) {
            Spacer(Modifier.height(12.dp))
            CamplyTextField(
                value = waitlistCapacity,
                onValueChange = onCapacityChange,
                label = "Maximum entrants *",
                placeholder = "e.g. 50",
                enabled = enabled,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth().testTag("lottery_waitlist_capacity")
            )
        }
    }
}

/**
 * Displays the shared lottery option (US 02.04.08).
 * Sharing cannot be disabled while another owner participates.
 *
 * @param shared Whether the lottery allows contributions.
 * @param hasContributors Whether another owner already participates.
 * @param enabled Whether the sharing setting can be changed.
 * @param onSharedChange Updates the sharing setting.
 */
@Composable
private fun LotteryFormSharingSection(
    shared: Boolean,
    hasContributors: Boolean,
    enabled: Boolean,
    onSharedChange: (Boolean) -> Unit
) {
    OrangeCard {
        LotteryFormSectionHeading("Shared lottery", "Optionally allow other campsite owners to participate.")
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Allow other owners to participate", style = MaterialTheme.typography.titleSmall)
                Text(
                    "Participating campsites share the same lottery settings and waitlist.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(checked = shared, onCheckedChange = onSharedChange, enabled = enabled)
        }
        if (hasContributors) {
            Spacer(Modifier.height(12.dp))
            Text(
                "Sharing cannot be disabled in this edit while other owners are already participating. Changes require at least two calendar days of notice before registration starts.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Displays the proposed lottery settings for confirmation without changing the model.
 * Uses selected document IDs as the source of truth, including contributed campsites.
 * Displays removed campsites and derives the proposed participant count from the remaining campsite records.
 *
 * @param lottery Validated proposal constructed from the current form.
 * @param ownedCampsites Campsites belonging to the host, used to resolve selected IDs.
 * @param partnerCampsites Existing contributed campsite records supplied by the caller.
 * @param originalIds Campsite IDs included before editing began.
 */
@Composable
private fun LotteryFormSummary(
    lottery: Lottery,
    ownedCampsites: List<Campsite>,
    partnerCampsites: List<Campsite>,
    originalIds: List<String>
) {
    val selectedIds = lottery.campsiteIds.distinct()
    val removedIds = originalIds.distinct().filterNot { it in selectedIds }
    val ownedById = ownedCampsites.associateBy { it.id }
    val partnersById = partnerCampsites.associateBy { it.id }
    val ownIds = selectedIds.filter { it in ownedById }
    val contributedIds = selectedIds.filter { it !in ownedById && it in partnersById }
    val unresolvedIds = selectedIds.filter { it !in ownedById && it !in partnersById }
    val contributorOwnerIds = contributedIds.mapNotNull { partnersById[it]?.ownerId }
    val contributorCount = if (
        unresolvedIds.isNotEmpty() || contributorOwnerIds.size != contributedIds.size ||
        contributorOwnerIds.any { it.isBlank() }
    ) {
        "Unavailable"
    } else {
        contributorOwnerIds.filter { it != lottery.ownerId }.distinct().size.toString()
    }

    OrangeCard(modifier = Modifier.testTag("lottery_review_campsites")) {
        LotteryFormSectionHeading("Campsites", "${selectedIds.size} selected for this lottery.")
        if (ownIds.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            Text("Your campsites", style = MaterialTheme.typography.titleSmall)
            ownIds.forEach { id ->
                Spacer(Modifier.height(8.dp))
                LotteryReviewCampsite(id, ownedById[id], "Owned by you")
            }
        }
        if (contributedIds.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            HorizontalDivider()
            Spacer(Modifier.height(12.dp))
            Text("Contributed campsites", style = MaterialTheme.typography.titleSmall)
            contributedIds.forEach { id ->
                Spacer(Modifier.height(8.dp))
                LotteryReviewCampsite(id, partnersById[id], "Contributed by another owner")
            }
        }
        if (unresolvedIds.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            Text("Other existing selections", style = MaterialTheme.typography.titleSmall)
            unresolvedIds.forEach { id ->
                Spacer(Modifier.height(8.dp))
                LotteryReviewCampsite(id, null, "Campsite details unavailable")
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "These campsite IDs are still included in the proposed lottery.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (removedIds.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            HorizontalDivider()
            Spacer(Modifier.height(12.dp))
            Text(
                "Campsites being removed",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.error
            )
            removedIds.forEach { id ->
                Spacer(Modifier.height(8.dp))
                LotteryReviewCampsite(
                    id = id,
                    campsite = ownedById[id] ?: partnersById[id],
                    participation = "Removed when changes are saved"
                )
            }
        }
    }

    OrangeCard {
        LotteryFormSectionHeading("Lottery dates", "Registration, booking and physical stay periods.")
        Spacer(Modifier.height(12.dp))
        LotteryReviewDateRange("Registration period", lottery.registrationStart, lottery.registrationEnd)
        Spacer(Modifier.height(12.dp))
        HorizontalDivider()
        Spacer(Modifier.height(12.dp))
        LotteryReviewDateRange("Booking period", lottery.bookingStart, lottery.bookingEnd)
        Spacer(Modifier.height(12.dp))
        HorizontalDivider()
        Spacer(Modifier.height(12.dp))
        LotteryReviewDateRange("Stay period", lottery.lotteryStart, lottery.lotteryEnd)
    }

    OrangeCard {
        LotteryFormSectionHeading("Lottery settings", "Winner count and waitlist capacity.")
        Spacer(Modifier.height(12.dp))
        LotteryReviewValue("Number of winners", lottery.numberOfWinners.toString())
        Spacer(Modifier.height(12.dp))
        LotteryReviewValue(
            "Waitlist capacity",
            lottery.waitlistCapacity?.let { "$it entrants" } ?: "Unlimited"
        )
        Spacer(Modifier.height(12.dp))
        HorizontalDivider()
        Spacer(Modifier.height(12.dp))
        LotteryReviewValue("Shared lottery", if (lottery.shared) "Enabled" else "Disabled")
        if (lottery.shared) {
            Spacer(Modifier.height(8.dp))
            LotteryReviewValue("Other participating owners", contributorCount)
            Spacer(Modifier.height(8.dp))
            Text(
                "Other owners can contribute campsites before registration begins. All selected campsites share these settings and the same waitlist.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    OrangeCard {
        LotteryFormSectionHeading("Before you confirm", "Make sure your dates and settings are correct.")
        Spacer(Modifier.height(8.dp))
        Text(
            "Lottery settings become locked once registration begins.",
            style = MaterialTheme.typography.bodyMedium
        )
        if (lottery.hasContributingOwners()) {
            Spacer(Modifier.height(8.dp))
            Text(
                "Changes require at least two calendar days of notice before registration starts, including removal of contributed campsites.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Displays the name, location and participation type of a selected campsite.
 *
 * @param id Selected campsite document ID, used if the record is unavailable.
 * @param campsite Resolved campsite record, or null if it has not been loaded.
 * @param participation Description of the campsite's participation in the lottery.
 */
@Composable
private fun LotteryReviewCampsite(id: String, campsite: Campsite?, participation: String) {
    Text(campsite?.name?.ifBlank { "Campsite ($id)" } ?: "Campsite ($id)",
        style = MaterialTheme.typography.titleSmall)
    if (!campsite?.location.isNullOrBlank()) {
        Text(campsite.location, style = MaterialTheme.typography.bodyMedium)
    }
    Text(participation, style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant)
}

/**
 * Displays both endpoints of a reviewed date range in a readable format.
 *
 * @param label Description of the date range.
 * @param from Inclusive start date in YYYY-MM-DD format.
 * @param to Inclusive end date in YYYY-MM-DD format.
 */
@Composable
private fun LotteryReviewDateRange(label: String, from: String, to: String) {
    Text(label, style = MaterialTheme.typography.titleSmall)
    Spacer(Modifier.height(4.dp))
    Text("${formatLotteryReviewDate(from)} – ${formatLotteryReviewDate(to)}",
        style = MaterialTheme.typography.bodyMedium)
}

/**
 * Formats an ISO calendar date for display without changing the stored value.
 * The review is opened only after model validation has succeeded.
 *
 * @param date Validated ISO date.
 * @return Readable calendar date, including its year.
 */
private fun formatLotteryReviewDate(date: String): String =
    LocalDate.parse(date).format(DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.CANADA))

/**
 * Displays a label and its corresponding reviewed value.
 *
 * @param label Description of the setting.
 * @param value Proposed value displayed to the owner.
 */
@Composable
private fun LotteryReviewValue(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        Text(value, style = MaterialTheme.typography.titleSmall)
    }
}

/**
 * Displays a section heading and supporting instruction inside a Camply card.
 *
 * @param title Section heading.
 * @param subtitle Supporting instruction.
 */
@Composable
private fun LotteryFormSectionHeading(title: String, subtitle: String) {
    Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
    Spacer(Modifier.height(4.dp))
    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

/**
 * Displays fixed navigation and confirmation actions below the current step.
 *
 * @param secondaryText Label for the cancel or back action.
 * @param primaryText Label for the review or confirmation action.
 * @param saving Whether a save is currently in progress.
 * @param canContinue Whether the primary action is available.
 * @param primaryTag Test tag identifying the primary action for this step.
 * @param onBack Leaves the form or returns from the review without saving.
 * @param onContinue Opens the review or confirms the save.
 */
@Composable
private fun LotteryFormActions(
    secondaryText: String,
    primaryText: String,
    saving: Boolean,
    canContinue: Boolean,
    primaryTag: String,
    onBack: () -> Unit,
    onContinue: () -> Unit
) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        SecondaryButton(secondaryText, onClick = onBack, enabled = !saving, modifier = Modifier.weight(1f))
        PrimaryButton(
            text = primaryText,
            onClick = onContinue,
            enabled = canContinue,
            modifier = Modifier.weight(1f).testTag(primaryTag)
        )
    }
}

/**
 * Blocks form interactions until the save operation completes.
 *
 * @param isEditing Whether the existing lottery is being updated.
 */
@Composable
private fun LotteryFormSavingDialog(isEditing: Boolean) {
    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth().testTag("saving_lottery_dialog"),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier.padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CircularProgressIndicator(modifier = Modifier.size(44.dp))
                Text(
                    if (isEditing) "Saving changes…" else "Creating lottery…",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    "Please keep this screen open while your lottery is saved.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}