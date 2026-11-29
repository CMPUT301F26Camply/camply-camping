package com.example.camply.user.model

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Unit tests for picking which role the Inbox and Notifications screens show to a user who holds
 * several roles at once (US 03.11.01).
 */
class RoleViewSelectionTest {

    private val adminWithBoth = listOf("admin", "entrant", "owner")

    /** A role the user picked is kept while they still hold it. */
    @Test
    fun resolve_keepsPickedRoleThatIsHeld() {
        assertEquals("owner", RoleViewSelection.resolve("owner", adminWithBoth, "admin"))
    }

    /** With nothing picked, the screen's default role is shown. */
    @Test
    fun resolve_usesDefaultWhenNothingPicked() {
        assertEquals("admin", RoleViewSelection.resolve(null, adminWithBoth, "admin"))
    }

    /** Unticking the picked role on the Profile screen falls back to the default role. */
    @Test
    fun resolve_fallsBackWhenPickedRoleIsRemoved() {
        assertEquals("admin", RoleViewSelection.resolve("owner", listOf("admin", "entrant"), "admin"))
    }

    /** A default the user doesn't hold falls back to the account's own role. */
    @Test
    fun resolve_fallsBackToAccountRoleWhenDefaultNotHeld() {
        assertEquals("admin", RoleViewSelection.resolve(null, listOf("admin"), "entrant"))
    }

    /** With no roles loaded yet, nothing is shown. */
    @Test
    fun resolve_noRoles_returnsEmpty() {
        assertEquals("", RoleViewSelection.resolve("admin", emptyList(), "admin"))
    }

    /** Single-role users keep their own notifications screen. */
    @Test
    fun defaultNotificationRole_singleRoleUsers_keepTheirRole() {
        assertEquals("entrant", RoleViewSelection.defaultNotificationRole(listOf("entrant")))
        assertEquals("owner", RoleViewSelection.defaultNotificationRole(listOf("owner")))
        assertEquals("admin", RoleViewSelection.defaultNotificationRole(listOf("admin")))
    }

    /** An admin who is also an entrant sees their received notifications first, so the badge works. */
    @Test
    fun defaultNotificationRole_adminEntrant_showsReceivedFirst() {
        assertEquals("entrant", RoleViewSelection.defaultNotificationRole(listOf("admin", "entrant")))
        assertEquals("entrant", RoleViewSelection.defaultNotificationRole(adminWithBoth))
    }

    /** An admin who is only also an owner keeps the notification log first. */
    @Test
    fun defaultNotificationRole_adminOwner_keepsLogFirst() {
        assertEquals("admin", RoleViewSelection.defaultNotificationRole(listOf("admin", "owner")))
    }
}
