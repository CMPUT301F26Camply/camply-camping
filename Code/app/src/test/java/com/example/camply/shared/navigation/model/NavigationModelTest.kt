package com.example.camply.shared.navigation.model

import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertTrue
import org.junit.Test

/**
 * Unit tests for the navigation items available to each user role (US 01.06.01, US 02.10.02)
 * and to an admin who holds several roles at once (US 03.11.01).
 */
class NavigationModelTest {

    private val model = NavigationModel()

    private fun screens(roles: List<String>): List<Screen> = model.getNavBarItems(roles).map { it.id }

    /**
     * Checks that entrants can reach their reservations from the navigation bar.
     */
    @Test
    fun getNavBarItems_entrant_includesReservations() {
        assertTrue(model.getNavBarItems("entrant").any { it.id == Screen.RESERVATIONS })
    }

    /**
     * Checks that campsite owners do not get the entrant reservations item.
     */
    @Test
    fun getNavBarItems_owner_excludesReservations() {
        assertFalse(model.getNavBarItems("owner").any { it.id == Screen.RESERVATIONS })
    }

    /**
     * Checks that every role can reach the shared notification screen.
     */
    @Test
    fun getNavBarItems_allRoles_includeNotifications() {
        for (role in listOf("entrant", "owner", "admin")) {
            assertTrue(role, model.getNavBarItems(role).any { it.id == Screen.NOTIFICATIONS })
        }
    }

    /**
     * Checks that admins reach the admin panel under its expected label.
     */
    @Test
    fun getNavBarItems_admin_includesPanel() {
        val panel = model.getNavBarItems("admin").single { it.id == Screen.PANEL }
        assertEquals("Panel", panel.label)
    }

    /**
     * Checks that a plain admin does not get the owner's campsite list.
     */
    @Test
    fun getNavBarItems_admin_excludesCampsiteList() {
        assertFalse(model.getNavBarItems("admin").any { it.id == Screen.CAMPSITE_LIST })
    }

    /**
     * Checks that campsite owners can reach their campsite list.
     */
    @Test
    fun getNavBarItems_owner_includesCampsiteList() {
        assertTrue(model.getNavBarItems("owner").any { it.id == Screen.CAMPSITE_LIST })
    }

    /**
     * Checks that a single role in a list gives exactly that role's navbar.
     */
    @Test
    fun getNavBarItems_singleRoleList_matchesThatRole() {
        for (role in listOf("entrant", "owner", "admin")) {
            assertEquals(role, model.getNavBarItems(role), model.getNavBarItems(listOf(role)))
        }
    }

    /**
     * Checks that an admin with no extra roles keeps the plain admin navbar.
     */
    @Test
    fun getNavBarItems_adminOnly_hasNoBrowseOrCampsites() {
        val items = screens(listOf("admin"))
        assertFalse(Screen.BROWSE in items)
        assertFalse(Screen.CAMPSITE_LIST in items)
    }

    /**
     * Checks that ticking entrant adds only the Browse screen to the admin navbar.
     */
    @Test
    fun getNavBarItems_adminAndEntrant_addsBrowseOnly() {
        assertEquals(
            listOf(Screen.PROFILE, Screen.PANEL, Screen.BROWSE, Screen.INBOX, Screen.NOTIFICATIONS),
            screens(listOf("admin", "entrant"))
        )
    }

    /**
     * Checks that ticking owner adds only the Campsites screen to the admin navbar.
     */
    @Test
    fun getNavBarItems_adminAndOwner_addsCampsitesOnly() {
        assertEquals(
            listOf(Screen.PROFILE, Screen.PANEL, Screen.CAMPSITE_LIST, Screen.INBOX, Screen.NOTIFICATIONS),
            screens(listOf("admin", "owner"))
        )
    }

    /**
     * Checks that ticking both roles shows Browse and Campsites together, with admin access kept.
     */
    @Test
    fun getNavBarItems_adminWithBothRoles_showsBrowseAndCampsites() {
        assertEquals(
            listOf(
                Screen.PROFILE, Screen.PANEL, Screen.BROWSE, Screen.CAMPSITE_LIST,
                Screen.INBOX, Screen.NOTIFICATIONS
            ),
            screens(listOf("admin", "entrant", "owner"))
        )
    }

    /**
     * Checks that the added items reuse the labels of the entrant and owner navbars.
     */
    @Test
    fun getNavBarItems_additionalRoles_reuseRoleLabels() {
        val items = model.getNavBarItems(listOf("admin", "entrant", "owner"))
        assertEquals("Browse", items.single { it.id == Screen.BROWSE }.label)
        assertEquals("Campsites", items.single { it.id == Screen.CAMPSITE_LIST }.label)
    }

    /**
     * Checks that no screen is listed twice, even if a role's item is already in the navbar.
     */
    @Test
    fun getNavBarItems_neverRepeatsAScreen() {
        val items = screens(listOf("entrant", "entrant", "owner"))
        assertEquals(items.distinct(), items)
    }

    /**
     * Checks that unknown and empty role lists are handled without errors.
     */
    @Test
    fun getNavBarItems_unknownOrEmptyRoles_ignored() {
        assertTrue(model.getNavBarItems(emptyList()).isEmpty())
        assertEquals(model.getNavBarItems("admin"), model.getNavBarItems(listOf("admin", "banana")))
    }

    /**
     * Checks that an entrant already has Lotteries and Reservations in the navbar, so Browse
     * needs no shortcut cards for them.
     */
    @Test
    fun isInNavBar_entrant_hasLotteriesAndReservations() {
        assertTrue(model.isInNavBar(listOf("entrant"), Screen.LOTTERIES))
        assertTrue(model.isInNavBar(listOf("entrant"), Screen.RESERVATIONS))
    }

    /**
     * Checks that an admin who ticked Entrant lacks the Lotteries and Reservations tabs, which is
     * when Browse shows its shortcut cards (US 03.11.01).
     */
    @Test
    fun isInNavBar_adminEntrant_lacksLotteriesAndReservations() {
        for (roles in listOf(listOf("admin", "entrant"), listOf("admin", "entrant", "owner"))) {
            assertFalse(roles.toString(), model.isInNavBar(roles, Screen.LOTTERIES))
            assertFalse(roles.toString(), model.isInNavBar(roles, Screen.RESERVATIONS))
            assertTrue(roles.toString(), model.isInNavBar(roles, Screen.BROWSE))
        }
    }
}
