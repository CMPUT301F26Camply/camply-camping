package com.example.camply.reservations.view

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.camply.campsite.model.Campsite
import com.example.camply.campsite.model.DateRange
import com.example.camply.reservations.controller.ReservationBookingController
import com.example.camply.reservations.model.Reservation
import com.example.camply.reservations.model.ReservationBookingModel
import com.example.camply.shared.view.CamplyCalendar
import com.example.camply.shared.view.CamplyScreen
import com.example.camply.shared.view.CenteredMessage
import com.example.camply.shared.view.ErrorMessage
import com.example.camply.shared.view.OrangeCard
import com.example.camply.shared.view.PrimaryButton
import com.example.camply.shared.view.SecondaryButton
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

// ReservationBookingView.kt - Reservation Booking UI Redesign
//
// Contributor: Filip Kosmajac (fkosmajac)
// AI Assistance Reference:
// OpenAI ChatGPT (GPT-6.2)
// https://chatgpt.com/
//
// Purpose of AI assistance:
// Substantial AI assistance was used to redesign the reservation booking interface
// to match the updated Camply theme, replace manual date entry with the existing
// CamplyCalendar, and improve availability feedback, policy acknowledgement and confirmation.
//
// Starting Prompt:
// "Can you help me redesign ReservationBookingView.kt to match the updated Camply
// theme and reusable UI components? Look at the structure and design of my other
// redesigned screens, particularly the campsite and lottery forms, and maintain
// a consistent appearance throughout the application. I want to replace the
// existing manual start and end date inputs with our reusable CamplyCalendar
// component, allowing lottery winners to select their entire stay within one
// interactive calendar. The calendar should restrict date selection to the lottery's
// stay period and display existing confirmed reservations for the selected campsite
// as blocked dates. Retrieve the blocked dates through the controller's getBlockedDates
// function rather than introducing additional repository logic into the view.
// I want the screen organized into clear sections displaying the campsite
// information, permitted stay period, selected reservation dates, campsite rules
// and cancellation policy. Automatically validate the selected dates when the
// user confirms their calendar selection instead of requiring a separate Check
// Dates button. Include appropriate loading indicators, error feedback and
// retry options when retrieving availability."

/**
 * Displays the reservation booking form for an eligible lottery winner.
 *
 * @param model Observable state for validation and reservation confirmation.
 * @param controller Retrieves blocked dates, validates selections and saves reservations.
 */
