package com.example.camply.user.model

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.camply.user.repository.UserRepository
import com.example.camply.user.service.DeviceIdentityService

/**
 * Manages the current user's identity, profile, and startup state.
 *
 * Coordinates Firebase authentication and Firestore profile loading
 * to determine whether the user should sign up or enter the app.
 */
class UserModel {

    private val deviceIdentityService = DeviceIdentityService() // Handles Firebase device identity
    private val userRepository = UserRepository() // Handles user profile data in Firestore

    private var firebaseUid: String? = null // Firebase UID of the current user
    private var loadedUser: User? = null // Current user's loaded profile and account information
    private var currentStartupState by mutableStateOf("loading") // Tracks app startup and sign in state

    var signupError by mutableStateOf<String?>(null) // Error message shown during signup
        private set

    var profileError by mutableStateOf<String?>(null) // Error message shown when editing a profile
        private set

    var isSavingProfile by mutableStateOf(false) // True while profile changes are being saved to Firestore
        private set

    var profileSaved by mutableStateOf(false) // True after profile changes are saved successfully
        private set

    // US 01.08.02: Profile image state

    var profileImageBytes by mutableStateOf<ByteArray?>(null) // The current user's profile image, or null if none exists
        private set

    var isLoadingProfileImage by mutableStateOf(false) // True while the profile image is being loaded from Firestore
        private set

    var isSavingProfileImage by mutableStateOf(false) // True while the profile image is being saved or removed
        private set

    var profileImageError by mutableStateOf<String?>(null) // Error message from the most recent profile image operation
        private set

    var profileImageMessage by mutableStateOf<String?>(null) // Success message from the most recent profile image operation
        private set

    private var profileImageLoaded = false // Prevents repeated Firestore reads after the image has been loaded

    // US 03.11.01: roles of an admin profile that can also be an entrant and/or campsite owner

    // Named selectedRole (not activeRole) so its generated getter doesn't clash with getActiveRole()
    private var selectedRole by mutableStateOf<String?>(null) // Role being acted as, or null for the account's own role

    var availableRoles by mutableStateOf<List<String>>(emptyList()) // Roles the current user can act as
        private set

    var isSavingRoles by mutableStateOf(false) // True while a role change is being saved to Firestore
        private set

    var roleError by mutableStateOf<String?>(null) // Error message from the most recent role change
        private set

    /**
     * Gets the Firebase UID associated with the current user.
     *
     * @return the user's UID, or null if it has not been retrieved
     */
    fun getUserId(): String? {
        return firebaseUid
    }

    /**
     * Gets the currently loaded Camply user.
     *
     * @return the current user, or null if no profile has been loaded
     */
    fun getCurrentUser(): User? {
        return loadedUser
    }

    /**
     * Gets the current startup state of the application.
     *
     * @return the current startup state
     */
    fun getStartupState(): String {
        return currentStartupState
    }

    // References:
    // Get data with Cloud Firestore
    // https://firebase.google.com/docs/firestore/query-data/get-data
    //
    // Firebase DocumentSnapshot Documentation
    // https://firebase.google.com/docs/reference/kotlin/com/google/firebase/firestore/DocumentSnapshot
    //
    // Used to understand how to check whether a Firestore document exists and retrieve its stored fields.

    /**
     * Checks whether a user profile exists in Firestore and loads it if found.
     *
     * Creates the appropriate user object based on the stored role
     * and updates the startup state depending on the result.
     *
     * @param uid the Firebase UID used to find the user's profile
     */
    private fun checkAndLoadUserProfile(uid: String, replaceIfMissing: Boolean) {
        // Store the UID so it is available if the user needs to sign up
        firebaseUid = uid

        userRepository.getUserProfile(
            uid,
            onSuccess = { document ->

                // Check whether the users profile exists in Firestore
                if (document.exists()) {

                    // Retrieve the users information from Firestore
                    val name = document.getString("name")
                    val email = document.getString("email")
                    val phoneNumber = document.getString("phoneNumber")
                    val role = document.getString("role")

                    // Check that all the fields were retrieved
                    if (name != null && email != null && phoneNumber != null && role != null) {

                        val profile = Profile(name, email, phoneNumber)

                        // Create the user object based on their role
                        if (role == "entrant") {
                            enter(EntrantUser(uid, profile))
                        } else if (role == "owner") {
                            enter(CampsiteOwnerUser(uid, profile))
                        } else if (role == "admin") {
                            enter(AdminUser(uid, profile, userRepository.readAdditionalRoles(document)))
                        } else {
                            currentStartupState = "error"
                        }

                    } else {
                        currentStartupState = "error"
                    }

                } else if (replaceIfMissing) {
            // The account on this device no longer has a profile. Replace it
            // before signup so the old UID is not used again.
            deviceIdentityService.replaceIdentity { successful ->
                val newUid = deviceIdentityService.getCurrentUserId()
                if (successful && newUid != null) {
                    checkAndLoadUserProfile(newUid, replaceIfMissing = false)
                } else {
                    currentStartupState = "error"
                }
            }
        } else {
            // No profile exists so the user must complete signup
            currentStartupState = "signup"
        }
            },
            onFailure = {
                // The Firestore request failed
                currentStartupState = "error"
            }
        )
    }

