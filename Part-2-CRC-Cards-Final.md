# Users and Roles

### User (abstract)

*User stories: 01.07.03, 01.09.01, 03.11.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Knows its Firebase UID and Profile<br>• Defines the account role (getRole)<br>• Lists every role the user can act as (getAvailableRoles)<br>• Gives a CampsiteOwnerUser view of itself when it can own campsites (asCampsiteOwner) | • Profile<br>• EntrantUser<br>• CampsiteOwnerUser<br>• AdminUser |

### Profile

*User stories: 01.07.03, 01.08.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Knows name, email, and phone number<br>• Validates and updates each personal field | • User<br>• UserModel |

### Entrant (interface)

*User stories: US 01 (entrant stories)*

| Responsibilities | Collaborators |
| --- | --- |
| • Marks a user type that can act as an entrant (join lotteries, book, rate and review campsites) | • EntrantUser |

### CampsiteOwner (interface)

*User stories: 02.01.01 to 02.01.03*

| Responsibilities | Collaborators |
| --- | --- |
| • Defines registering, updating, and removing campsites | • Campsite<br>• CampsiteOwnerUser |

### EntrantUser (extends User; implements Entrant)

*User stories: US 01 (entrant stories)*

| Responsibilities | Collaborators |
| --- | --- |
| • Represents a user registered as an entrant<br>• Returns the "entrant" role | • User<br>• Entrant<br>• Profile |

### CampsiteOwnerUser (extends User; implements CampsiteOwner)

*User stories: 02.01.01 to 02.01.03, 02.03.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Represents a user registered as a campsite owner<br>• Keeps the list of campsites the owner has loaded<br>• Registers, updates, and removes campsites in that list after validating them | • User<br>• CampsiteOwner<br>• Campsite<br>• OwnerController |

### AdminUser (extends User)

*User stories: 03.01.01 to 03.12.01, 03.11.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Represents a user registered as an administrator (always holds the admin role)<br>• Knows the extra roles it also holds (entrant and/or campsite owner)<br>• Grants and revokes extra roles<br>• Lists the admin role followed by the extra roles<br>• Provides a CampsiteOwnerUser persona when it holds the owner role | • User<br>• Profile<br>• CampsiteOwnerUser<br>• UserModel |

### UserModel

*User stories: 01.07.03, 01.08.01, 01.08.02, 01.09.01, 03.11.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Tracks app startup state (loading, signup, ready, error) and the signed-in user<br>• Initializes the user from the device identity on launch and registers new users<br>• Saves profile edits and exposes save status and errors<br>• Loads, saves, and removes the profile image<br>• Knows the user's available roles and saves an admin's extra roles<br>• Leaves an account that was deleted by an admin | • DeviceIdentityService<br>• UserRepository<br>• User<br>• EntrantUser<br>• CampsiteOwnerUser<br>• AdminUser<br>• Profile |

### UserController

*User stories: 01.07.03, 01.08.02, 03.11.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Forwards signup, profile edit, and profile image actions to the model<br>• Exposes saving state, errors, and messages to views<br>• Checks and changes the roles an admin holds | • UserModel |

### RoleViewSelection (object)

*User stories: 03.11.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Chooses which of a user's roles a shared screen (Inbox, Notifications) shows<br>• Falls back to a default role when the picked one is no longer held<br>• Picks the entrant role first for Notifications when it is held | • CamplyApp<br>• RoleTabsView |

### UserSignUpView

*User stories: 01.09.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Collects name, email, phone, and role for a new user<br>• Shows signup errors | • UserController |

### UserProfileView

*User stories: 01.07.03, 01.08.02, 01.11.01, 03.11.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Displays and edits the current user's personal information<br>• Picks, uploads, and removes the profile image<br>• Shows the roles card for admin profiles<br>• Opens Settings | • UserController<br>• ProfileImageService<br>• RoleSettingsView |

### RoleSettingsView

*User stories: 03.11.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Shows one checkbox per role on an admin's profile<br>• Keeps the admin role ticked and locked<br>• Saves ticked extra roles so each adds its screen to the navbar | • UserController |

### RoleTabsView

*User stories: 03.11.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Shows one tab per held role above a shared screen such as Inbox or Notifications<br>• Shows the screen without tabs for a single-role user | • RoleViewSelection<br>• InboxView<br>• NotificationsView |

### DeviceIdentityService

*User stories: 01.09.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Identifies a user by device using Firebase Anonymous Authentication (no username or password)<br>• Returns the current UID and signs in anonymously on first launch<br>• Replaces the identity after the account is deleted | • UserModel |

### ProfileImageService

*User stories: 01.08.02*

| Responsibilities | Collaborators |
| --- | --- |
| • Turns a picked image into compressed bytes suitable for storage | • UserProfileView<br>• UserModel |

### UserRepository

*User stories: 01.07.03, 01.08.02, 01.09.01, 03.04.01, 03.05.01, 03.11.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Reads, creates, and updates user profiles in Firestore<br>• Reads, saves, and removes profile images<br>• Lists all users and users with a given role (including admins holding that role)<br>• Reads and updates an admin's extra roles | • UserModel<br>• AdminController<br>• AdminProfileController<br>• AdminImageBrowseController<br>• User |

# Administration

### AdminPanelModel

*User stories: 03.04.01, 03.05.01, 03.06.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Knows which admin tool is open (campsites, profiles, images)<br>• Knows the selected owner, campsite, and profile | • AdminPanelController<br>• User |

### AdminPanelController

