# Camply

Camply is an Android campsite reservation application developed for CMPUT 301 at the University of Alberta during Fall 2026.

The application allows entrants to discover campsites, participate in reservation lotteries, and manage reservations. Campsite owners can manage their campsites, lotteries, and reservations, while administrators oversee platform content and users.

Camply is developed using Kotlin, Jetpack Compose, and Firebase.

## Getting Started

1. Clone this repository.
2. Open the `Code` directory in Android Studio.
3. Allow Gradle to sync and download the required dependencies.
4. Select an Android emulator or physical Android device.
5. Build and run the application.

## Project Documentation

Project documentation and development progress are maintained in the following locations:

- [GitHub Wiki](https://github.com/CMPUT301F26Camply/camply-camping/wiki): Project documentation, implementation plans, UML diagrams, and UI designs.
- [Product Backlog and User Stories](https://github.com/CMPUT301F26Camply/camply-camping/issues): User stories, acceptance criteria, and issue tracking.
- [Pull Requests](https://github.com/CMPUT301F26Camply/camply-camping/pulls?q=is%3Apr): Implementation history, code reviews, and team contributions.

## AI Usage Disclosure

This section documents the use of generative AI tools during the development of Camply. Usage is recorded by project part and deliverable, including the tools used, their purpose, and the extent of their contribution.

<details>
<summary><strong>Project Part 4</strong></summary>

**Contributor:** Yifan Zhou (`whiteonion157`)   
**AI Provider:** SpaceX   
**Tool:** Cursor (Grok 4.7)   
**Date Used:** November, 2026

#### Admin Panel View (for US 03.04.01 and  US 03.05.01)

- **Prompt:** "Instead of having all the admin functionality occupying its own place in the nav bar, we would have an admin panel that will have all the admin functionality. Walk me through the implementation of such panel."
- **Extent of Use:** Create the skeleton of the view. The generated view was reviewed and then adjusted: the title was changed to "Admin Functionality", the blue card labels were removed, the button text was changed, and a visible Back button was added on the campsite owner list and the profile list.

**Contributor:** Nguyen Hoang Long Dinh	(`nguyenh2-debug`)   
**AI Provider:** OpenAI   
**Tool:** Codex   
**Date Used:** November 24, 2026   

#### Owner Past Reservations (US 02.07.02)

- **Purpose:** Assisted with implementing category filtering on the owner campsite overview, matching reservation counts, and preserving filters through reservation navigation.
- **Extent of Use:** Generated changes to the reservation controller, model, and Compose view, plus unit and UI tests for past reservations, empty categories, and navigation.

#### Owner Reservations and Reservation Messaging

- **Stories:** US 02.07.03, US 02.08.01, US 02.12.01, US 01.14.01, and US 03.12.01.
- **Purpose:** Used OpenAI Codex in November 2026 to support owner reservation filtering and rejection, two-way reservation messaging, and read-only admin message logs.
- **Extent of Use:** Assisted with Kotlin controllers, models, repositories, and Compose views, Firestore rules for message access, and unit and UI tests. The cancelled-reservation story reused the reservation category filters, with dedicated UI coverage.

**Contributor:** Khoi Nguyen (`Khoi-Nguyen-Xuan`)
**AI Provider:** Anthropic
**Tool:** Claude Code (Claude Opus)
**Date Used:** November 2026

#### Owner Waitlist (US 02.09.01)
- **Prompt:** "Look at what my teammates have already built for lotteries and campsites, and walk me through the flow I should follow to build the owner waitlist screen."
- **Purpose:** Used to review the existing code and teammates' work, explain how the lottery and campsite data fit together, and guide the order of implementation in small MVC increments.
- **Extent of Use:** After the flow was agreed, it assisted with the waitlist model, repository, controller, and Compose screen. Any generated code was carefully reviewed, tested on the emulator against existing data, and adjusted before committing.

####  Admin Rating Removal (US 03.09.01)
- **Prompt:**  "Check how my teammate stores ratings and the rating summary, and guide me on the flow for letting an admin remove a rating while keeping the average correct."
- **Purpose:** Used to review a teammate's ratings implementation, explain how ratings, the rating summary, and the campsite average relate, and guide the plan for removal.
- **Extent of Use:** Assisted with the Firestore transaction for removing a rating and updating the average, the model, controller, and Compose view with a confirmation dialog. 

**Contributor:** Filip Kosmajac (`fkosmajac`)  
**AI Provider:** OpenAI  
**Tool:** ChatGPT (GPT-6 and GPT-6.2)  
**Date Used:** November 2026

#### Part 4 Implementation Planning and Documentation

- **Initial Prompt:** "Given all of our 66 user stories and the previous Halfway Implementation Plan (these stories have been completed, in the halfway plan), I would like to create similar documentation that encompasses all 66 user stories, identifies what has already been implemented, and outlines the remaining work, dependencies, and implementation approach/order for the final project submission"
- **Follow-up Prompts:** Multiple follow-up prompts were used to further review and refine the plan, including verifying user story coverage, reviewing dependencies, adjusting the proposed implementation order, identifying potential gaps, and improving the organization and formatting of the documentation.
- **Purpose:** Used ChatGPT to assist with developing and refining the Part 4 Implementation Plan. This included reviewing the remaining user stories, checking dependencies and alignment with project requirements, and organizing the proposed implementation approach into a Markdown document.
- **Extent of Use:** Moderate assistance with reviewing, organizing, and refining the implementation plan and its documentation. ChatGPT provided feedback and suggested revisions, which were evaluated and incorporated where appropriate. Final implementation decisions, story assignments, and documentation were reviewed and approved by the team.

#### UI Redesign and Shared Component Implementation

- **Prompts and References:** Multiple prompts and follow-up discussions were used throughout the initial UI redesign and its continued development. The relevant prompts, purposes, and extent of AI assistance are documented directly in the following source files:
  - [CamplyComponents.kt](Code/app/src/main/java/com/example/camply/shared/view/CamplyComponents.kt): Redesign of shared Jetpack Compose components, including buttons, cards, text fields, and reusable selection inputs.
  - [Theme.kt](Code/app/src/main/java/com/example/camply/ui/theme/Theme.kt): Material 3 theme redesign, including four color presets and updated light/dark color schemes.
  - [CampsiteBrowseView.kt](Code/app/src/main/java/com/example/camply/campsite/view/CampsiteBrowseView.kt): Visual updates to campsite browsing, search results, filters, dropdowns, and layout spacing.
  - [CampsiteSummaryCard.kt](Code/app/src/main/java/com/example/camply/campsite/view/CampsiteSummaryCard.kt): Redesign of campsite summary cards, including promotional image previews, placeholders, and updated styling.
  - [CampsiteOwnerView.kt](Code/app/src/main/java/com/example/camply/user/view/CampsiteOwnerView.kt): Redesign of the campsite owner dashboard, management action cards, and campsite listings.
  - [CampsiteFormView.kt](Code/app/src/main/java/com/example/camply/campsite/view/CampsiteFormView.kt): Redesign of campsite registration and editing, including promotional photo management, cover-photo selection, validation feedback, rules and cancellation policies, and interactive campsite location selection.
  - [CampsiteDetailView.kt](Code/app/src/main/java/com/example/camply/campsite/view/CampsiteDetailView.kt): Redesign of the campsite details screen, including photo display, saved map location, campsite information, and owner editing controls.
  - [CampsiteMap.kt](Code/app/src/main/java/com/example/camply/campsite/view/CampsiteMap.kt): Assistance with researching mapping options and implementing a reusable MapLibre map component for campsite location selection and display.
  - [CampsitePhotoGallery.kt](Code/app/src/main/java/com/example/camply/campsite/view/CampsitePhotoGallery.kt): Implementation assistance for a reusable photo gallery with thumbnails, Firestore image loading, full screen viewing, zoom gestures, photo navigation, optional image removal controls, and direct viewing of individual profile images.
  - [CampsiteImageService.kt](Code/app/src/main/java/com/example/camply/campsite/service/CampsiteImageService.kt): Assistance with campsite image processing, including bitmap decoding, resizing, JPEG compression, image orientation, and error handling.
  - [CamplyCalendar.kt](Code/app/src/main/java/com/example/camply/shared/view/CamplyCalendar.kt): Assistance with designing and implementing a reusable interactive calendar component, including date range selection, allowed and blocked dates, range validation, and selection controls.
  - [LotteryCreateView.kt](Code/app/src/main/java/com/example/camply/lottery/view/LotteryCreateView.kt): Assistance with redesigning the lottery creation and editing interface into a reusable form, including calendar integration, campsite selection, optional waitlist capacity input, validation feedback, and a review and confirmation step.
  - [ReservationBookingView.kt](Code/app/src/main/java/com/example/camply/reservations/view/ReservationBookingView.kt): Assistance with redesigning the reservation booking interface, including calendar integration, unavailable date handling, automatic date validation, and booking confirmation feedback.
- **Testing Assistance:** Additional AI assistance is documented in the following test files:
  - [CampsiteImageServiceTest.kt](Code/app/src/androidTest/java/com/example/camply/campsite/service/CampsiteImageServiceTest.kt): Assistance with Android instrumented tests for image compression, dimensions, aspect ratios, orientation, and error handling.
  - [CampsiteFormTest.kt](Code/app/src/androidTest/java/com/example/camply/CampsiteFormTest.kt): Assistance with a Compose UI test helper for locating editable text fields inside tagged shared input components.
  - [CamplyCalendarTest.kt](Code/app/src/androidTest/java/com/example/camply/CamplyCalendarTest.kt): Assistance with implementing Compose UI tests for calendar navigation, date range selection, existing selections, date restrictions, clearing selections, and confirmation behaviour.
- **Purpose:** Used ChatGPT to assist with continuing the Camply UI redesign, improving visual consistency across existing screens, and implementing selected campsite-related functionality. This included refining reusable Jetpack Compose components, updating Material 3 styling, improving campsite registration and detail screens, integrating campsite photo management and galleries, supporting interactive map location selection, and redesigning the lottery creation, editing, and reservation booking interfaces.
- **Extent of Use:** Substantive assistance with UI design, Kotlin/Jetpack Compose implementation, campsite image processing, map integration, and code refinement. Additional assistance was used for specific test implementations and troubleshooting, as documented in the corresponding test files. Suggested implementations were reviewed, adjusted, and manually tested before incorporation into the project. The overall redesign direction was discussed and agreed upon by the team.

#### Admin Image Browsing (US 03.06.01)

- **Prompts and References:** The relevant prompts and AI assistance declaration are documented directly in the following source file:
  - [AdminImageBrowseView.kt](Code/app/src/main/java/com/example/camply/user/view/AdminImageBrowseView.kt): Assistance with designing and implementing the admin image browsing interface, including searchable browsing lists, image statistics, image previews, navigation, and integration with the existing reusable photo gallery and full-screen image viewer.
- **Purpose:** Used ChatGPT to assist with implementing a consistent administrative interface for browsing and inspecting uploaded campsite promotional images and user profile images.
- **Extent of Use:** Substantive assistance with the design, Kotlin/Jetpack Compose implementation, and refinement of the image browsing interface, as documented in the corresponding source file.

#### Profile Image Management (US 01.08.02)

- **Prompts and References:** AI assistance was used for specific portions of the profile image implementation. The relevant prompts and usage declarations are documented directly in the following source files:
  - [ProfileImageService.kt](Code/app/src/main/java/com/example/camply/user/service/ProfileImageService.kt): Assistance with reading selected images, bitmap decoding, resizing while preserving aspect ratio, JPEG compression, and error handling.
  - [UserProfileView.kt](Code/app/src/main/java/com/example/camply/user/view/UserProfileView.kt): Assistance with setting up Android's photo picker in Jetpack Compose and handling the selected image URI.
- **Purpose:** Used ChatGPT to assist with image processing and integrating Android's photo picker into the profile screen.
- **Extent of Use:** Substantive assistance with implementing the image processing service, including resizing, compression, and error handling. Additional assistance was used specifically for the photo picker launcher and selected image handling in `UserProfileView.kt`. The suggested code was reviewed and adjusted before incorporation into the project.

#### Firebase Security Rules and Administrative Configuration

- **Prompts and References:** Multiple prompts and follow-up discussions were used to review and refine Firebase Firestore security rules, troubleshoot permission errors, and configure Firebase Authentication custom claims for administrative message log access (US 03.12.01).
- **Purpose:** Used ChatGPT to assist with configuring Firebase security rules, resolving access control issues, and developing Firebase Admin SDK scripts for assigning custom authentication claims while preserving existing claims.
- **Extent of Use:** Substantive assistance with reviewing, generating, and refining Firestore security rules and Firebase Admin SDK scripts. Suggested configurations were reviewed and adapted to the application's requirements before being applied to the project's Firebase environment.

**Contributor:** Laviza Nofal (`no-viza`)  
**AI Provider:** Figma  
**Tool:** Figma AI Agent  
**Date Used:** November 2026 
#### UI Mockups and StoryBoard

- **Prompts and References:** "Can you change this QR code screen so that the QR code does not reference anything real"
- **Purpose:** Used Figma's integrated agent to assist with updating UI mockups and storyboards to that the screens stay consistent.
- 
- **Prompts and References:** "Can you change this pointer icon so that it is a little smaller so that it does not cover the thing its pointing at?"
- **Purpose:** Used Figma's integrated agent to assist with updating UI mockups and storyboards to that the screens stay consistent.
</details>


</details>

<details>
<summary><strong>Project Part 3</strong></summary>

**Contributor:** Ayesha Junaid (`junaidayesha92-code`)  
**AI Provider:** Anthropic   
**Tool:** Claude  
**Date Used:** November 2026

#### Campsite UI

- **Prompt:**  Using the description and user story images I've provided, give me a step by step guide to implement the UI portion of the user stories. follow the colour schemes ive provided
- **Purpose:** Used Claude to get help implementing UI screens for US 01.01.01 - 01.01.05
- **Extent of Use:** Moderate assistance with following a step by step guide to implement the UI

**Contributor:** Khoi Nguyen (`Khoi-Nguyen-Xuan`)
**AI Provider:** Anthropic
**Tool:** Claude Code (Claude Opus)
**Date Used:** November 2026

#### Owner Sent Notifications (US 02.10.02)
- **Prompt:** "Look at how my teammate stores notifications and walk me through the flow I should follow so an owner can see the notifications they have sent and who received them."
- **Purpose:** Used to review a teammate's shared notification model, repository, and service, explain how sent notifications could be grouped by event and linked to recipients, and guide the order of implementation in small MVC increments.
- **Extent of Use:** After the flow was agreed, it assisted with grouping sent notifications, the recipient name lookup, the model and controller, and the notification list and details screens, plus unit and UI tests. Any generated code was carefully reviewed, tested on the emulator against existing data, and adjusted before committing.

#### Active Reservations (US 01.06.01)
- **Prompt:** "Check how reservations and campsites are stored, and guide me on the flow for showing an entrant their active reservations with the campsite details and dates."
- **Purpose:** Used to review the existing reservation and campsite data, explain how to decide whether a reservation is still active, and guide the plan for the list and details screens.
- **Extent of Use:** Assisted with the active reservation check, loading reservations with their campsites, the model and controller, and the reservations list and details screens, plus unit and UI tests. Any generated code was reviewed, tested on the emulator, and connected to the app's navigation.
- 
</details>

<details>
<summary><strong>Project Part 2</strong></summary>   
   
**Contributor:** Filip Kosmajac (`fkosmajac`)  
**AI Provider:** OpenAI  
**Tool:** ChatGPT  
**Date Used:** October 2026

#### Product Backlog

- **Purpose:** Used ChatGPT to assist with reviewing and improving user story interpretations, acceptance criteria, and relationships between campsite owner and administrator requirements.
- **Extent of Use:** Moderate assistance with reviewing and revising written backlog content. Resulting content was reviewed and adjusted before being included in GitHub Issues.

#### Halfway Checkpoint Planning and Documentation

- **Purpose:** Used ChatGPT to review an initial halfway checkpoint implementation plan, including the proposed user story selection and development process. ChatGPT assisted with cross referencing story dependencies, checking alignment with project requirements, identifying potential gaps or inconsistencies, and suggesting refinements to the proposed scope and implementation order. It also assisted with organizing, editing, and formatting the Halfway Implementation Plan in Markdown.
- **Extent of Use:** Moderate assistance with reviewing and refining the initial plan and preparing its documentation. ChatGPT provided feedback and suggested improvements, which were evaluated and incorporated where appropriate. The final story selection, implementation approach, and documentation were reviewed and approved by the team.

**Contributor:** Laviza Nofal (`no-viza`)  
**AI Provider:** Figma  
**Tool:** Figma's AI assistant   
**Date Used:** October 2026

#### UI Mockups

- **Purpose:** Used Figma's AI bot to assist with minor formatting issues during the UI design.
- **Extent of Use:** Minimal assistance to help with formatting/ alignment of a few icons during the design process.
- **Prompts**:
- 1- "For the selected icon, change its border to white and make the background black"
- 2- "Replace the selected icon with the "inbox icon" that I have on the inbox screen"


**Contributor:** Khoi Nguyen (`khuivagorou`)  
**AI Provider:** OpenAI
**Tool:** ChatGPT   
**Date Used:** October 2026

#### CRC card descriptions 

- **Purpose:** Used ChatGPT to refine the wording of some CRC card descriptions for better cohesion and readability.
- **Extent of Use:** Minimal assistance with rephrasing.

</details>

## References and Attributions

The following external libraries, services, and documentation were referenced or used during Camply's development.

### Maps and Location

- [MapLibre Native](https://github.com/maplibre/maplibre-native): Open source mapping library used to display interactive maps, manage campsite pins, and support map interactions. Licensed under the BSD 2-Clause License.
- [MapLibre Android SDK Documentation](https://maplibre.org/maplibre-native/android/examples/): Reference for integrating MapLibre maps into Android applications.
- [OpenFreeMap](https://openfreemap.org/): Provides the hosted map tiles and Liberty map style used by Camply.
- [OpenFreeMap Terms of Service](https://openfreemap.org/tos/): Terms governing the use of the hosted map service.
- [OpenStreetMap](https://www.openstreetmap.org/copyright): Provides the underlying geographic data, licensed under the Open Database License (ODbL). Map data is credited to OpenStreetMap contributors.
- [OpenMapTiles](https://openmaptiles.org/): Map tile schema and attribution used by the OpenFreeMap service.
- [Android Geocoder](https://developer.android.com/reference/kotlin/android/location/Geocoder): Android API used to retrieve location information from geographic coordinates.

### Image Handling and Storage

- [Android Photo Picker](https://developer.android.com/training/data-storage/shared/photopicker): Reference for selecting images from the device.
- [AndroidX ExifInterface](https://developer.android.com/reference/androidx/exifinterface/media/ExifInterface): Used to read image orientation metadata and correct image rotation during processing.
- [Firestore Blob Reference](https://firebase.google.com/docs/reference/kotlin/com/google/firebase/firestore/Blob): Reference for storing image data as binary values in Firestore documents.

### Firebase Security and Administration

- [Cloud Firestore Security Rules](https://firebase.google.com/docs/firestore/security/get-started): Reference for configuring Firestore document access and security rules.
- [Firebase Admin SDK](https://firebase.google.com/docs/admin/setup): Used for administrative Firebase Authentication operations.
- [Firebase Authentication Custom Claims](https://firebase.google.com/docs/auth/admin/custom-claims): Reference for configuring custom authentication claims and supporting administrative access control.

### Icons and Visual Assets

- [Google Material Symbols and Material Icons](https://fonts.google.com/icons): Source of vector drawable icons used throughout Camply, including administration, profile, campsite, inbox, lottery, reservation, waitlist, notification, navigation, and QR code icons.
- [Material Design Icons Repository](https://github.com/google/material-design-icons): Icon library provided by Google under the [Apache License 2.0](https://github.com/google/material-design-icons/blob/master/LICENSE).
- [Jetpack Compose Material Icons](https://developer.android.com/reference/kotlin/androidx/compose/material/icons/Icons): Material icons used for common interface actions, navigation, ratings, and warnings.
- [Camping Icon](https://www.flaticon.com/free-icon/camping_1054092): Camping illustration (`camp.png`) from Flaticon, used on the user registration screen.
- [Map Icon](https://www.flaticon.com/free-icon/map_3867773): Map illustration (`map.png`) from Flaticon, used on the user registration screen.

### UML Class Diagram

- [PlantUML Class Diagrams](https://plantuml.com/class-diagram): Reference for class, interface, enum, and relationship syntax used to build the Camply class diagram.
- [PlantUML Skinparam](https://plantuml.com/skinparam): Reference for diagram styling, including colours, fonts, stereotypes, and package header formatting.
- [PlantUML Preprocessing](https://plantuml.com/preprocessing): Reference for layout hints and directives used to arrange classes and relationships.
- [Graphviz](https://graphviz.org): Layout engine used by PlantUML to position classes and route relationship arrows.