    /**
     * Initializes the user when Camply starts.
     *
     * Checks for an existing Firebase identity and signs in
     * anonymously when no authenticated user is available.
     */
    fun initializeUser() {
        currentStartupState = "loading"

        val uid = deviceIdentityService.getCurrentUserId()

        if (uid != null) {
            checkAndLoadUserProfile(uid, replaceIfMissing = true)
        } else {
            deviceIdentityService.signInAnonymously { successful ->
                if (successful) {
                    val newUid = deviceIdentityService.getCurrentUserId()

                    if (newUid != null) {
                        checkAndLoadUserProfile(newUid, replaceIfMissing = false)
                    } else {
                        currentStartupState = "error"
                    }
                } else {
                    currentStartupState = "error"
                }
            }
        }
    }
    /**
     * Drops the signed-in account after this device deleted its own profile.
     * The next signup uses the new UID from replaceIdentity.
     */
    fun leaveDeletedAccount() {
        loadedUser = null
        currentStartupState = "loading"
        deviceIdentityService.replaceIdentity { successful ->
            val newUid = deviceIdentityService.getCurrentUserId()
            if (successful && newUid != null) {
                firebaseUid = newUid
                currentStartupState = "signup"
            } else {
                currentStartupState = "error"
            }
        }
    }


    /**
     * Registers a new Camply user with their profile information and role.
     *
     * Creates the user object and saves its information to Firestore.
     *
     * @param name the user's name
     * @param email the user's email address
     * @param phoneNumber the user's phone number
     * @param role the user's selected account role
     */
    fun registerNewUser(
        name: String,
        email: String,
        phoneNumber: String,
        role: String
    ) {
        val uid = firebaseUid

        // First we need to check that the user has a Firebase UID and needs to sign up
        if (uid == null || currentStartupState != "signup") {
            currentStartupState = "error"
            return
        }

        // Check the users profile information before creating a Profile
        if (name.isBlank() || email.isBlank() || !email.contains("@") || !email.contains(".") || phoneNumber.isBlank()) {
            signupError = null

            signupError = when {
                name.isBlank() -> "Please enter your name."
                email.isBlank() -> "Please enter your email address."
                !email.contains("@") || !email.contains(".") -> "Please enter a valid email address."
                phoneNumber.isBlank() -> "Please enter your phone number."
                else -> null
            }

            if (signupError != null) return
        }

        signupError = null

        val profile = Profile(name.trim(), email.trim(), phoneNumber.trim())

        // Then make the user object
        val user: User

        if (role == "entrant") {
            user = EntrantUser(uid, profile)
        } else if (role == "owner") {
            user = CampsiteOwnerUser(uid, profile)
        } else {
            return
        }

        currentStartupState = "loading"

        // Save the profile and update the application state
        userRepository.saveNewUserProfile(
            user,
            onSuccess = {
                enter(user)
            },
            onFailure = {
                currentStartupState = "error"
            }
        )
    }

    /**
     * Validates and saves changes to the current user's profile.
     *
     * @param name The updated name.
     * @param email The updated email address.
     * @param phoneNumber The updated phone number.
     */
    fun updateUserProfile(name: String, email: String, phoneNumber: String) {
        val user = loadedUser ?: return
        if (isSavingProfile) return

        profileError = null
        profileSaved = false

        val currentProfile = user.getProfile()
        val updatedProfile = Profile(
            currentProfile.getName(),
            currentProfile.getEmail(),
            currentProfile.getPhoneNumber()
        )

        profileError = when {
            !updatedProfile.updateName(name) -> "Please enter your name."
            !updatedProfile.updateEmail(email) -> "Please enter a valid email address."
            !updatedProfile.updatePhoneNumber(phoneNumber) -> "Please enter your phone number."
            else -> null
        }

        if (profileError != null) return

        isSavingProfile = true

        userRepository.updateUserProfile(
            user.getUid(),
            updatedProfile.getName(),
            updatedProfile.getEmail(),
            updatedProfile.getPhoneNumber(),
            onSuccess = {
                currentProfile.updateName(updatedProfile.getName())
                currentProfile.updateEmail(updatedProfile.getEmail())
                currentProfile.updatePhoneNumber(updatedProfile.getPhoneNumber())

                isSavingProfile = false
                profileSaved = true
            },
            onFailure = {
                isSavingProfile = false
                profileError = "Could not update your profile. Please try again."
            }
        )
    }