*User stories: 03.04.01, 03.05.01, 03.06.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Opens and closes each admin tool<br>• Selects and deselects owners, campsites, and profiles | • AdminPanelModel |

### AdminPanelView

*User stories: 03.04.01, 03.05.01, 03.06.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Shows the menu of admin tools in one navbar item<br>• Opens campsite browse, profile browse, and image browse | • AdminPanelController<br>• AdminCampsiteBrowseView<br>• AdminProfileBrowseView<br>• AdminImageBrowseView |

### AdminModel

*User stories: 03.04.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Holds the list of campsite owners and their campsite counts<br>• Holds one owner's campsites and loading state | • AdminController<br>• User<br>• Campsite |

### AdminController

*User stories: 03.04.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Loads all campsite owners and how many campsites each has<br>• Loads one owner's campsites | • AdminModel<br>• UserRepository<br>• CampsiteRepository |

### AdminOwnerListView

*User stories: 03.04.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Lists every campsite owner so the admin can choose whose campsites to inspect | • AdminModel<br>• AdminController |

### AdminCampsiteBrowseView

*User stories: 03.01.01, 03.04.01, 03.09.01, 03.10.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Shows all owners, then one owner's campsites, then campsite details<br>• The details page hosts campsite removal and rating/review moderation (wired in CamplyApp) | • AdminModel<br>• AdminController<br>• AdminOwnerListView<br>• CampsiteDetailView |

### AdminProfileModel

*User stories: 03.05.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Holds all user profiles and the selected profile's image | • AdminProfileController<br>• User |

### AdminProfileController

*User stories: 03.05.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Loads all profiles and one profile's image | • AdminProfileModel<br>• UserRepository |

### AdminProfileBrowseView

*User stories: 03.02.01, 03.05.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Lists every profile and shows read-only details of the one opened<br>• Offers profile removal | • AdminProfileController<br>• ProfileRemovalController |

### AdminImageBrowseModel

*User stories: 03.06.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Holds owners, campsites, profiles, and profile images for browsing<br>• Tracks the open page, selections, and search text<br>• Filters owners, campsites, and profiles that have images and counts them | • AdminImageBrowseController<br>• User<br>• Campsite |

### AdminImageBrowseController

*User stories: 03.03.01, 03.06.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Loads users, campsites, and profile images<br>• Handles search, selection, and back navigation<br>• Loads photo previews and full photos<br>• Removes a campsite photo or profile image through the removal controller | • AdminImageBrowseModel<br>• UserRepository<br>• CampsiteRepository<br>• AdminImageRemovalController |

### AdminImageBrowseView

*User stories: 03.03.01, 03.06.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Shows campsite promotional images by owner and campsite, and profile images by user<br>• Lets the admin open and remove an image after confirming | • AdminImageBrowseController<br>• AdminImageBrowseModel<br>• CampsitePhotoGallery |

### AdminImageRemovalController

*User stories: 03.03.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Removes a campsite photo or a profile image and reports the result | • AdminImageRepository<br>• Campsite<br>• User |

### AdminImageRepository (interface; implemented by FirestoreAdminImageRepository)

*User stories: 03.03.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Deletes a campsite photo and its preview<br>• Deletes a user's profile image | • AdminImageRemovalController |

### CampsiteRemovalModel

*User stories: 03.01.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Tracks whether a campsite removal is running, finished, or failed | • CampsiteRemovalController |

### CampsiteRemovalController

*User stories: 03.01.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Removes a campsite for an admin<br>• Cascades cleanup: removes it from lotteries (deleting lotteries left empty) and deletes its reservations<br>• Notifies affected entrants and owners | • CampsiteRemovalModel<br>• CampsiteRemovalRepository<br>• CampsiteRepository<br>• NotificationService |

### CampsiteRemovalRepository (interface; implemented by FirestoreCampsiteRemovalRepository)

*User stories: 03.01.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Finds lotteries, lottery entrants, and reservations for a campsite<br>• Removes a campsite from a lottery, deletes lotteries and reservations | • CampsiteRemovalController<br>• Lottery<br>• Reservation |

### ProfileRemovalModel

*User stories: 03.02.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Tracks whether a profile removal is running, finished, or failed | • ProfileRemovalController |

### ProfileRemovalController

*User stories: 03.02.01, 03.07.01, 01.08.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Removes a user profile for an admin<br>• For an owner, removes all their campsites through CampsiteRemovalController<br>• For an entrant, removes their lottery entries and future reservations<br>• Notifies affected owners and deletes the user record | • ProfileRemovalModel<br>• ProfileRemovalRepository<br>• CampsiteRepository<br>• CampsiteRemovalController<br>• LotteryRepository<br>• ReservationRepository<br>• NotificationService |

### ProfileRemovalRepository (interface; implemented by FirestoreProfileRemovalRepository)

*User stories: 03.02.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Deletes a lottery entry, a reservation, and a user record | • ProfileRemovalController |

# Campsite Management

### Campsite

*User stories: 01.01.01, 01.01.04, 01.01.05, 02.01.01 to 02.01.03, 02.03.01, 02.06.01, 02.11.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Stores name, location, description, amenities, maximum occupancy, price, tags, and owner<br>• Stores rules and cancellation policy<br>• Stores availability as DateRanges, latitude/longitude, and average rating<br>• Keeps up to 5 promotional photo IDs (add and remove)<br>• Matches a search query by name<br>• Validates the details an owner entered | • DateRange<br>• CampsiteOwnerUser<br>• CampsiteRepository |

### DateRange

