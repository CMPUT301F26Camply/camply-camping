package com.example.camply

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.camply.campsite.controller.CampsiteBrowseController
import com.example.camply.campsite.controller.CampsiteDetailController
import com.example.camply.campsite.controller.CampsiteRemovalController
import com.example.camply.campsite.controller.QRcodeScannerController
import com.example.camply.campsite.model.Campsite
import com.example.camply.campsite.model.CampsiteBrowseModel
import com.example.camply.campsite.model.CampsiteDetailModel
import com.example.camply.campsite.model.CampsiteRemovalModel
import com.example.camply.campsite.model.DateRange
import com.example.camply.campsite.model.FirestoreCampsiteRemovalRepository
import com.example.camply.campsite.model.FirestoreCampsiteRepository
import com.example.camply.campsite.model.QRcodeScannerModel
import com.example.camply.campsite.view.CampsiteBrowseView
import com.example.camply.campsite.view.CampsiteDetailView
import com.example.camply.lottery.controller.CampsiteLotteryController
import com.example.camply.lottery.controller.EntrantLotteryController
import com.example.camply.lottery.controller.LotteryBookingController
import com.example.camply.lottery.controller.LotteryOpportunityController
import com.example.camply.lottery.controller.LotteryCreateController
import com.example.camply.lottery.controller.OwnerWaitlistController
import com.example.camply.lottery.model.CampsiteLotteryModel
import com.example.camply.lottery.model.EntrantLotteryModel
import com.example.camply.lottery.model.Lottery
import com.example.camply.lottery.model.LotteryBookingModel
import com.example.camply.lottery.model.LotteryOpportunityModel
import com.example.camply.lottery.model.LotteryCreateModel
import com.example.camply.lottery.model.OwnerWaitlistModel
import com.example.camply.lottery.repository.FirestoreLotteryEntryRepository
import com.example.camply.lottery.repository.FirestoreLotteryDrawRepository
import com.example.camply.lottery.repository.FirestoreLotteryRepository
import com.example.camply.lottery.repository.FirestoreOwnerWaitlistRepository
import com.example.camply.lottery.repository.FirestoreWaitingListRepository
import com.example.camply.lottery.service.LotteryDrawService
import com.example.camply.lottery.view.CampsiteLotteryView
import com.example.camply.lottery.view.EntrantLotteryView
import com.example.camply.lottery.view.LotteryOpportunityView
import com.example.camply.lottery.view.LotteryCampsiteChoiceView
import com.example.camply.lottery.view.LotteryCreateView
import com.example.camply.lottery.view.OwnerWaitlistView
import com.example.camply.messaging.repository.FirestoreConversationRepository
import com.example.camply.messaging.model.ConversationRole
import com.example.camply.messaging.view.InboxView
import com.example.camply.messaging.view.MessageLogView
import com.example.camply.notification.controller.NotificationsController
import com.example.camply.notification.model.NotificationsModel
import com.example.camply.notification.repository.FirestoreNotificationLogRepository
import com.example.camply.notification.repository.FirestoreNotificationRepository
import com.example.camply.notification.repository.FirestoreRecipientNameRepository
import com.example.camply.notification.service.NotificationService
import com.example.camply.notification.view.NotificationsView
import com.example.camply.reservations.controller.ActiveReservationsController
import com.example.camply.reservations.controller.OwnerReservationsController
import com.example.camply.reservations.controller.ReservationBookingController
import com.example.camply.reservations.model.ActiveReservationsModel
import com.example.camply.reservations.model.OwnerReservationsModel
import com.example.camply.reservations.model.ReservationBookingModel
import com.example.camply.reservations.model.ReservationStatus
import com.example.camply.reservations.repository.FirestoreReservationRepository
import com.example.camply.reservations.service.BookingService
import com.example.camply.reservations.view.ActiveReservationsView
import com.example.camply.reservations.view.OwnerReservationsView
import com.example.camply.reservations.view.ReservationBookingView
import com.example.camply.review.controller.CampsiteFeedbackController
import com.example.camply.review.model.CampsiteFeedbackModel
import com.example.camply.review.repository.FirestoreFeedbackRepository
import com.example.camply.review.view.CampsiteFeedbackView
import com.example.camply.settings.controller.SettingsController
import com.example.camply.settings.model.SettingsModel
import com.example.camply.settings.view.SettingsView
import com.example.camply.shared.navigation.controller.NavigationController
import com.example.camply.shared.navigation.model.NavigationModel
import com.example.camply.shared.navigation.model.Screen
import com.example.camply.shared.navigation.view.CamplyBottomNavBar
import com.example.camply.shared.view.ErrorView
import com.example.camply.shared.view.LoadingView
import com.example.camply.user.controller.OwnerController
import com.example.camply.user.controller.UserController
import com.example.camply.user.model.CampsiteOwnerUser
import com.example.camply.user.model.AdminModel
import com.example.camply.user.model.UserModel
import com.example.camply.campsite.view.CampsiteFormView
import com.example.camply.user.model.AdminUser
import com.example.camply.user.model.RoleViewSelection
import com.example.camply.user.model.User
import com.example.camply.user.repository.UserRepository
import com.example.camply.user.view.CampsiteListView
import com.example.camply.user.view.RoleTabsView
import com.example.camply.user.view.UserProfileView
import com.example.camply.user.view.UserSignUpView
import kotlinx.coroutines.launch
import com.example.camply.user.controller.AdminController
import com.example.camply.user.controller.AdminPanelController
import com.example.camply.user.controller.AdminProfileController
import com.example.camply.user.model.AdminPanelModel
import com.example.camply.user.model.AdminProfileModel
import com.example.camply.user.view.AdminCampsiteBrowseView
import com.example.camply.user.view.AdminPanelView
import com.example.camply.user.view.AdminProfileBrowseView
import com.example.camply.lottery.controller.UpdateLotteryController
import com.example.camply.lottery.model.UpdateLotteryModel
import com.example.camply.lottery.view.UpdateLotteryView
import com.example.camply.user.controller.ProfileRemovalController
import com.example.camply.user.model.ProfileRemovalModel
import com.example.camply.user.repository.FirestoreProfileRemovalRepository
import com.example.camply.user.controller.AdminImageBrowseController
import com.example.camply.user.controller.AdminImageRemovalController
import com.example.camply.review.controller.AdminReviewController
import com.example.camply.review.model.AdminReviewModel
import com.example.camply.review.repository.FirestoreAdminReviewRepository
import com.example.camply.review.view.AdminReviewsView
import com.example.camply.review.controller.AdminRatingController
import com.example.camply.review.model.AdminRatingModel
import com.example.camply.review.repository.FirestoreAdminRatingRepository
import com.example.camply.review.view.AdminRatingsView
import com.example.camply.user.repository.FirestoreAdminImageRepository
import com.example.camply.user.model.AdminImageBrowseModel
import com.example.camply.user.view.AdminImageBrowseView
import com.example.camply.lottery.controller.SharedLotteryController
import com.example.camply.lottery.model.SharedLotteryModel
import com.example.camply.lottery.view.SharedLotteryView
import com.example.camply.notification.controller.NotificationPreferenceController
import com.example.camply.notification.model.NotificationPreferenceModel
import com.example.camply.notification.repository.FirestoreNotificationPreferenceRepository
import com.example.camply.notification.view.NotificationPreferenceView
import com.example.camply.campsite.view.QRcodeScannerView
import com.example.camply.lottery.model.LotteryStatus
import com.example.camply.shared.view.SecondaryButton

