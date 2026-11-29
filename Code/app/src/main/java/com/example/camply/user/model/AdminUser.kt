package com.example.camply.user.model

/**
 * Represents a Camply user registered as an administrator.
 *
 * Inherits shared user information from User. An admin account is created
 * by setting the Firestore users document role to "admin".
 *
 * An admin profile can also act as an entrant and/or a campsite owner (US 03.11.01). Those roles
 * are held in addition to the admin role, so admin access never depends on them.
 *
 * @param uid the user's Firebase Authentication UID
 * @param profile the user's personal profile information
 * @param additionalRoles the extra roles stored for this admin; unknown roles are ignored
 *
 * Covering US 03.11.01
 */
class AdminUser (
    uid:String,
    profile:Profile,
    additionalRoles: Set<String> = emptySet()
) : User(uid, profile) {

    private val extraRoles: MutableSet<String> = additionalRoles.filterTo(mutableSetOf()) { it in GRANTABLE_ROLES }

    // Created once, so the owner's campsite list survives while the admin acts as an owner.
    private var ownerPersona: CampsiteOwnerUser? = null

    /**
     * Returns the administrator account role.
     *
     * @return "admin"
     */
    override fun getRole(): String {
        return "admin"
    }

    /**
     * Returns the admin role followed by any additional roles, entrant before owner.
     *
     * @return every role this admin can act as
     */
    override fun getAvailableRoles(): List<String> =
        listOf(getRole()) + GRANTABLE_ROLES.filter { it in extraRoles }

    /**
     * Returns the roles held in addition to the admin role.
     *
     * @return a copy of the additional roles
     */
    fun getAdditionalRoles(): Set<String> = extraRoles.toSet()

    /**
     * Lets this admin also act as [role].
     *
     * @param role the entrant or owner role
     * @return true if the admin holds the role, false if it cannot be granted
     */
    fun grantRole(role: String): Boolean {
        if (role !in GRANTABLE_ROLES) return false
        extraRoles.add(role)
        return true
    }

    /**
     * Stops this admin acting as [role]. The admin role itself can never be removed.
     *
     * @param role the role to remove
     * @return true if the role was held and has been removed
     */
    fun revokeRole(role: String): Boolean = extraRoles.remove(role)

    /**
     * Returns the owner persona of this admin.
     *
     * @return the owner persona, or null if this admin does not hold the owner role
     */
    override fun asCampsiteOwner(): CampsiteOwnerUser? {
        if ("owner" !in extraRoles) return null
        return ownerPersona ?: CampsiteOwnerUser(getUid(), getProfile()).also { ownerPersona = it }
    }

    companion object {
        /** The roles an admin profile can hold in addition to the admin role. */
        val GRANTABLE_ROLES: List<String> = listOf("entrant", "owner")
    }
}