*User stories: 01.01.02, 01.04.01, 02.06.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Knows start and end dates<br>• Checks whether it covers a requested stay | • Campsite<br>• Reservation<br>• BookingService<br>• CampsiteFilter |

### CampsiteBrowseModel

*User stories: 01.01.01 to 01.01.04*

| Responsibilities | Collaborators |
| --- | --- |
| • Holds loaded campsites, search text, filter draft, applied filter, and filter panel visibility<br>• Derives location options, search suggestions, and the filtered list<br>• Holds loading and error state | • Campsite<br>• CampsiteFilter<br>• FilterDraft<br>• CampsiteBrowseController |

### CampsiteBrowseController

*User stories: 01.01.01 to 01.01.04*

| Responsibilities | Collaborators |
| --- | --- |
| • Loads all campsites<br>• Updates the search text on every keystroke<br>• Edits, validates, applies, and clears filters | • CampsiteBrowseModel<br>• CampsiteRepository<br>• FilterDraft |

### CampsiteFilter

*User stories: 01.01.02*

| Responsibilities | Collaborators |
| --- | --- |
| • Knows the applied location, stay dates, and number of guests (null means no filter)<br>• Tests whether a campsite matches | • Campsite<br>• DateRange<br>• FilterDraft |

### FilterDraft

*User stories: 01.01.02*

| Responsibilities | Collaborators |
| --- | --- |
| • Holds the raw text typed in the filter panel<br>• Validates dates and guest count<br>• Converts itself to a CampsiteFilter | • CampsiteFilter<br>• CampsiteBrowseController |

### CampsiteBrowseView

*User stories: 01.01.01 to 01.01.04, 01.12.01, 03.11.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Shows the search field with dropdown matches, the filter button, and the campsite list<br>• Opens the QR scanner<br>• Shows entrant shortcut cards for screens missing from an admin's navbar | • CampsiteBrowseModel<br>• CampsiteBrowseController<br>• CampsiteFilterPanel<br>• CampsiteSummaryCard<br>• CamplyActionCard<br>• NavigationModel |

### CampsiteFilterPanel

*User stories: 01.01.02*

| Responsibilities | Collaborators |
| --- | --- |
| • Shows location, dates, guests, and Apply/Clear controls<br>• Hidden until the filter button is pressed | • CampsiteBrowseModel<br>• CampsiteBrowseController |

### CampsiteSummaryCard

*User stories: 01.01.04*

| Responsibilities | Collaborators |
| --- | --- |
| • Shows one campsite's name, location, maximum occupancy, rating, and preview photo | • Campsite<br>• CampsiteRepository |

### CampsiteDetailModel

*User stories: 01.01.05, 02.02.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Holds the campsite being viewed, loading and error state<br>• Holds the generated QR code image | • Campsite<br>• CampsiteDetailController |

### CampsiteDetailController

*User stories: 01.01.05, 01.13.01, 02.02.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Loads one campsite, and refreshes it after a new rating<br>• Generates and hides a QR code that links to the campsite | • CampsiteDetailModel<br>• CampsiteRepository |

### CampsiteDetailView

*User stories: 01.01.05, 01.01.06, 02.02.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Shows name, location, description, occupancy, amenities, rules, policy, photos, and map<br>• Hosts the lottery join section and feedback section<br>• Shows the QR code for owners | • CampsiteDetailModel<br>• CampsiteDetailController<br>• CampsiteMap<br>• CampsitePhotoGallery<br>• CampsiteLotteryView<br>• CampsiteFeedbackView |

### CampsiteMap

*User stories: 01.01.05, 02.01.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Displays a campsite's latitude/longitude on a map | • Campsite<br>• CampsiteDetailView<br>• CampsiteFormView |

### CampsitePhotoGallery

*User stories: 01.01.05, 03.03.01, 03.06.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Shows a campsite's photos as a gallery and a single full-size image viewer<br>• Offers a remove action when used by the admin | • CampsiteRepository<br>• CampsiteDetailView<br>• AdminImageBrowseView |

### CampsiteFormView

*User stories: 02.01.01 to 02.01.03*

| Responsibilities | Collaborators |
| --- | --- |
| • Form to register or edit a campsite: details, rules, policy, availability, location, and photos<br>• Geocodes the typed address to latitude/longitude | • OwnerController<br>• CampsiteImageService<br>• CampsiteMap |

### CampsiteImageService

*User stories: 02.01.02, 02.01.03*

| Responsibilities | Collaborators |
| --- | --- |
| • Turns a picked photo into a full-size and a preview JPEG (PreparedCampsiteImages) | • OwnerController<br>• CampsiteFormView |

### OwnerController

*User stories: 02.01.01 to 02.01.04, 02.03.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Loads the owner's campsites<br>• Registers, updates, and removes campsites, with their photos<br>• Clears validation errors | • CampsiteOwnerUser<br>• CampsiteRepository<br>• Campsite |

### CampsiteListView

*User stories: 02.01.04, 02.03.01, 02.06.01, 03.11.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Owner dashboard: lists owned campsites with edit and delete actions<br>• Shows booked and available dates per campsite<br>• Offers shortcut cards to reservations, lotteries, and waitlists | • OwnerController<br>• CamplyActionCard<br>• CampsiteFormView |

### QRcodeScannerModel

*User stories: 01.12.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Holds scanning state, the scanned campsite ID to open, and errors | • QRcodeScannerController |

### QRcodeScannerController

*User stories: 01.12.01, 01.01.06*