    /**
     * Clears messages from previous profile update attempts.
     */
    fun clearProfileStatus() {
        profileError = null
        profileSaved = false
    }

    /**
     * Loads the current user's profile image from Firestore.
     *
     * Only retrieves the image if it has not already been loaded.
     */
    fun loadProfileImage() {
        val user = loadedUser ?: return

        if (profileImageLoaded || isLoadingProfileImage) return

        profileImageError = null
        isLoadingProfileImage = true

        userRepository.getProfileImage(
            user.getUid(),
            onSuccess = { imageBytes ->
                profileImageBytes = imageBytes
                profileImageLoaded = true
                isLoadingProfileImage = false
            },
            onFailure = {
                isLoadingProfileImage = false
                profileImageError = "Could not load profile image. Please try again later."
            }
        )
    }

    /**
     * Saves or replaces the current user's profile image.
     *
     * @param imageBytes the image bytes to save in Firestore
     */
    fun saveProfileImage(imageBytes: ByteArray) {
        val user = loadedUser ?: return

        if (isSavingProfileImage || isLoadingProfileImage) return

        profileImageError = null
        profileImageMessage = null

        // Prevent storing images larger than our allowed size (100,000 for now).
        if (imageBytes.isEmpty() || imageBytes.size > 100000) {
            profileImageError = "The selected image is too large."
            return
        }

        isSavingProfileImage = true

        userRepository.saveProfileImage(
            user.getUid(),
            imageBytes,
            onSuccess = {
                profileImageBytes = imageBytes
                profileImageLoaded = true
                isSavingProfileImage = false
                profileImageMessage = "Profile image updated successfully."
            },
            onFailure = {
                isSavingProfileImage = false
                profileImageError = "Could not save your profile image. Please try again later."
            }
        )
    }

    /**
     * Removes the current user's profile image from Firestore.
     */
    fun removeProfileImage() {
        val user = loadedUser ?: return

        if (isSavingProfileImage || isLoadingProfileImage) return

        profileImageError = null
        profileImageMessage = null
        isSavingProfileImage = true

        userRepository.removeProfileImage(
            user.getUid(),
            onSuccess = {
                profileImageBytes = null
                profileImageLoaded = true
                isSavingProfileImage = false
                profileImageMessage = "Profile image removed successfully."
            },
            onFailure = {
                isSavingProfileImage = false
                profileImageError = "Could not remove your profile image. Please try again later."
            }
        )
    }

    /**
     * Sets an error message when a selected profile image cannot be processed.
     */
    fun showImageProcessingError() {
        profileImageError = "Could not process image. Please try again or select another."
        profileImageMessage = null
    }

    /**
     * Clears messages from previous profile image operations.
     */
    fun clearProfileImageStatus() {
        profileImageError = null
        profileImageMessage = null
    }

    /**
     * Makes [user] the current user and starts them acting as their own role.
     *
     * @param user the user whose profile was loaded or just created
     */
    private fun enter(user: User) {
        loadedUser = user
        availableRoles = user.getAvailableRoles()
        selectedRole = null
        currentStartupState = "ready"
    }

    /**
     * Gets the role the user is currently acting as (US 03.11.01).
     *
     * @return the role being acted as, or null if no profile has been loaded
     */
    fun getActiveRole(): String? = selectedRole ?: loadedUser?.getRole()

    /**
     * Switches the role the user is acting as.
     *
     * @param role one of the user's available roles
     * @return true if the user acts as [role] now, false if the role is not available to them
     */
    fun switchRole(role: String): Boolean {
        val user = loadedUser ?: return false
        if (role !in user.getAvailableRoles()) return false

        selectedRole = role
        return true
    }

    /**
     * Lets the current admin also act as an entrant or campsite owner, or stops them doing so.
     *
     * The change is saved first and applied to the admin only once Firestore confirms it. Admin
     * access is never affected. If the role being acted as is removed, the admin role takes over.
     *
     * @param role the role to grant or remove
     * @param enabled true to grant the role, false to remove it
     */
    fun setAdditionalRole(role: String, enabled: Boolean) {
        val admin = loadedUser as? AdminUser ?: return
        if (isSavingRoles || role !in AdminUser.GRANTABLE_ROLES) return

        roleError = null
        isSavingRoles = true

        val updatedRoles = if (enabled) admin.getAdditionalRoles() + role else admin.getAdditionalRoles() - role

        userRepository.updateAdditionalRoles(
            admin.getUid(),
            updatedRoles,
            onSuccess = {
                if (enabled) admin.grantRole(role) else admin.revokeRole(role)
                availableRoles = admin.getAvailableRoles()
                if (!enabled && selectedRole == role) selectedRole = admin.getRole()
                isSavingRoles = false
            },
            onFailure = {
                isSavingRoles = false
                roleError = "Could not update your roles. Please try again."
            }
        )
    }
}