/**
 * Displays the Camply application and manages its startup screens
 * Shows the loading screen, signup screen, main application, or
 * error screen depending on the current user state.
 */
@Composable
fun CamplyApp() {

    // Create and retain the user model, controller, and user views.
    val userModel = remember { UserModel() }
    val userController = remember { UserController(userModel) }
    val userSignUpView = remember { UserSignUpView() }
    val userProfileView = remember { UserProfileView() }

    // Create and retain the navigation components.
    val navigationModel = remember { NavigationModel() }
    val navigationController = remember { NavigationController(navigationModel) }
    val bottomNavBar = remember { CamplyBottomNavBar(navigationModel, navigationController) }
    val loadingView = remember { LoadingView() }
    val errorView = remember { ErrorView() }

    // Create and retain the campsite discovery components (phase 2B).
    val campsiteRepository = remember { FirestoreCampsiteRepository() }
    val waitingListRepository = remember { FirestoreWaitingListRepository() }
    val campsiteBrowseModel = remember { CampsiteBrowseModel() }
    val campsiteBrowseController = remember { CampsiteBrowseController(campsiteBrowseModel, campsiteRepository) }
    val campsiteBrowseView = remember { CampsiteBrowseView(campsiteBrowseModel, campsiteBrowseController) }
    val campsiteDetailModel = remember { CampsiteDetailModel() }
    val campsiteDetailController = remember { CampsiteDetailController(campsiteDetailModel, campsiteRepository) }
    val campsiteDetailView = remember { CampsiteDetailView(campsiteDetailModel, campsiteDetailController) }

    // QR code scanner for entrant US 01.12.01
    var showQrScanner by remember { mutableStateOf(false) }
    val qrScannerModel = remember { QRcodeScannerModel() }
    val qrScannerController = remember {
        QRcodeScannerController(qrScannerModel) { id -> campsiteRepository.getCampsite(id) != null }
    }
    val qrScannerView = remember { QRcodeScannerView() }

    // Owner lottery registration (now editing enabled). US 02.04.01, US 02.04.02, 02.04.03, 02.04.04, 02.04.05, 02.04.06
    val lotteryCreateModel = remember { LotteryCreateModel() }
    val lotteryRepository = remember { FirestoreLotteryRepository() }
    val lotteryDrawService = remember {
        LotteryDrawService(
            FirestoreLotteryDrawRepository(),
            NotificationService(FirestoreNotificationRepository())
        )
    }
    val lotteryCreateController = remember {
        LotteryCreateController(lotteryCreateModel, lotteryRepository, campsiteRepository)
    }
    val lotteryCreateView = remember {
        LotteryCreateView(lotteryCreateModel, lotteryCreateController)
    }

    val updateLotteryModel = remember { UpdateLotteryModel() }
    val updateLotteryController = remember {
        UpdateLotteryController(updateLotteryModel, lotteryRepository, campsiteRepository)
    }
    val updateLotteryView = remember { UpdateLotteryView(updateLotteryModel, updateLotteryController) }
    var ownerEditingLottery by remember { mutableStateOf(false) }

    // Shared lotteries that other owners can add their campsites to (US 02.04.08)
    val sharedLotteryModel = remember { SharedLotteryModel() }
    val sharedLotteryController = remember {
        SharedLotteryController(sharedLotteryModel, lotteryRepository, campsiteRepository)
    }
    val sharedLotteryView = remember { SharedLotteryView(sharedLotteryModel, sharedLotteryController) }
    var ownerShowSharedLotteries by remember { mutableStateOf(false) }

    // ID of the campsite currently open from the browse screen (null = show the list).
    var selectedCampsiteId by remember { mutableStateOf<String?>(null) }

    // Entrant lottery management
    val entrantLotteryModel = remember { EntrantLotteryModel() }
    val entrantLotteryView = remember(entrantLotteryModel) { EntrantLotteryView(entrantLotteryModel) }
    val entrantLotteryRepository = remember { FirestoreLotteryRepository() }
    val lotteryEntryRepository = remember { FirestoreLotteryEntryRepository() }
    val entrantLotteryController = remember {
        EntrantLotteryController(
            entrantLotteryModel,
            entrantLotteryRepository
        )
    }


    // Entrant reservation booking
    val reservationBookingModel = remember { ReservationBookingModel() }
    val reservationRepository = remember { FirestoreReservationRepository() }
    val bookingService = remember { BookingService() }
    val notificationService = remember { NotificationService(FirestoreNotificationRepository()) }
    val campsiteRemovalModel = remember { CampsiteRemovalModel() }
    val campsiteRemovalController = remember {
        CampsiteRemovalController(
            campsiteRemovalModel,
            FirestoreCampsiteRemovalRepository(),
            campsiteRepository,
            notificationService
        )
    }
    val profileRemovalModel = remember { ProfileRemovalModel() }
    val profileRemovalController = remember {
        ProfileRemovalController(
            profileRemovalModel,
            FirestoreProfileRemovalRepository(),
            campsiteRepository,
            campsiteRemovalController,
            campsiteRemovalModel,
            entrantLotteryRepository,
            reservationRepository,
            notificationService
        )
    }
    val reservationBookingController = remember {
        ReservationBookingController(
            bookingService = bookingService,
            repository = reservationRepository,
            notificationService = notificationService,
            lotteryRepository = lotteryRepository,
            lotteryEntryRepository = lotteryEntryRepository,
            model = reservationBookingModel
        )
    }
    val reservationBookingView = remember { ReservationBookingView(reservationBookingModel, reservationBookingController) }


    // Entrant lottery booking
    val lotteryBookingModel = remember { LotteryBookingModel() }
    val lotteryBookingController = remember { LotteryBookingController(lotteryBookingModel, campsiteRepository) }
    val lotteryCampsiteChoiceView = remember { LotteryCampsiteChoiceView(lotteryBookingModel, lotteryBookingController) }
    var bookingRequest by remember { mutableStateOf<Lottery?>(null) }

    // Entrant active reservations
    val activeReservationsModel = remember { ActiveReservationsModel() }
    val activeReservationsController = remember {
        ActiveReservationsController(activeReservationsModel, reservationRepository, campsiteRepository, notificationService)
    }
    val activeReservationsView = remember {
        ActiveReservationsView(activeReservationsModel, activeReservationsController)
    }

    // Owner reservation management
    val ownerReservationsModel = remember { OwnerReservationsModel() }

    val ownerReservationsController = remember {
        OwnerReservationsController(
            ownerReservationsModel,
            campsiteRepository,
            reservationRepository,
            FirestoreRecipientNameRepository()
        )
    }

    val ownerReservationsView = remember {
        OwnerReservationsView(
            ownerReservationsModel,
            ownerReservationsController
        )
    }
    val conversationRepository = remember { FirestoreConversationRepository() }
    val inboxView = remember { InboxView(conversationRepository, FirestoreRecipientNameRepository()) }
    val messageLogView = remember { MessageLogView(conversationRepository, FirestoreRecipientNameRepository()) }
    var inboxReservationId by remember { mutableStateOf<String?>(null) }
    // The side of the conversation an opened reservation thread is for. An admin who is also an owner
    // (US 03.11.01) opens owner threads from the Campsites screen while their Inbox stays the message log.
    var inboxRole by remember { mutableStateOf<ConversationRole?>(null) }
    // The role tab picked on the Inbox and Notifications screens by a user holding several roles
    // (US 03.11.01), or null to use that screen's default role.
    var inboxTab by remember { mutableStateOf<String?>(null) }
    var notificationsTab by remember { mutableStateOf<String?>(null) }
    val roleTabsView = remember { RoleTabsView() }

    // Owner lottery waitlists and notifications to their entrants (US 02.09.01, US 02.10.01)
    val ownerWaitlistModel = remember { OwnerWaitlistModel() }
    val ownerWaitlistController = remember {
        OwnerWaitlistController(
            ownerWaitlistModel,
            FirestoreOwnerWaitlistRepository(),
            campsiteRepository,
            FirestoreRecipientNameRepository(),
            notificationService
        )
    }
    val ownerWaitlistView = remember { OwnerWaitlistView(ownerWaitlistModel, ownerWaitlistController) }

    //Campsite Owner Handling
    val campsiteListView = remember { CampsiteListView() }
    val campsiteFormView = remember { CampsiteFormView() }
    var ownerDetailCampsiteId by remember { mutableStateOf<String?>(null) }
    var ownerShowForm by remember { mutableStateOf(false) }
    var ownerEditCampsite by remember { mutableStateOf<Campsite?>(null) }
    var ownerShowLottery by remember { mutableStateOf(false) }
    var ownerShowReservations by remember { mutableStateOf(false) }
    var ownerSaving by remember { mutableStateOf(false) }
    // Which owner the admin opened, that owner's campsites, and a campsite opened from that list.
    // Separate from ownerDetailCampsiteId so an admin browsing someone else does not reuse the owner editor state.
    val adminModel = remember { AdminModel() }
    val adminController = remember {
        AdminController(adminModel, UserRepository(), campsiteRepository)
    }
    //These are for the profile viewing
    val adminCampsiteBrowseView = remember { AdminCampsiteBrowseView() }
    val adminProfileModel = remember { AdminProfileModel() }
    val adminProfileController = remember {
        AdminProfileController(adminProfileModel, UserRepository())
    }
    val adminPanelModel = remember { AdminPanelModel() }
    val adminPanelController = remember { AdminPanelController(adminPanelModel) }
    val adminPanelView = remember { AdminPanelView() }
    val adminProfileBrowseView = remember { AdminProfileBrowseView() }

    // Admin image browsing (US 03.06.01)
    val adminImageBrowseModel = remember { AdminImageBrowseModel() }
    val adminImageBrowseController = remember { AdminImageBrowseController( adminImageBrowseModel, UserRepository(),campsiteRepository) }
    val adminImageBrowseView = remember { AdminImageBrowseView() }

    // Admin image removal (US 03.03.01)
    val adminImageRemovalController = remember {
        AdminImageRemovalController(FirestoreAdminImageRepository())
    }

    // Entrant's device notification preference (US 01.10.01), read by the notifications controller
    val notificationPreferenceModel = remember { NotificationPreferenceModel() }
    val notificationPreferenceController = remember {
        NotificationPreferenceController(notificationPreferenceModel, FirestoreNotificationPreferenceRepository())
    }
    val notificationPreferenceView = remember {
        NotificationPreferenceView(notificationPreferenceModel, notificationPreferenceController)
    }

    // Admin review removal (US 03.10.01)
    val adminReviewModel = remember { AdminReviewModel() }
    val adminReviewsView = remember {
        AdminReviewsView(
            adminReviewModel,
            AdminReviewController(adminReviewModel, FirestoreAdminReviewRepository())
        )
    }

    // Admin rating removal (US 03.09.01). Refreshes the details header's average after a removal.
    val adminRatingModel = remember { AdminRatingModel() }
    val adminRatingsView = remember {
        AdminRatingsView(
            adminRatingModel,
            AdminRatingController(
                adminRatingModel,
                FirestoreAdminRatingRepository(),
                FirestoreRecipientNameRepository(),
                onRatingRemoved = { campsiteDetailController.refreshCampsite(it) }
            )
        )
    }

    // Shared notifications
    val notificationsModel = remember { NotificationsModel() }
    val notificationsController = remember {
        NotificationsController(
            notificationsModel,
            FirestoreNotificationRepository(),
            FirestoreRecipientNameRepository(),
            FirestoreNotificationLogRepository(),
            notificationPreferenceModel
        )
    }
    val notificationsView = remember { NotificationsView(notificationsModel, notificationsController) }

    // ratings/reviews repository (US 01.13.01, 01.13.02) and the entrant settings screen (US 01.11.01)
    val feedbackRepository = remember { FirestoreFeedbackRepository() }
    val settingsModel = remember { SettingsModel() }
    val settingsView = remember { SettingsView(settingsModel, SettingsController(settingsModel)) }

    // Check for an existing Firebase user or sign in anonymously
    LaunchedEffect(Unit) {
        userModel.initializeUser()
    }

    val currentScreen = navigationModel.getCurrentScreen()

    LaunchedEffect(currentScreen) {
        if (currentScreen != Screen.INBOX) {
            inboxReservationId = null
            inboxRole = null
        }
        if (currentScreen != Screen.LOTTERIES) {
            reservationBookingController.resetBooking()
            lotteryBookingController.clearBooking()
        }
    }

    LaunchedEffect(bookingRequest) {
        val lottery = bookingRequest

        if (lottery != null) {
            lotteryBookingController.loadBooking(lottery)
            bookingRequest = null
        }
    }

    LaunchedEffect(Unit) {
        try {
            lotteryDrawService.keepChecking()
        } catch (e: Exception) {
            if (e is kotlin.coroutines.cancellation.CancellationException) throw e
        }
    }

    // Need to show the correct screen depending on the users startup state
    when (userModel.getStartupState()) {
        "loading" -> {
            loadingView.Display()
        }

        "signup" -> {
            Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    userSignUpView.Display(userController)
                }
            }
        }

        "ready" -> {
            val currentUser = userModel.getCurrentUser()
            // The account's own role, plus every role it holds at once (US 03.11.01). An admin who
            // also holds the entrant and/or owner role gets those roles' screens alongside the admin ones.
            val accountRole = currentUser?.getRole().orEmpty()
            val roles = userModel.availableRoles
            val isEntrant = userModel.hasRole("entrant")
            // An admin who ticked Entrant has no Lotteries or Reservations tab, so Browse shows
            // shortcut cards to those entrant screens instead (US 03.11.01).
            val showsEntrantShortcuts = isEntrant && !navigationModel.isInNavBar(roles, Screen.LOTTERIES)
            // Likewise an admin who ticked Campsite owner reaches the Waitlist screen from a card on Campsites.
            val showsWaitlistShortcut = userModel.hasRole("owner") && !navigationModel.isInNavBar(roles, Screen.WAIT_LIST)
            // The role whose messages and notifications are shown. An admin who also holds the entrant
            // or owner role switches between them with tabs and gets that role's notifications.
            val inboxTabRole = RoleViewSelection.resolve(inboxTab, roles, accountRole)
            val notificationRole = RoleViewSelection.resolve(
                notificationsTab, roles, RoleViewSelection.defaultNotificationRole(roles)
            )
            android.util.Log.d("Camply", "startup=${userModel.getStartupState()} user=$currentUser roles=$roles isOwner=${currentUser is CampsiteOwnerUser}")
            val owner = if (userModel.hasRole("owner")) currentUser?.asCampsiteOwner() else null
            val scope = rememberCoroutineScope()
            val ownerController = remember(owner) {
                owner?.let { OwnerController(it, campsiteRepository) }
            }

            // The account's own role decides the home screen. Ticking an extra role on the Profile
            // screen only adds that role's screen to the navbar, so the admin stays where they are.
            LaunchedEffect(accountRole) {
                when (accountRole) {
                    "owner" -> navigationModel.navigateTo(Screen.CAMPSITE_LIST)
                    "admin" -> {
                        navigationModel.navigateTo(Screen.PANEL)
                        adminController.loadOwners()
                        adminController.loadCampsiteCounts()
                        adminProfileController.loadProfiles()
                    }
                    else -> navigationModel.navigateTo(Screen.BROWSE)
                }
            }

            // Loads the owner's campsites whenever the owner role is held, including when an admin ticks it.
            LaunchedEffect(ownerController) {
                ownerController?.loadCampsite()
            }

            // Close the QR scanner if the user does not hold the entrant role (US 01.12.01)
            LaunchedEffect(isEntrant) {
                if (!isEntrant) {
                    showQrScanner = false
                    qrScannerModel.reset()
                }
            }

            if (currentUser != null)
            {
                DisposableEffect(currentUser.getUid(), notificationRole) {
                    notificationsController.startObserving(currentUser.getUid(), notificationRole)
                    onDispose { notificationsController.stopObserving() }
                }
                LaunchedEffect(currentUser.getUid()) {
                    notificationPreferenceController.loadPreference(currentUser.getUid())
                }
                notificationsView.DeviceNotifications(currentUser.getUid())
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        if (navigationModel.getShowNavBar()) {
                            bottomNavBar.Display(roles, notificationsModel.hasUnread)
                        }
                    }
                ) { innerPadding ->

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        when (navigationModel.getCurrentScreen()) {

                            Screen.BROWSE -> {
                                val openId = selectedCampsiteId

                                if (showQrScanner && isEntrant) {
                                    // Canceled when the scanner leaves the screen, so a slow lookup
                                    // can't open a campsite after the entrant has already backed out.
                                    val qrScope = rememberCoroutineScope()
                                    val closeScanner = {
                                        qrScannerModel.reset()
                                        showQrScanner = false
                                    }
                                    BackHandler { closeScanner() }

                                    LaunchedEffect(qrScannerModel.getCampsiteId) {
                                        val id = qrScannerModel.getCampsiteId
                                        if (id != null) {
                                            qrScannerController.onNavigationHandled()
                                            showQrScanner = false
                                            selectedCampsiteId = id
                                        }
                                    }

                                    qrScannerView.Display(
                                        isChecking = qrScannerModel.checkCampsite,
                                        errorMessage = qrScannerModel.errorMessage,
                                        onScanned = { text ->
                                            qrScope.launch { qrScannerController.onQrCodeScanned(text) }
                                        },
                                        onScanFailed = qrScannerController::onScanFailed,   // NEW
                                        onDismissError = qrScannerController::onErrorDismissed,
                                        onBack = closeScanner
                                    )
                                } else if (openId == null) {
                                    campsiteBrowseView.Display(
                                        onCampsiteClick = { selectedCampsiteId = it },
                                        loadPhotoPreview = { campsiteId, photoId ->
                                            campsiteRepository.getCampsitePreview(campsiteId, photoId)
                                        },
                                        onScanQrCode = if (isEntrant) {
                                            {
                                                qrScannerController.onScanStarted()
                                                showQrScanner = true
                                            }
                                        } else {
                                            null
                                        },
                                        onOpenLotteries = if (showsEntrantShortcuts) {
                                            { navigationController.navigateTo(Screen.LOTTERIES) }
                                        } else {
                                            null
                                        },
                                        onOpenReservations = if (showsEntrantShortcuts) {
                                            { navigationController.navigateTo(Screen.RESERVATIONS) }
                                        } else {
                                            null
                                        }
                                    )
                                } else {
                                    BackHandler { selectedCampsiteId = null }
                                    campsiteDetailView.Display(
                                        campsiteId = openId,
                                        onBack = { selectedCampsiteId = null },
                                        extraContent = { campsite ->
                                            if (currentUser.getRole() == "entrant") {
                                                // Tell the entrant if this campsite is part of a multiple campsite lottery.
                                                val multiCampsiteLotteries by produceState(emptyList<Lottery>(), campsite.id) {
                                                    value = try {
                                                        lotteryRepository.getLotteries().filter {
                                                            campsite.id in it.campsiteIds &&
                                                                    it.campsiteIds.size > 1 &&
                                                                    it.status == LotteryStatus.OPEN
                                                        }
                                                    } catch (e: kotlin.coroutines.cancellation.CancellationException) {
                                                        throw e
                                                    } catch (e: Exception) {
                                                        emptyList()
                                                    }
                                                }
                                                multiCampsiteLotteries.forEach { lottery ->
                                                    Text(
                                                        "Part of a lottery with ${lottery.campsiteIds.size} campsites. " +
                                                                "If you win, you choose which one to book."
                                                    )
                                                }

                                                val lotteryModel = remember(campsite.id, currentUser.getUid()) {
                                                    CampsiteLotteryModel(waitingListRepository, campsite.id, currentUser.getUid())
                                                }
                                                val lotteryView = remember(lotteryModel) {
                                                    CampsiteLotteryView(lotteryModel, CampsiteLotteryController(lotteryModel))
                                                }
                                                lotteryView.Display()

                                                // ratings and reviews (US 01.13.01, 01.13.02)
                                                val feedbackModel = remember(campsite.id, currentUser.getUid()) {
                                                    CampsiteFeedbackModel()
                                                }
                                                val feedbackView = remember(feedbackModel) {
                                                    CampsiteFeedbackView(
                                                        feedbackModel,
                                                        CampsiteFeedbackController(
                                                            feedbackModel,
                                                            feedbackRepository,
                                                            // update the details header's average after a rating
                                                            onRatingSaved = { campsiteDetailController.refreshCampsite(campsite.id) }
                                                        )
                                                    )
                                                }
                                                feedbackView.Display(
                                                    campsite.id,
                                                    currentUser.getUid(),
                                                    currentUser.getProfile().getName()
                                                )
                                            }
                                        },
                                        loadPhotoPreview = { campsiteId, photoId ->
                                            campsiteRepository.getCampsitePreview(campsiteId, photoId)
                                        },
                                        loadPhoto = { campsiteId, photoId ->
                                            campsiteRepository.getCampsitePhoto(campsiteId, photoId)
                                        }
                                    )
                                }
                            }

                            Screen.LOTTERIES -> {
                                // Opened from a Browse shortcut, so Back returns there (US 03.11.01).
                                if (showsEntrantShortcuts) {
                                    BackHandler { navigationController.navigateTo(Screen.BROWSE) }
                                }
                                LaunchedEffect(currentUser.getUid()) {
                                    entrantLotteryController.loadLotteries(currentUser.getUid())
                                }

                                val campsite = lotteryBookingModel.campsite

                                if (lotteryBookingModel.isChoosingCampsite) {
                                    // The winner picks which campsite of a multiple campsite lottery to book (US 01.04.02).
                                    BackHandler { lotteryBookingController.clearBooking() }
                                    lotteryCampsiteChoiceView.Display(
                                        loadPhotoPreview = { campsiteId, photoId ->
                                            campsiteRepository.getCampsitePreview(campsiteId, photoId)
                                        },
                                        onBack = { lotteryBookingController.clearBooking() }
                                    )
                                } else if (campsite == null) {
                                    Column {
                                        if (lotteryBookingModel.isLoading) {
                                            Text("Loading campsite...")
                                        }

                                        if (lotteryBookingModel.errorMessage != null) {
                                            Text(lotteryBookingModel.errorMessage ?: "")
                                        }

                                        entrantLotteryView.Display { lottery ->
                                            val opportunityModel = remember(lottery.id, currentUser.getUid()) {
                                                LotteryOpportunityModel()
                                            }
                                            val opportunityView = remember(opportunityModel) {
                                                LotteryOpportunityView(
                                                    opportunityModel,
                                                    LotteryOpportunityController(
                                                        opportunityModel,
                                                        lotteryEntryRepository,
                                                        reservationRepository,
                                                        bookingService
                                                    )
                                                )
                                            }
                                            opportunityView.Display(
                                                lotteryId = lottery.id,
                                                entrantId = currentUser.getUid(),
                                                onBook = {
                                                    bookingRequest = lottery
                                                }
                                            )
                                        }
                                    }
                                } else {
                                    val leaveBooking = {
                                        reservationBookingController.resetBooking()
                                        lotteryBookingController.clearBooking()
                                    }
                                    BackHandler { leaveBooking() }

                                    LaunchedEffect(campsite.id) {
                                        reservationBookingController.loadBookedRanges(campsite.id)
                                    }
                                    val bookedRanges = reservationBookingModel.bookedRanges
                                    if (reservationBookingModel.bookedRangesFailed) {
                                        Column {
                                            Text("Could not load the booked dates for this campsite. Check your connection and try again.")
                                            Button(onClick = {
                                                scope.launch { reservationBookingController.loadBookedRanges(campsite.id) }
                                            }) { Text("Try again") }
                                            SecondaryButton("Back", leaveBooking)
                                        }
                                    } else if (bookedRanges == null) {
                                        Text("Loading booked dates...")
                                    } else {
                                        reservationBookingView.Display(
                                            campsite = campsite,
                                            entrantId = currentUser.getUid(),
                                            lotteryId = lotteryBookingModel.lotteryId ?: "",
                                            lotteryStayDates = lotteryBookingModel.stayDates,
                                            onBack = leaveBooking
                                        )
                                    }
                                }
                            }

                            Screen.RESERVATIONS -> {
                                // Opened from a Browse shortcut, so Back returns there (US 03.11.01).
                                if (showsEntrantShortcuts) {
                                    BackHandler { navigationController.navigateTo(Screen.BROWSE) }
                                }
                                activeReservationsView.Display(currentUser.getUid()) { reservationId ->
                                    inboxReservationId = reservationId
                                    inboxRole = ConversationRole.ENTRANT
                                    navigationModel.navigateTo(Screen.INBOX)
                                }
                            }

                            Screen.CAMPSITE_LIST -> {
                                if (ownerController != null) {
                                    val detailId = ownerDetailCampsiteId

                                    if (ownerShowReservations) {
                                        ownerReservationsView.Display(
                                            ownerId = currentUser.getUid(),
                                            onBack = { ownerShowReservations = false },
                                            onMessageEntrant = { reservationId ->
                                                inboxReservationId = reservationId
                                                inboxRole = ConversationRole.OWNER
                                                navigationModel.navigateTo(Screen.INBOX)
                                            }
                                        )
                                    } else if (ownerShowLottery) {
                                        if (ownerEditingLottery) {
                                            BackHandler { ownerEditingLottery = false }

                                            lotteryCreateView.Display(
                                                ownerId = currentUser.getUid(),
                                                onDone = { ownerEditingLottery = false },
                                                partnerCampsites = updateLotteryModel.partnerCampsites
                                            )
                                        } else if (ownerShowSharedLotteries) {
                                            BackHandler { ownerShowSharedLotteries = false }

                                            sharedLotteryView.Display(
                                                ownerId = currentUser.getUid(),
                                                onBack = { ownerShowSharedLotteries = false }
                                            )
                                        } else {
                                            BackHandler { ownerShowLottery = false }

                                            updateLotteryView.Display(
                                                ownerId = currentUser.getUid(),
                                                onAddLottery = {
                                                    lotteryCreateController.startCreation()
                                                    ownerEditingLottery = true
                                                },
                                                onBack = { ownerShowLottery = false },
                                                onOpenSharedLotteries = {
                                                    ownerShowSharedLotteries = true
                                                },
                                                onEditLottery = { lottery ->
                                                    lotteryCreateController.startEditing(lottery)
                                                    ownerEditingLottery = true
                                                }
                                            )
                                        }
                                    } else if (ownerShowForm) {
                                        BackHandler(enabled = !ownerSaving) {
                                            ownerController.removeErrorsFromList()
                                            ownerShowForm = false
                                            ownerEditCampsite = null
                                        }

                                        val context = LocalContext.current

                                        campsiteFormView.Display(
                                            campsite = ownerEditCampsite,
                                            errors = ownerController.errors,
                                            isSaving = ownerSaving,

                                            onSubmit = {
                                                    name, location, description, amenities, occupancy, price, tags,
                                                    rules, cancellation, images, photosToSave, latitude, longitude ->

                                                if (!ownerSaving) {
                                                    ownerSaving = true

                                                    scope.launch {
                                                        try {
                                                            val existing = ownerEditCampsite

                                                            val ok = if (existing == null) {
                                                                ownerController.registerCampsite(
                                                                    name = name,
                                                                    location = location,
                                                                    description = description,
                                                                    amenities = amenities,
                                                                    maxOccupancy = occupancy,
                                                                    price = price,
                                                                    tags = tags,
                                                                    rules = rules,
                                                                    cancellationPolicy = cancellation,
                                                                    images = images,
                                                                    photosToSave = photosToSave,
                                                                    context = context,
                                                                    latitude = latitude,
                                                                    longitude = longitude
                                                                )
                                                            } else {
                                                                ownerController.updateCampsite(
                                                                    existingSite = existing,
                                                                    name = name,
                                                                    location = location,
                                                                    description = description,
                                                                    amenities = amenities,
                                                                    maxOccupancy = occupancy,
                                                                    price = price,
                                                                    tags = tags,
                                                                    rules = rules,
                                                                    cancellationPolicy = cancellation,
                                                                    images = images,
                                                                    photosToSave = photosToSave,
                                                                    context = context,
                                                                    latitude = latitude,
                                                                    longitude = longitude
                                                                )
                                                            }

                                                            if (ok) {
                                                                ownerShowForm = false
                                                                ownerEditCampsite = null
                                                                ownerDetailCampsiteId = null
                                                            }
                                                        } finally {
                                                            ownerSaving = false
                                                        }
                                                    }
                                                }
                                            },
                                            onBack = {
                                                if (!ownerSaving) {
                                                    ownerController.removeErrorsFromList()
                                                    ownerShowForm = false
                                                    ownerEditCampsite = null
                                                }
                                            },
                                            loadPhotoPreview = { campsiteId, photoId ->
                                                campsiteRepository.getCampsitePreview(campsiteId, photoId)
                                            }
                                        )


                                    } else if (detailId != null) {
                                        BackHandler { ownerDetailCampsiteId = null }
                                        campsiteDetailView.Display(
                                            campsiteId = detailId,
                                            onBack = { ownerDetailCampsiteId = null },
                                            showQRbutton = true,
                                            currentUserId = currentUser.getUid(),
                                            // Booked and available dates for this campsite (US 02.06.01)
                                            extraContent = { campsite ->
                                                val bookedDates by produceState(emptyList<DateRange>(), campsite.id) {
                                                    value = reservationRepository.getReservationsForCampsite(campsite.id)
                                                        .filter { it.status == ReservationStatus.CONFIRMED }
                                                        .map { it.dates }
                                                        .sortedBy { it.from }
                                                }
                                                campsiteListView.BookedDatesView(campsite, bookedDates)
                                            },
                                            onEdit = { campsite ->
                                                ownerEditCampsite = campsite
                                                ownerShowForm = true
                                            },
                                            loadPhotoPreview = { campsiteId, photoId ->
                                                campsiteRepository.getCampsitePreview(campsiteId, photoId)
                                            },
                                            loadPhoto = { campsiteId, photoId ->
                                                campsiteRepository.getCampsitePhoto(campsiteId, photoId)
                                            }
                                        )
                                    } else {
                                        campsiteListView.Display(
                                            ownerName = currentUser.getProfile().getName(),
                                            campsites = ownerController.campsites,
                                            addCampsite = { ownerShowForm = true },
                                            editCampsite = {
                                                ownerEditCampsite = it
                                                ownerShowForm = true
                                            },
                                            viewCampsite = { ownerDetailCampsiteId = it.id },
                                            lotteryRegistration = { campsite ->
                                                lotteryCreateController.startCreation(listOf(campsite.id))
                                                ownerEditingLottery = true
                                                ownerShowLottery = true
                                            },
                                            reservationList = { ownerShowReservations = true },
                                            viewOrCreateLottery = { ownerShowLottery = true },
                                            loadPhotoPreview = { campsiteId, photoId ->
                                                campsiteRepository.getCampsitePreview(
                                                    campsiteId,
                                                    photoId
                                                )
                                            },
                                            isLoadingCampsiteList = ownerController.loadingCheck,
                                            loadingCampsiteListFailed = ownerController.loadingCampsiteListFailed,
                                            onRetryLoadingCampsiteList = {
                                                scope.launch {
                                                    ownerController.loadCampsite()
                                                }
                                            },
                                            viewWaitlist = if (showsWaitlistShortcut) {
                                                { navigationController.navigateTo(Screen.WAIT_LIST) }
                                            } else {
                                                null
                                            }
                                        )
                                    }
                                }
                            }

                            // only entrants get the Settings entry point (US 01.11.01)
                            Screen.PROFILE -> userProfileView.Display(
                                currentUser,
                                userController,
                                onOpenSettings = if (isEntrant) {
                                    ({ navigationController.navigateTo(Screen.SETTINGS) })
                                } else {
                                    null
                                },
                                onDeleteProfile = if (currentUser.getRole() == "entrant") {
                                    { entrant ->
                                        val removed = profileRemovalController.removeProfile(entrant)
                                        if (removed) {
                                            userModel.leaveDeletedAccount()
                                            null
                                        } else {
                                            profileRemovalModel.error ?: "Could not remove the profile."
                                        }
                                    }
                                } else {
                                    null
                                }
                            )


                            Screen.SETTINGS -> settingsView.Display(
                                onBack = { navigationController.navigateTo(Screen.PROFILE) },
                                extraContent = { notificationPreferenceView.Display(currentUser.getUid()) }
                            )

                            Screen.WAIT_LIST -> {
                                // Opened from the Campsites card, so Back returns there (US 03.11.01).
                                if (showsWaitlistShortcut) {
                                    BackHandler { navigationController.navigateTo(Screen.CAMPSITE_LIST) }
                                }
                                ownerWaitlistView.Display(currentUser.getUid())
                            }
                            Screen.PANEL -> {
                                if (currentUser is AdminUser) {
                                    adminPanelView.Display(
                                        controller = adminPanelController,
                                        model = adminPanelModel,
                                        campsiteController = adminController,
                                        campsiteModel = adminModel,
                                        campsiteBrowseView = adminCampsiteBrowseView,
                                        profileController = adminProfileController,
                                        profileModel = adminProfileModel,
                                        profileBrowseView = adminProfileBrowseView,
                                        imageBrowseController = adminImageBrowseController,
                                        imageBrowseModel = adminImageBrowseModel,
                                        imageBrowseView = adminImageBrowseView,
                                        detailView = campsiteDetailView,
                                        currentUserId = currentUser.getUid(),
                                        loadPhotoPreview = { campsiteId, photoId ->
                                            campsiteRepository.getCampsitePreview(campsiteId, photoId)
                                        },
                                        loadPhoto = { campsiteId, photoId ->
                                            campsiteRepository.getCampsitePhoto(campsiteId, photoId)
                                        },
                                        onRemoveCampsite = { campsiteId ->
                                            val removed = campsiteRemovalController.removeCampsite(campsiteId)
                                            if (removed) {
                                                adminPanelModel.selectedOwner?.getUid()?.let { ownerId ->
                                                    adminController.loadCampsitesFor(ownerId)
                                                }
                                                adminController.loadCampsiteCounts()
                                                null
                                            } else {
                                                campsiteRemovalModel.error ?: "Could not remove the campsite."
                                            }
                                        },
                                        onRemoveProfile = { profile ->
                                            val removed = profileRemovalController.removeProfile(profile)
                                            if (removed) {
                                                adminProfileController.loadProfiles()
                                                adminPanelController.backFromProfile()
                                                null
                                            } else {
                                                profileRemovalModel.error ?: "Could not remove the profile."
                                            }
                                        },
                                        onRemoveCampsitePhoto = adminImageRemovalController::removeCampsitePhoto,
                                        onRemoveProfileImage = adminImageRemovalController::removeProfileImage,
                                        reviewsView = adminReviewsView,
                                        ratingsView = adminRatingsView
                                    )
                                }
                            }

                            Screen.INBOX -> {
                                // A reservation thread opens on the side it was opened from. Otherwise the
                                // role tab decides; the admin tab is the message log (US 03.12.01) and the
                                // entrant and owner tabs are that role's own Inbox (US 03.11.01).
                                val role = inboxRole ?: when (inboxTabRole) {
                                    "owner" -> ConversationRole.OWNER
                                    "entrant" -> ConversationRole.ENTRANT
                                    else -> null
                                }
                                val inboxContent: @Composable () -> Unit = {
                                    if (role == null) {
                                        if (currentUser is AdminUser) messageLogView.Display(currentUser.getUid())
                                    } else {
                                        inboxView.Display(currentUser.getUid(), role, inboxReservationId) {
                                            navigationModel.navigateTo(
                                                if (role == ConversationRole.OWNER) Screen.CAMPSITE_LIST
                                                else Screen.RESERVATIONS
                                            )
                                        }
                                    }
                                }
                                if (inboxRole != null) {
                                    inboxContent()
                                } else {
                                    roleTabsView.Display(roles, inboxTabRole, { inboxTab = it }, inboxContent)
                                }
                            }

                            Screen.NOTIFICATIONS -> roleTabsView.Display(
                                roles, notificationRole, { notificationsTab = it }
                            ) {
                                notificationsView.Display(
                                    currentUser.getUid(), notificationRole, manageObservation = false
                                )
                            }

                            else -> Text("Screen still needs to be implemented...")
                        }
                    }
                }
            }
        }

        "error" -> {
            errorView.Display()
        }
    }
}