| Responsibilities | Collaborators |
| --- | --- |
| • Resolves a scanned QR code to a campsite ID and checks the campsite exists<br>• Handles cancel, failure, and navigation to the details screen | • QRcodeScannerModel<br>• CampsiteRepository |

### QRcodeScannerView

*User stories: 01.12.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Shows the camera scanner and reports scanned codes | • QRcodeScannerController |

### CampsiteRepository (interface; implemented by FirestoreCampsiteRepository)

*User stories: 01.01.01 to 01.01.05, 02.01.01 to 02.01.03, 02.03.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Reads all campsites, one campsite, and an owner's campsites<br>• Saves a campsite with its photos<br>• Reads photo previews and full photos<br>• Deletes a campsite<br>• Looks up campsite names (getCampsiteNames extension) | • Campsite<br>• All campsite, lottery, reservation, and admin controllers |

# Lottery System

### Lottery

*User stories: 02.04.01 to 02.04.08*

| Responsibilities | Collaborators |
| --- | --- |
| • Stores owner, campsite IDs, registration, booking, and stay periods<br>• Stores number of winners, waitlist count and capacity, and status (open, drawn, booking, closed)<br>• Knows participating owners and whether other owners may contribute campsites<br>• Checks registration open, upcoming, editable, and duplicate (clashes) rules<br>• Validates its settings | • Campsite<br>• LotteryRepository<br>• LotteryCreateModel |

### LotteryEntry

*User stories: 01.03.01, 01.03.02, 01.04.03*

| Responsibilities | Collaborators |
| --- | --- |
| • Knows one entrant's status in a lottery (waiting, won, lost) and opportunity status<br>• Checks whether the entrant can still decline or confirm a reservation | • LotteryEntryRepository<br>• LotteryOpportunityController |

### WaitingList

*User stories: 01.02.01, 01.02.02, 02.04.07*

| Responsibilities | Collaborators |
| --- | --- |
| • Knows its members and capacity<br>• Applies join rules (registration open, already joined, full) and leave rules | • WaitingListModel |

### WaitingListModel

*User stories: 01.02.01, 01.02.02*

| Responsibilities | Collaborators |
| --- | --- |
| • Holds one entrant's join state for one lottery<br>• Joins and leaves the waiting list through the repository | • WaitingListRepository<br>• WaitingList<br>• WaitingListController |

### WaitingListController

*User stories: 01.02.01, 01.02.02*

| Responsibilities | Collaborators |
| --- | --- |
| • Forwards join and leave actions to the model | • WaitingListModel |

### WaitingListView

*User stories: 01.02.01, 01.02.02*

| Responsibilities | Collaborators |
| --- | --- |
| • Shows the Join / Leave waiting list button and its state | • WaitingListModel<br>• WaitingListController |

### CampsiteLotteryModel

*User stories: 01.01.06, 01.02.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Loads the active lottery for one campsite and the entrant's saved membership<br>• Creates the WaitingListModel for it | • WaitingListRepository<br>• WaitingListModel<br>• CampsiteLotteryController |

### CampsiteLotteryController

*User stories: 01.01.06*

| Responsibilities | Collaborators |
| --- | --- |
| • Asks the model to load the campsite's lottery | • CampsiteLotteryModel |

### CampsiteLotteryView

*User stories: 01.01.06, 01.02.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Shows the lottery section on campsite details, or that none is active | • CampsiteLotteryModel<br>• CampsiteLotteryController<br>• WaitingListView |

### WaitingListRepository (interface; implemented by FirestoreWaitingListRepository)

*User stories: 01.02.01, 01.02.02*

| Responsibilities | Collaborators |
| --- | --- |
| • Finds the active lottery for a campsite (ActiveWaitingList)<br>• Saves join and leave under the lottery's entries | • CampsiteLotteryModel<br>• WaitingListModel |

### EntrantLotteryModel

*User stories: 01.02.01, 01.03.01, 01.03.02*

| Responsibilities | Collaborators |
| --- | --- |
| • Holds the lotteries the entrant joined, loading and error state | • Lottery<br>• EntrantLotteryController |

### EntrantLotteryController

*User stories: 01.02.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Loads the entrant's joined lotteries | • EntrantLotteryModel<br>• LotteryRepository |

### EntrantLotteryView

*User stories: 01.02.01, 01.04.03*

| Responsibilities | Collaborators |
| --- | --- |
| • Lists the entrant's joined lotteries and their information<br>• Opens a lottery's result and opportunity | • EntrantLotteryModel<br>• LotteryOpportunityView |

### LotteryOpportunityModel

*User stories: 01.04.03*

| Responsibilities | Collaborators |
| --- | --- |
| • Holds the entrant's entry, any related reservation, and decline state | • LotteryEntry<br>• Reservation<br>• LotteryOpportunityController |

### LotteryOpportunityController

*User stories: 01.04.03*

| Responsibilities | Collaborators |
| --- | --- |
| • Loads the entrant's lottery entry and related reservation<br>• Declines a reservation opportunity | • LotteryOpportunityModel<br>• LotteryEntryRepository<br>• ReservationRepository<br>• BookingService |

### LotteryOpportunityView

*User stories: 01.04.03*

| Responsibilities | Collaborators |
| --- | --- |
| • Shows the lottery result, related reservation, and accept/decline actions | • LotteryOpportunityModel<br>• LotteryOpportunityController |

### LotteryEntryRepository (interface; implemented by FirestoreLotteryEntryRepository)

*User stories: 01.04.03*

