package com.example.camply.user.roles

import com.example.camply.user.model.AdminUser
import com.example.camply.user.model.EntrantUser
import com.example.camply.user.model.Profile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

/** Tests admin profiles that also act as entrant and/or campsite owner (US 03.11.01). */
class AdminUserRolesTest {
    private fun admin(extra: Set<String> = emptySet()) = AdminUser("a1", Profile("Ada", "ada@x.ca", "780"), extra)

    @Test
    fun plainAdmin_onlyHasTheAdminRole() {
        assertEquals(listOf("admin"), admin().getAvailableRoles())
        assertNull(admin().asCampsiteOwner())
    }

    @Test
    fun adminCanHoldBothExtraRolesAndKeepsAdminAccess() {
        val admin = admin()
        assertTrue(admin.grantRole("entrant"))
        assertTrue(admin.grantRole("owner"))
        assertEquals(listOf("admin", "entrant", "owner"), admin.getAvailableRoles())
        assertEquals("admin", admin.getRole())
    }

    @Test
    fun adminRoleCannotBeRemovedOrGrantedAsExtra() {
        val admin = admin(setOf("entrant"))
        assertFalse(admin.grantRole("admin"))
        assertFalse(admin.revokeRole("admin"))
        assertTrue(admin.getAvailableRoles().contains("admin"))
    }

    @Test
    fun unknownStoredRolesAreIgnored() {
        assertEquals(listOf("admin", "owner"), admin(setOf("owner", "banana")).getAvailableRoles())
    }

    @Test
    fun ownerPersona_isStableAndSharesTheAdminIdentity() {
        val admin = admin(setOf("owner"))
        val persona = admin.asCampsiteOwner()
        assertNotNull(persona)
        assertSame(persona, admin.asCampsiteOwner())
        assertEquals(admin.getUid(), persona!!.getUid())
    }

    @Test
    fun singleRoleAccounts_onlyHaveTheirOwnRole() {
        assertEquals(listOf("entrant"), EntrantUser("e1", Profile("E", "e@x.ca", "1")).getAvailableRoles())
    }
}