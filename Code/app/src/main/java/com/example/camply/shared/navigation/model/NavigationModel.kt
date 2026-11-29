package com.example.camply.shared.navigation.model

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.camply.R


/**
 * Defines the available navigation destinations in Camply.
 */
enum class Screen {
    BACK,
    BROWSE,
    LOTTERIES,
    RESERVATIONS,
    CAMPSITE_LIST,
    CAMPSITE_FORM,
    WAIT_LIST,
    INBOX,
    PROFILE,
    PANEL,
    NOTIFICATIONS,
    SETTINGS // entrant settings and app policy (US 01.11.01)
}

/**
 * Stores and manages the navigation state of Camply.
 *
 * Keeps track of the current screen, navbar visibility,
 * and the navigation items available to the user. A user holding several roles
 * (an admin who is also an entrant and/or campsite owner, US 03.11.01) gets the
 * items of every role they hold.
 */
class NavigationModel {

    private var selectedScreen by mutableStateOf(Screen.BROWSE)
    private var isNavBarVisible by mutableStateOf(true)

    // TODO: Implement navigation history for the Back button.
    private val entrantNavBarItems = listOf(
        //NavBarItem(Screen.BACK, "Back", R.drawable.back_arrow_icon),
        NavBarItem(Screen.PROFILE, "Profile", R.drawable.profile_icon),
        NavBarItem(Screen.BROWSE, "Browse", R.drawable.campsite_icon),
        NavBarItem(Screen.LOTTERIES, "Lotteries", R.drawable.lottery_icon),
        NavBarItem(Screen.RESERVATIONS, "Reservations", R.drawable.reservation_icon),
        NavBarItem(Screen.INBOX, "Inbox", R.drawable.inbox_icon),
        // TODO :In here for now but need to change flow of notifications to be inside inbox...
        NavBarItem(Screen.NOTIFICATIONS, "Notifications", R.drawable.inbox_icon)
    )

    private val ownerNavBarItems = listOf(
        //NavBarItem(Screen.BACK, "Back", R.drawable.back_arrow_icon),
        NavBarItem(Screen.PROFILE, "Profile", R.drawable.profile_icon),
        NavBarItem(Screen.WAIT_LIST, "Waitlist", R.drawable.waitlist_icon),
        NavBarItem(Screen.INBOX, "Inbox", R.drawable.inbox_icon),
        NavBarItem(Screen.CAMPSITE_LIST, "Campsites", R.drawable.camp_list),
        // TODO: In here for now but need to change flow of notifications to be inside inbox...
        NavBarItem(Screen.NOTIFICATIONS, "Notifications", R.drawable.inbox_icon)
    )

    private val adminNavBarItems = listOf(
        NavBarItem(Screen.PROFILE, "Profile", R.drawable.profile_icon),
        NavBarItem(Screen.PANEL, "Panel", R.drawable.admin_panel),
        NavBarItem(Screen.INBOX, "Message logs", R.drawable.inbox_icon),
        NavBarItem(Screen.NOTIFICATIONS, "Notifications", R.drawable.inbox_icon)
    )

    // US 03.11.01: the home item each additional role adds to an admin's navbar. Reuses the
    // entrant's Browse item and the owner's Campsites item so labels and icons stay in one place.
    private val additionalRoleNavBarItems = mapOf(
        "entrant" to entrantNavBarItems.single { it.id == Screen.BROWSE },
        "owner" to ownerNavBarItems.single { it.id == Screen.CAMPSITE_LIST }
    )

    /**
     * Returns the navigation bar items for a specific user role.
     *
     * @param role the role whose navigation items are requested
     * @return the navigation items available for that role
     */
    fun getNavBarItems(role: String): List<NavBarItem> {
        return when (role) {
            "entrant" -> entrantNavBarItems
            "owner" -> ownerNavBarItems
            "admin" -> adminNavBarItems
            else -> emptyList()
        }
    }

    /**
     * Returns the navigation bar items for a user who holds several roles at once (US 03.11.01).
     *
     * The first role is the account's own role and keeps its full navbar. Each additional role adds
     * its home item (Browse for entrant, Campsites for owner) before the shared Inbox and
     * Notifications items. An item is never listed twice.
     *
     * @param roles every role the user holds, starting with the account's own role
     * @return the navigation items available for those roles
     */
    fun getNavBarItems(roles: List<String>): List<NavBarItem> {
        val primaryItems = getNavBarItems(roles.firstOrNull().orEmpty())
        val extraItems = roles.drop(1)
            .mapNotNull { additionalRoleNavBarItems[it] }
            .filter { extra -> primaryItems.none { it.id == extra.id } }
        if (extraItems.isEmpty()) return primaryItems

        val insertAt = primaryItems.indexOfFirst { it.id == Screen.INBOX }
            .takeIf { it >= 0 } ?: primaryItems.size
        return primaryItems.take(insertAt) + extraItems + primaryItems.drop(insertAt)
    }

    /**
     * Checks whether [screen] has its own item in the navbar of a user holding [roles].
     *
     * Used to offer shortcut cards to entrant screens an admin's navbar leaves out (US 03.11.01).
     *
     * @param roles every role the user holds, starting with the account's own role
     * @param screen the screen to look for
     * @return true if the navbar lists [screen]
     */
    fun isInNavBar(roles: List<String>, screen: Screen): Boolean =
        getNavBarItems(roles).any { it.id == screen }

    /**
     * Returns whether the bottom navbar should be displayed.
     *
     * @return true if the navbar should be visible, false otherwise
     */
    fun getShowNavBar(): Boolean {
        return isNavBarVisible
    }

    /**
     * Returns the currently selected screen.
     *
     * @return The current navigation destination.
     */
    fun getCurrentScreen(): Screen {
        return selectedScreen
    }

    /**
     * Updates the current screen and navbar visibility.
     *
     * @param screen The destination screen.
     * @param showBar Whether the navbar should be visible.
     */
    fun navigateTo(screen: Screen, showBar: Boolean = true) {
        selectedScreen = screen
        isNavBarVisible = showBar
    }
}