| Responsibilities | Collaborators |
| --- | --- |
| • Reads one entrant's lottery entry<br>• Records a declined opportunity (DeclineResult) | • LotteryEntry<br>• LotteryOpportunityController<br>• ReservationBookingController |

### LotteryBookingModel

*User stories: 01.04.01, 01.04.02*

| Responsibilities | Collaborators |
| --- | --- |
| • Holds the lottery and campsite a winner is booking<br>• Holds campsite choices for a multi-campsite lottery and the chosen one | • Lottery<br>• Campsite<br>• LotteryBookingController |

### LotteryBookingController

*User stories: 01.04.01, 01.04.02*

| Responsibilities | Collaborators |
| --- | --- |
| • Loads the lottery's campsite(s) for booking<br>• Records which campsite the winner chose | • LotteryBookingModel<br>• CampsiteRepository |

### LotteryCampsiteChoiceView

*User stories: 01.04.02*

| Responsibilities | Collaborators |
| --- | --- |
| • Lets the winner of a multi-campsite lottery choose which campsite to book | • LotteryBookingModel<br>• LotteryBookingController<br>• CampsiteSummaryCard |

### LotteryCreateModel

*User stories: 02.04.01 to 02.04.08*

| Responsibilities | Collaborators |
| --- | --- |
| • Holds the owner's campsites and the selected ones<br>• Holds registration, booking, and stay periods, winner count, waitlist capacity, and shared flag<br>• Starts a new form or fills it from an existing lottery<br>• Validates the form and builds a Lottery | • Lottery<br>• Campsite<br>• LotteryCreateController |

### LotteryCreateController

*User stories: 02.04.01 to 02.04.08*

| Responsibilities | Collaborators |
| --- | --- |
| • Loads the owner's campsites<br>• Forwards form edits to the model<br>• Validates and saves a new or edited lottery, rejecting duplicates | • LotteryCreateModel<br>• LotteryRepository<br>• CampsiteRepository |

### LotteryCreateView

*User stories: 02.04.01 to 02.04.08*

| Responsibilities | Collaborators |
| --- | --- |
| • Form to create or edit a lottery | • LotteryCreateModel<br>• LotteryCreateController<br>• CamplyCalendar |

### UpdateLotteryModel

*User stories: 02.04.06, 02.04.08*

| Responsibilities | Collaborators |
| --- | --- |
| • Holds the owner's lotteries, their campsites, and partner campsites in shared lotteries | • Lottery<br>• Campsite<br>• UpdateLotteryController |

### UpdateLotteryController

*User stories: 02.04.06, 02.04.08*

| Responsibilities | Collaborators |
| --- | --- |
| • Loads the owner's lotteries, campsites, and other owners' contributed campsites | • UpdateLotteryModel<br>• LotteryRepository<br>• CampsiteRepository |

### UpdateLotteryView

*User stories: 02.04.06, 02.04.08*

| Responsibilities | Collaborators |
| --- | --- |
| • Lists the owner's open lotteries and their settings<br>• Opens create, edit, and shared lotteries | • UpdateLotteryModel<br>• UpdateLotteryController<br>• LotteryCreateView<br>• SharedLotteryView |

### SharedLotteryModel

*User stories: 02.04.08*

| Responsibilities | Collaborators |
| --- | --- |
| • Holds open shared lotteries, their campsite names, and the owner's campsites that can still be added<br>• Holds contribution status | • Lottery<br>• Campsite<br>• SharedLotteryController |

### SharedLotteryController

*User stories: 02.04.08*

| Responsibilities | Collaborators |
| --- | --- |
| • Loads shared lotteries open to contributions<br>• Adds the owner's campsite to a shared lottery | • SharedLotteryModel<br>• LotteryRepository<br>• CampsiteRepository |

### SharedLotteryView

*User stories: 02.04.08*

| Responsibilities | Collaborators |
| --- | --- |
| • Shows shared lotteries and lets an owner add their campsites | • SharedLotteryModel<br>• SharedLotteryController |

### OwnerWaitlistModel

*User stories: 02.09.01, 02.10.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Holds the owner's lotteries (OwnerWaitlistLottery) and each lottery's entrants (WaitlistEntrant)<br>• Holds the selected lottery and the notification being written and sent | • OwnerWaitlistController |

### OwnerWaitlistController

*User stories: 02.09.01, 02.10.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Loads the owner's lotteries and the entrants of the selected one<br>• Sends a notification to every entrant on a lottery's waitlist | • OwnerWaitlistModel<br>• OwnerWaitlistRepository<br>• CampsiteRepository<br>• RecipientNameRepository<br>• NotificationService |

### OwnerWaitlistView

*User stories: 02.09.01, 02.10.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Shows the owner's lotteries and who joined each one<br>• Lets the owner write and send a notification to them | • OwnerWaitlistModel<br>• OwnerWaitlistController |

### OwnerWaitlistRepository (interface; implemented by FirestoreOwnerWaitlistRepository)

*User stories: 02.09.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Reads the owner's lotteries (including shared ones with their campsites)<br>• Reads a lottery's entrants | • OwnerWaitlistController<br>• Lottery |

### LotteryRepository (interface; implemented by FirestoreLotteryRepository)

*User stories: 01.02.01, 02.04.01 to 02.04.08*

| Responsibilities | Collaborators |
| --- | --- |
| • Reads all lotteries, one lottery, an owner's lotteries, and an entrant's joined lotteries<br>• Creates and updates lotteries<br>• Reads shared lotteries and adds an owner's campsite to one | • Lottery<br>• Lottery and reservation controllers<br>• ProfileRemovalController |