class ReservationBookingView(
    private val model: ReservationBookingModel,
    private val controller: ReservationBookingController
) {
    /**
     * Displays the selected campsite, permitted stay dates, policies and booking actions.
     * Calendar selections are checked by the controller before confirmation.
     *
     * @param campsite The campsite being reserved.
     * @param entrantId Firebase UID of the entrant making the reservation.
     * @param lotteryId The lottery awarding the winning opportunity.
     * @param lotteryStayDates The permitted stay period for that lottery.
     * @param onBack Returns to the previous screen.
     */
    @Composable
    fun Display(
        campsite: Campsite,
        entrantId: String,
        lotteryId: String,
        lotteryStayDates: DateRange?,
        onBack: () -> Unit
    ) {
        val scope = rememberCoroutineScope()
        var selectedDates by remember(campsite.id, lotteryId, entrantId) { mutableStateOf(DateRange()) }
        var checkedDates by remember(campsite.id, lotteryId, entrantId) { mutableStateOf<DateRange?>(null) }
        var rulesAcknowledged by remember(campsite.id, lotteryId, entrantId) { mutableStateOf(false) }
        var showCalendar by remember(campsite.id, lotteryId, entrantId) { mutableStateOf(false) }
        var checking by remember(campsite.id, lotteryId, entrantId) { mutableStateOf(false) }
        var saving by remember(campsite.id, lotteryId, entrantId) { mutableStateOf(false) }
        var initialized by remember(campsite.id, lotteryId, entrantId) { mutableStateOf(false) }

        LaunchedEffect(campsite.id, lotteryId, entrantId) {
            controller.resetBooking()
            initialized = true
        }

        val allowedDates = lotteryStayDates?.takeIf { isValidBookingRange(it) }
        val busy = !initialized || model.isLoading || checking || saving || showCalendar
        val validSelection = checkedDates == selectedDates && model.datesValid &&
                allowedDates?.covers(selectedDates.from, selectedDates.to) == true
        val confirmed = initialized && model.reservationConfirmed
        val canConfirm = !busy && !confirmed && allowedDates != null &&
                validSelection && rulesAcknowledged && campsite.rules.isNotBlank()

        BackHandler(enabled = checking || saving) { }

        CamplyScreen(title = "Book Campsite") {
            if (confirmed) {
                CenteredMessage(
                    text = "Reservation confirmed! You can view it in My Reservations.",
                    actionLabel = "Back",
                    onAction = onBack
                )
            } else {
                Text(
                    "Choose your stay and review the campsite policies before confirming.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(16.dp))

                Column(
                    modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    BookingCampsiteSection(campsite, allowedDates)
                    BookingDatesSection(
                        dates = selectedDates,
                        enabled = !busy && allowedDates != null,
                        checking = checking,
                        datesValid = validSelection,
                        errorMessage = if (initialized) model.errorMessage else null,
                        onSelectDates = { showCalendar = true }
                    )
                    BookingPoliciesSection(
                        campsite = campsite,
                        acknowledged = rulesAcknowledged,
                        enabled = !busy,
                        onAcknowledged = { rulesAcknowledged = it }
                    )
                }

                Spacer(Modifier.height(12.dp))
                PrimaryButton(
                    text = "Confirm Reservation",
                    enabled = canConfirm,
                    modifier = Modifier.testTag("booking_confirm_button"),
                    onClick = {
                        if (canConfirm && !saving) {
                            val reservation = Reservation(
                                entrantId = entrantId,
                                campsiteId = campsite.id,
                                lotteryId = lotteryId,
                                dates = selectedDates,
                                rulesAcknowledged = rulesAcknowledged
                            )
                            saving = true
                            scope.launch {
                                try {
                                    controller.confirmReservation(campsite, reservation)
                                } finally {
                                    saving = false
                                }
                            }
                        }
                    }
                )
                Spacer(Modifier.height(8.dp))
                SecondaryButton("Back", onClick = onBack, enabled = !busy)
            }
        }

        if (showCalendar && allowedDates != null && !confirmed) {
            BookingCalendarDialog(
                campsiteId = campsite.id,
                initialDates = selectedDates,
                allowedDates = allowedDates,
                loadBlockedDates = controller::getBlockedDates,
                onDismiss = { showCalendar = false },
                onConfirm = { dates ->
                    showCalendar = false
                    selectedDates = dates
                    checkedDates = null
                    checking = true
                    scope.launch {
                        try {
                            controller.checkDates(campsite, dates, lotteryId)
                            checkedDates = dates
                        } finally {
                            checking = false
                        }
                    }
                }
            )
        }

        if (saving) BookingSavingDialog()
    }
}

/**
 * Displays the campsite information and the lottery's permitted stay period.
 *
 * @param campsite The campsite being reserved.
 * @param allowedDates Valid permitted stay dates, or null if unavailable.
 */
@Composable
private fun BookingCampsiteSection(campsite: Campsite, allowedDates: DateRange?) {
    OrangeCard {
        BookingSectionHeading(campsite.name.ifBlank { "Campsite" }, campsite.location)
        Spacer(Modifier.height(12.dp))
        HorizontalDivider()
        Spacer(Modifier.height(12.dp))
        Text("Available lottery stay dates", style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(4.dp))
        if (allowedDates == null) {
            ErrorMessage("Lottery stay dates could not be loaded.")
        } else {
            Text(
                "${formatBookingDate(allowedDates.from)} – ${formatBookingDate(allowedDates.to)}",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.testTag("booking_allowed_dates")
            )
        }
    }
}

/**
 * Displays selected stay dates and the controller's latest availability result.
 *
 * @param dates Currently selected reservation dates.
 * @param enabled Whether the calendar can be opened.
 * @param checking Whether date validation is in progress.
 * @param datesValid Whether the current selection passed validation.
 * @param errorMessage Latest booking or availability error.
 * @param onSelectDates Opens the reservation calendar.
 */
@Composable
private fun BookingDatesSection(
    dates: DateRange,
    enabled: Boolean,
    checking: Boolean,
    datesValid: Boolean,
    errorMessage: String?,
    onSelectDates: () -> Unit
) {
    OrangeCard {
        BookingSectionHeading("Reservation dates", "Select a stay within your lottery's permitted dates.")
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            BookingDateSummary("Start date", dates.from, Modifier.weight(1f))
            BookingDateSummary("End date", dates.to, Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        SecondaryButton(
            text = if (dates.from.isBlank()) "Select dates" else "Change dates",
            onClick = onSelectDates,
            enabled = enabled,
            modifier = Modifier.testTag("booking_select_dates")
        )
        when {
            checking -> {
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp))
                    Text("Checking availability…", style = MaterialTheme.typography.bodySmall)
                }
            }
            errorMessage != null -> {
                Spacer(Modifier.height(12.dp))
                ErrorMessage(errorMessage)
            }
            datesValid -> {
                Spacer(Modifier.height(12.dp))
                Text(
                    "Selected dates are available. Reservation is not yet confirmed.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

/**
 * Displays a single selected date using the shared theme.
 *
 * @param label Description of the selected date.
 * @param date ISO date, or empty when no date is selected.
 * @param modifier Modifier applied to the summary.
 */
@Composable
private fun BookingDateSummary(label: String, date: String, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(formatBookingDate(date), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

/**
 * Displays campsite rules, cancellation policies and the required acknowledgement.
 *
 * @param campsite The campsite whose policies are displayed.
 * @param acknowledged Whether the entrant has acknowledged the policies.
 * @param enabled Whether the acknowledgement can be changed.
 * @param onAcknowledged Updates the acknowledgement.
 */
@Composable
private fun BookingPoliciesSection(
    campsite: Campsite,
    acknowledged: Boolean,
    enabled: Boolean,
    onAcknowledged: (Boolean) -> Unit
) {
    OrangeCard {
        BookingSectionHeading("Campsite Rules & Policies", "Review the following before making a reservation.")
        Spacer(Modifier.height(12.dp))
        Text("Campsite rules", style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(4.dp))
        Text(campsite.rules.ifBlank { "Campsite rules are not available." }, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(12.dp))
        HorizontalDivider()
        Spacer(Modifier.height(12.dp))
        Text("Cancellation policy", style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(4.dp))
        Text(campsite.cancellationPolicy.ifBlank { "Cancellation policy is not available." }, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(12.dp))
        HorizontalDivider()
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = acknowledged,
                onCheckedChange = onAcknowledged,
                enabled = enabled && campsite.rules.isNotBlank(),
                modifier = Modifier.testTag("booking_rules_checkbox")
            )
            Text(
                "I have read and agree to the campsite rules and policies.",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

/**
 * Loads fresh blocked dates each time the calendar opens and presents the shared calendar.
 * A failed availability query must be retried before dates can be selected.
 *
 * @param campsiteId Document ID of the campsite being reserved.
 * @param initialDates Previously confirmed calendar selection.
 * @param allowedDates The lottery's permitted stay period.
 * @param loadBlockedDates Controller callback for confirmed reservation ranges.
 * @param onDismiss Closes the calendar without changing the selection.
 * @param onConfirm Receives the newly selected date range.
 */
@Composable
private fun BookingCalendarDialog(
    campsiteId: String,
    initialDates: DateRange,
    allowedDates: DateRange,
    loadBlockedDates: suspend (String) -> List<DateRange>,
    onDismiss: () -> Unit,
    onConfirm: (DateRange) -> Unit
) {
    var blockedDates by remember(campsiteId) { mutableStateOf<List<DateRange>?>(null) }
    var errorMessage by remember(campsiteId) { mutableStateOf<String?>(null) }
    var retry by remember(campsiteId) { mutableStateOf(0) }

    LaunchedEffect(campsiteId, retry) {
        blockedDates = null
        errorMessage = null
        try {
            blockedDates = loadBlockedDates(campsiteId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            errorMessage = "Could not load campsite availability. Please try again."
        }
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth().padding(horizontal = 20.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BookingSectionHeading("Select your stay", "Choose start and end dates within the lottery stay period.")
                val loadedDates = blockedDates
                when {
                    errorMessage != null -> {
                        ErrorMessage(errorMessage.orEmpty())
                        PrimaryButton("Retry", onClick = { errorMessage = null; retry++ })
                    }
                    loadedDates == null -> {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp))
                            Text("Loading campsite availability…")
                        }
                    }
                    else -> {
                        CamplyCalendar(
                            initialDates = initialDates,
                            allowedDates = listOf(allowedDates),
                            blockedDates = loadedDates,
                            fromLabel = "Start date",
                            toLabel = "End date",
                            onConfirm = onConfirm
                        )
                        BookingCalendarLegend()
                        Text(
                            "Both start and end dates are included in the reservation.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                SecondaryButton("Cancel", onClick = onDismiss)
            }
        }
    }
}

/** Displays the same availability colors used by CamplyCalendar. */
@Composable
private fun BookingCalendarLegend() {
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        BookingLegendItem("Selected", colors.primary)
        BookingLegendItem("Already reserved", colors.errorContainer)
        BookingLegendItem("Outside permitted stay period", colors.onSurface.copy(alpha = 0.30f))
    }
}

/**
 * Displays an availability legend entry.
 *
 * @param label Description of the date state.
 * @param color Color representing that state in the calendar.
 */
@Composable
private fun BookingLegendItem(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.size(14.dp).background(color, RoundedCornerShape(4.dp)))
        Text(label, style = MaterialTheme.typography.bodySmall)
    }
}

/**
 * Displays a consistent section heading and supporting text.
 *
 * @param title The section title.
 * @param subtitle Supporting information for the section.
 */
@Composable
private fun BookingSectionHeading(title: String, subtitle: String) {
    Text(title, style = MaterialTheme.typography.titleMedium)
    if (subtitle.isNotBlank()) {
        Spacer(Modifier.height(4.dp))
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Displays a non-dismissible dialog while the reservation is being confirmed. */
@Composable
private fun BookingSavingDialog() {
    Dialog(onDismissRequest = {}, properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)) {
        Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 6.dp) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(24.dp).testTag("booking_saving_dialog"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CircularProgressIndicator(modifier = Modifier.size(44.dp))
                Text("Confirming reservation…", style = MaterialTheme.typography.titleMedium)
                Text("Please keep this screen open.", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

/**
 * Checks whether a supplied stay period can be displayed by the calendar.
 * This is a presentation guard; the controller remains responsible for booking validation.
 *
 * @param dates The supplied lottery stay period.
 * @return True if both dates are canonical ISO dates in chronological order.
 */
private fun isValidBookingRange(dates: DateRange): Boolean = runCatching {
    val from = LocalDate.parse(dates.from)
    val to = LocalDate.parse(dates.to)
    from.toString() == dates.from && to.toString() == dates.to && !from.isAfter(to)
}.getOrDefault(false)

/**
 * Formats an ISO date for presentation without modifying the stored date.
 *
 * @param date ISO date, or an empty string for an unselected date.
 * @return The readable date or the original value if it cannot be formatted.
 */
private fun formatBookingDate(date: String): String = if (date.isBlank()) {
    "Not selected"
} else {
    runCatching {
        LocalDate.parse(date).format(DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.CANADA))
    }.getOrDefault(date)
}
