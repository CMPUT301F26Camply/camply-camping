package com.example.camply.user.model

// RoleViewSelection.kt - Chooses which of a user's roles a shared screen shows (US 03.11.01).
// An admin who is also an entrant and/or owner sees the Inbox and Notifications screens for each
// role they hold, picked with tabs. Outstanding issues: none.

/**
 * Picks the role whose content a shared screen (Inbox, Notifications) shows.
 *
 * The user's roles are all held at once; this only decides which role's messages or
 * notifications are listed on that screen.
 */
object RoleViewSelection {

    /**
     * Returns the role a shared screen should show.
     *
     * @param selected the role the user picked on that screen, or null if none was picked
     * @param roles every role the user holds, starting with the account's own role
     * @param default the role to show when nothing valid was picked
     * @return [selected] if the user still holds it, otherwise [default] if held,
     * otherwise the account's own role, or an empty string when there are no roles
     */
    fun resolve(selected: String?, roles: List<String>, default: String): String =
        selected?.takeIf { it in roles }
            ?: default.takeIf { it in roles }
            ?: roles.firstOrNull().orEmpty()

    /**
     * Returns the role the Notifications screen shows first.
     *
     * The entrant role comes first when held, so an admin who is also an entrant sees and gets
     * the unread badge for the lottery results sent to them. Otherwise the account's own role is used.
     *
     * @param roles every role the user holds, starting with the account's own role
     * @return the default notifications role
     */
    fun defaultNotificationRole(roles: List<String>): String =
        if ("entrant" in roles) "entrant" else roles.firstOrNull().orEmpty()
}