### LotteryDraw (functions)

*User stories: 02.05.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Decides whether a lottery's draw is due (Alberta time)<br>• Selects N random winners from the entrants | • LotteryDrawRepository<br>• LotteryDrawService |

### LotteryDrawService

*User stories: 02.05.01, 01.03.01, 01.03.02*

| Responsibilities | Collaborators |
| --- | --- |
| • Keeps checking for lotteries whose registration has ended<br>• Draws them and marks them drawn<br>• Sends win and lose notifications | • LotteryDrawRepository<br>• NotificationService |

### LotteryDrawRepository (interface; implemented by FirestoreLotteryDrawRepository)

*User stories: 02.05.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Draws every due lottery in a transaction and records winners and losers (RecordedDraw)<br>• Marks a lottery as drawn | • LotteryDraw<br>• LotteryDrawService |

# Booking and Reservations

### Reservation

*User stories: 01.04.01, 01.06.01, 01.06.02, 01.07.01, 02.07.01 to 02.07.03, 02.08.01, 02.11.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Stores entrant, campsite, lottery, dates, and status (confirmed, cancelled, rejected)<br>• Records that the campsite rules were acknowledged<br>• Checks whether it is active or past | • DateRange<br>• ReservationRepository |

### BookingService

*User stories: 01.04.01, 01.04.03*

| Responsibilities | Collaborators |
| --- | --- |
| • Returns a campsite's available dates<br>• Checks that chosen dates are valid, available, and do not overlap other reservations<br>• Checks for an existing reservation from the same lottery | • Campsite<br>• DateRange<br>• Reservation |

### ReservationBookingModel

*User stories: 01.04.01, 01.05.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Holds the booking screen state: loading, valid dates, error, confirmed | • ReservationBookingController |

### ReservationBookingController

*User stories: 01.04.01, 01.04.02, 01.05.01, 02.11.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Validates chosen dates and returns blocked dates<br>• Checks the winner's lottery entry is still valid<br>• Confirms and saves the reservation<br>• Sends the reservation confirmation | • BookingService<br>• ReservationRepository<br>• LotteryRepository<br>• LotteryEntryRepository<br>• NotificationService<br>• ReservationBookingModel |

### ReservationBookingView

*User stories: 01.04.01, 01.05.01, 02.11.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Lets a winner pick dates, read and accept the rules and cancellation policy, and confirm | • ReservationBookingModel<br>• ReservationBookingController<br>• CamplyCalendar |

### ActiveReservationsModel

*User stories: 01.06.01, 01.06.02, 01.07.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Holds the entrant's reservations (ActiveReservationItem) and filters<br>• Holds the selected reservation and cancellation state | • Reservation<br>• ActiveReservationsController |

### ActiveReservationsController

*User stories: 01.06.01, 01.06.02, 01.07.01, 01.07.02*

| Responsibilities | Collaborators |
| --- | --- |
| • Loads the entrant's reservations with campsite details<br>• Filters by category (active, past, cancelled, rejected)<br>• Cancels a reservation and sends the cancellation confirmation | • ActiveReservationsModel<br>• ReservationRepository<br>• CampsiteRepository<br>• NotificationService |

### ActiveReservationsView

*User stories: 01.06.01, 01.06.02, 01.07.01, 02.12.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Lists, filters, and shows details of the entrant's reservations<br>• Offers cancel and message-owner actions | • ActiveReservationsModel<br>• ActiveReservationsController<br>• FilterChips |

### OwnerReservationsModel

*User stories: 02.07.01, 02.07.02, 02.08.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Holds reservations per owned campsite (OwnerCampsiteReservations) and entrant names<br>• Holds filters, selected campsite and reservation, and rejection state | • Reservation<br>• OwnerReservationsController |

### OwnerReservationsController

*User stories: 02.07.01, 02.07.02, 02.08.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Loads reservations for every owned campsite<br>• Filters and counts reservations by category<br>• Rejects a reservation after confirmation | • OwnerReservationsModel<br>• CampsiteRepository<br>• ReservationRepository<br>• RecipientNameRepository |

### OwnerReservationsView

*User stories: 02.07.01, 02.07.02, 02.08.01, 02.12.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Shows each campsite's reservations, filters, and details<br>• Offers reject and message-entrant actions | • OwnerReservationsModel<br>• OwnerReservationsController<br>• FilterChips |

### ReservationRepository (interface; implemented by FirestoreReservationRepository)

*User stories: 01.04.01, 01.06.01, 01.07.01, 02.07.01, 02.08.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Reads reservations for an entrant or a campsite<br>• Creates a reservation<br>• Cancels (entrant) and rejects (owner) a reservation | • Reservation<br>• Reservation and lottery controllers<br>• ProfileRemovalController |

# Communication

### Notification

*User stories: 01.03.01, 01.03.02, 01.05.01, 01.07.02, 02.10.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Knows sender, recipient, origin (system or owner), type, title, content, related lottery or reservation, time, and read flag<br>• NewNotification describes one to be sent; SendResult reports created or already existing | • NotificationService<br>• NotificationRepository |

### SentNotification

*User stories: 02.10.02, 03.08.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Groups notification records for the same event into one sent notification with its recipients<br>• Gives a preview and its source | • Notification<br>• NotificationsController |

### NotificationService

*User stories: 01.03.01, 01.03.02, 01.05.01, 01.07.02, 02.10.01, 03.01.01, 03.02.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Creates each notification once per event and recipient<br>• Sends lottery results, reservation confirmations and cancellations<br>• Sends removal notices when a lottery, campsite, reservation, or entrant is removed | • NotificationRepository<br>• Notification |

### NotificationsModel

*User stories: 01.03.01, 02.10.02, 03.08.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Holds received and sent notifications, the selected one, and recipient names<br>• Holds loading, read-marking, and error state | • Notification<br>• SentNotification<br>• NotificationsController |

### NotificationsController

*User stories: 01.03.01, 01.10.01, 02.10.02, 03.08.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Observes received, sent, or (for admins) all notifications for the chosen role<br>• Opens a notification and marks it read<br>• Shows device notifications unless the user opted out | • NotificationsModel<br>• NotificationRepository<br>• NotificationLogRepository<br>• RecipientNameRepository<br>• NotificationPreferenceModel |

### NotificationsView

*User stories: 02.10.02, 03.08.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Shows the notification list and details for the selected role<br>• Shows device notifications | • NotificationsModel<br>• NotificationsController<br>• RoleTabsView |

### NotificationRepository (interface; implemented by FirestoreNotificationRepository)

*User stories: 01.03.01, 02.10.02*

| Responsibilities | Collaborators |
| --- | --- |
| • Creates a notification if absent<br>• Observes received and sent notifications in real time<br>• Marks a notification as read | • NotificationService<br>• NotificationsController |

### NotificationLogRepository (interface; implemented by FirestoreNotificationLogRepository)

*User stories: 03.08.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Observes every notification in the app for the admin's log | • NotificationsController |

### RecipientNameRepository (interface; implemented by FirestoreRecipientNameRepository)

*User stories: 02.10.02*

| Responsibilities | Collaborators |
| --- | --- |
| • Looks up a user's display name by ID | • NotificationsController<br>• OwnerWaitlistController<br>• OwnerReservationsController<br>• InboxController<br>• MessageLogController<br>• AdminRatingController |

### NotificationPreferenceModel

*User stories: 01.10.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Holds whether device notifications are shown, plus saving and error state | • NotificationPreferenceController<br>• NotificationsController |

### NotificationPreferenceController

*User stories: 01.10.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Loads and saves the user's device notification preference | • NotificationPreferenceModel<br>• NotificationPreferenceRepository |

### NotificationPreferenceView

*User stories: 01.10.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Settings card with the device notification switch | • NotificationPreferenceModel<br>• NotificationPreferenceController |

### NotificationPreferenceRepository (interface; implemented by FirestoreNotificationPreferenceRepository)

*User stories: 01.10.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Reads and stores the device notification preference | • NotificationPreferenceController |

### Conversation

*User stories: 02.12.01, 03.12.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Knows owner, entrant, campsite, stay dates, and last update for one reservation's thread<br>• ConversationMessage knows sender, text (max 2000 characters), and time<br>• ConversationRole (owner or entrant) picks the user's side of a thread | • ConversationRepository<br>• MessageLogRepository |

### InboxModel

*User stories: 02.12.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Holds conversations, the open conversation's messages, the draft, and errors | • Conversation<br>• InboxController |

### InboxController

*User stories: 02.12.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Observes the user's conversations for a role<br>• Opens the conversation for a reservation<br>• Observes messages and sends the draft | • InboxModel<br>• ConversationRepository<br>• RecipientNameRepository |

### InboxView

*User stories: 02.12.01, 03.11.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Shows the conversation list and an open conversation with a message box | • InboxController<br>• InboxModel<br>• RoleTabsView |

### ConversationRepository (interface; implemented by FirestoreConversationRepository)

*User stories: 02.12.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Observes a user's conversations and a conversation's messages<br>• Opens (or creates) the conversation for a reservation<br>• Sends a message | • Conversation<br>• InboxController |

### MessageLogModel

*User stories: 03.12.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Holds owners with their conversations (MessageLogOwner) and the open history | • Conversation<br>• MessageLogController |

### MessageLogController

*User stories: 03.12.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Loads every logged owner-to-entrant conversation grouped by owner<br>• Loads one conversation's history | • MessageLogModel<br>• MessageLogRepository<br>• RecipientNameRepository |

### MessageLogView

*User stories: 03.12.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Lets the admin review owners' message histories | • MessageLogController<br>• MessageLogModel |

### MessageLogRepository (interface; implemented by FirestoreConversationRepository)

*User stories: 03.12.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Loads all logged conversations and one conversation's messages for an admin | • MessageLogController<br>• Conversation |

# Reviews and Ratings

### Rating

*User stories: 01.13.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Knows the entrant and star value (1 to 5)<br>• Validates values and averages a list of ratings | • FeedbackRepository<br>• RatingSummary |

### RatingSummary

*User stories: 01.13.01, 03.09.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Keeps a campsite's running rating count and sum<br>• Adds or replaces a rating, removes one, and computes the average | • Rating<br>• Campsite |

### Review

*User stories: 01.13.02, 03.10.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Knows the entrant, name, text, and time of a written review<br>• Validates review text | • FeedbackRepository<br>• AdminReviewRepository |

### CampsiteFeedbackModel

*User stories: 01.13.01, 01.13.02*

| Responsibilities | Collaborators |
| --- | --- |
| • Holds a campsite's reviews and ratings, the entrant's own rating, and drafts<br>• Holds submitting, error, and confirmation state | • Review<br>• Rating<br>• CampsiteFeedbackController |

### CampsiteFeedbackController

*User stories: 01.13.01, 01.13.02*

| Responsibilities | Collaborators |
| --- | --- |
| • Loads feedback for a campsite<br>• Submits the entrant's rating and refreshes the campsite average<br>• Submits a new review | • CampsiteFeedbackModel<br>• FeedbackRepository |

### CampsiteFeedbackView

*User stories: 01.13.01, 01.13.02*

| Responsibilities | Collaborators |
| --- | --- |
| • Shows star rating input, review box, and existing reviews on campsite details | • CampsiteFeedbackModel<br>• CampsiteFeedbackController |

### FeedbackRepository (interface; implemented by FirestoreFeedbackRepository)

*User stories: 01.13.01, 01.13.02*

| Responsibilities | Collaborators |
| --- | --- |
| • Reads and adds reviews<br>• Reads and saves ratings, updating the campsite's summary | • Review<br>• Rating<br>• CampsiteFeedbackController |

### AdminRatingModel

*User stories: 03.09.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Holds a campsite's ratings with entrant names (AdminRating)<br>• Holds the rating being removed and its status | • AdminRatingController |

### AdminRatingController

*User stories: 03.09.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Loads a campsite's ratings with names<br>• Removes a rating the admin confirms and refreshes the campsite | • AdminRatingModel<br>• AdminRatingRepository<br>• RecipientNameRepository |

### AdminRatingsView

*User stories: 03.09.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Lists a campsite's ratings so the admin can remove ones that violate policy | • AdminRatingModel<br>• AdminRatingController |

### AdminRatingRepository (interface; implemented by FirestoreAdminRatingRepository)

*User stories: 03.09.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Reads a campsite's ratings<br>• Removes one and updates the campsite's rating summary | • Rating<br>• RatingSummary<br>• AdminRatingController |

### AdminReviewModel

*User stories: 03.10.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Holds a campsite's reviews and the review being removed | • Review<br>• AdminReviewController |

### AdminReviewController

*User stories: 03.10.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Loads a campsite's reviews<br>• Removes a review the admin confirms | • AdminReviewModel<br>• AdminReviewRepository |

### AdminReviewsView

*User stories: 03.10.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Lists a campsite's reviews so the admin can remove ones that violate policy | • AdminReviewModel<br>• AdminReviewController |

### AdminReviewRepository (interface; implemented by FirestoreAdminReviewRepository)

*User stories: 03.10.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Reads and removes a campsite's reviews | • Review<br>• AdminReviewController |

# Settings

### AppPolicy (object)

*User stories: 01.11.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Holds the app policy and guidelines as titled sections (PolicySection) | • SettingsView |

### SettingsModel

*User stories: 01.11.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Knows whether the app policy is shown | • SettingsController |

### SettingsController

*User stories: 01.11.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Shows and hides the app policy | • SettingsModel |

### SettingsView

*User stories: 01.10.01, 01.11.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Shows the Settings page with the app policy<br>• Hosts other cards such as the notification preference | • SettingsModel<br>• SettingsController<br>• AppPolicy<br>• NotificationPreferenceView |

# Navigation and Shared UI

### NavigationModel

*User stories: 03.11.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Knows the current Screen and whether the navbar is shown<br>• Builds navbar items for one role, or merges them for a user holding several roles (entrant adds Browse, owner adds Campsites)<br>• Tells whether a screen is in the navbar, so missing entrant screens get shortcuts | • NavBarItem<br>• NavigationController<br>• CampsiteBrowseView |

### NavBarItem

| Responsibilities | Collaborators |
| --- | --- |
| • Knows a navbar item's screen, label, and icon | • NavigationModel<br>• CamplyBottomNavBar |

### NavigationController

| Responsibilities | Collaborators |
| --- | --- |
| • Navigates to a screen and handles navbar item clicks | • NavigationModel |

### CamplyBottomNavBar

*User stories: 03.11.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Displays the bottom navbar for every role the user holds | • NavigationModel<br>• NavigationController<br>• NavBarItem |

### CamplyActionCard

*User stories: 03.11.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Shows a clickable shortcut card with icon, title, and subtitle | • CampsiteListView<br>• CampsiteBrowseView |

### CamplyCalendar

*User stories: 01.04.01, 02.04.01*

| Responsibilities | Collaborators |
| --- | --- |
| • Lets the user pick a date range, greying out dates outside allowed ranges and showing blocked dates | • DateRange<br>• ReservationBookingView<br>• LotteryCreateView |

### FilterChips

*User stories: 01.06.02, 02.07.02*

| Responsibilities | Collaborators |
| --- | --- |
| • Shows a row of multi-select filter buttons | • ActiveReservationsView<br>• OwnerReservationsView |

### CamplyComponents

| Responsibilities | Collaborators |
| --- | --- |
| • Provides the shared screen layout, cards, buttons, text fields, messages, and confirmation dialog | • All views |

### LoadingView / ErrorView

| Responsibilities | Collaborators |
| --- | --- |
| • Show the startup loading and error screens | • CamplyApp |

# Application

### MainActivity

| Responsibilities | Collaborators |
| --- | --- |
| • Android entry point; sets the Compose content to CamplyApp | • CamplyApp |

### CamplyApp

*User stories: all*

| Responsibilities | Collaborators |
| --- | --- |
| • Shows loading, signup, main app, or error based on UserModel startup state<br>• Creates the Firestore repositories, models, controllers, and views and wires them together<br>• Starts LotteryDrawService<br>• Routes each Screen to its view, including role tabs for Inbox and Notifications | • UserModel<br>• NavigationModel<br>• RoleViewSelection<br>• LotteryDrawService<br>• All views |
