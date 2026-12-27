package io.appfactory.silvergrain

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import io.appfactory.silvergrain.platform.AccountState
import io.appfactory.silvergrain.platform.AppTier
import io.appfactory.silvergrain.platform.AuthCapabilities
import io.appfactory.silvergrain.platform.AuthProvider
import io.appfactory.silvergrain.platform.BillingCatalogState
import io.appfactory.silvergrain.platform.BillingPlanOption
import io.appfactory.silvergrain.platform.BillingProductOffer
import io.appfactory.silvergrain.platform.DistributionInfo
import io.appfactory.silvergrain.ui.AppRoot
import io.appfactory.silvergrain.ui.screens.auth.AuthScreen
import io.appfactory.silvergrain.ui.screens.subscription.SubscriptionScreen
import io.appfactory.silvergrain.ui.theme.SilverGrainTheme
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class AuthSyncAndSubscriptionTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Before
    fun setUp() {
        AppContainer.resetForTests()
    }

    @After
    fun tearDown() {
        AppContainer.resetForTests()
    }

    @Test
    fun authScreen_playMode_togglesModePasswordVisibilityResetAndGoogleSignIn() {
        val fakeAuth = FakeAccountAuthRepository(capabilities = playAuthCapabilities())
        val messages = mutableListOf<String>()
        val authEvents = mutableListOf<String>()

        composeRule.setContent {
            SilverGrainTheme {
                AuthScreen(
                    capabilities = fakeAuth.capabilities,
                    authRepository = fakeAuth,
                    onAuthenticated = { authEvents.add(it) },
                    onContinueOffline = {},
                    onShowMessage = { messages.add(it) },
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Sign In to SilverGrain").assertIsDisplayed()
        composeRule.onNodeWithTag("auth_mode_signup").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Create SilverGrain Account").assertIsDisplayed()
        composeRule.onNodeWithTag("input_auth_name").assertExists()
        composeRule.onNodeWithTag("btn_email_auth_submit").assertTextContains("Create Cloud Account")
        composeRule.onNodeWithTag("btn_forgot_password").assertDoesNotExist()

        composeRule.onNodeWithTag("auth_mode_signin").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Sign In to SilverGrain").assertIsDisplayed()
        composeRule.onNodeWithTag("input_auth_name").assertDoesNotExist()
        composeRule.onNodeWithTag("btn_email_auth_submit").assertTextContains("Sign In with Email")

        composeRule.mainClock.autoAdvance = false
        composeRule.onNodeWithTag("input_auth_password").performScrollTo().performTextInput("kodak123")
        composeRule.mainClock.advanceTimeBy(100)
        composeRule.onNodeWithContentDescription("Show password").performScrollTo().performClick()
        composeRule.mainClock.advanceTimeBy(100)
        composeRule.onNodeWithContentDescription("Hide password").assertExists()
        composeRule.onNodeWithContentDescription("Hide password").performClick()
        composeRule.mainClock.advanceTimeBy(100)
        composeRule.onNodeWithContentDescription("Show password").assertExists()

        composeRule.onNodeWithTag("input_auth_email").performScrollTo().performTextInput("ansel@silvergrain.app")
        composeRule.mainClock.advanceTimeBy(100)
        composeRule.onNodeWithTag("btn_forgot_password").performScrollTo().performClick()
        composeRule.mainClock.advanceTimeBy(200)
        composeRule.onNodeWithText("Reset Password").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_send_reset").performClick()
        repeat(10) {
            composeRule.mainClock.advanceTimeBy(100)
            if (fakeAuth.resetPasswordEmails.size == 1 && messages.isNotEmpty()) return@repeat
        }
        assertEquals(listOf("ansel@silvergrain.app"), fakeAuth.resetPasswordEmails)
        assertTrue(messages.last().contains("ansel@silvergrain.app"))

        composeRule.onNodeWithTag("btn_google_signin").performScrollTo().performClick()
        repeat(10) {
            composeRule.mainClock.advanceTimeBy(100)
            if (fakeAuth.signInWithGoogleCalls == 1 && authEvents.isNotEmpty()) return@repeat
        }
        assertTrue(authEvents.single().contains("Google Photographer"))
    }

    @Test
    fun authScreen_playMode_continueOfflineTriggersEscapeHatch() {
        val fakeAuth = FakeAccountAuthRepository(capabilities = playAuthCapabilities())
        var continueOfflineCalls = 0

        composeRule.setContent {
            SilverGrainTheme {
                AuthScreen(
                    capabilities = fakeAuth.capabilities,
                    authRepository = fakeAuth,
                    onAuthenticated = {},
                    onContinueOffline = { continueOfflineCalls++ },
                    onShowMessage = {},
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("btn_auth_continue_offline").performClick()
        composeRule.onNodeWithTag("btn_auth_skip").performScrollTo().performClick()
        composeRule.waitForIdle()

        assertEquals(2, continueOfflineCalls)
    }

    @Test
    fun authScreen_fossMode_rendersOfflineCardAndReturnToApp() {
        val fakeAuth =
            FakeAccountAuthRepository(
                capabilities = AuthCapabilities(isSignInSupported = false, providerLabel = "100% Offline (FOSS)"),
            )
        var returnCalls = 0

        composeRule.setContent {
            SilverGrainTheme {
                AuthScreen(
                    capabilities = fakeAuth.capabilities,
                    authRepository = fakeAuth,
                    onAuthenticated = {},
                    onContinueOffline = { returnCalls++ },
                    onShowMessage = {},
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText("FOSS Pure Offline Mode").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_google_signin").assertDoesNotExist()
        composeRule.onNodeWithTag("input_auth_email").assertDoesNotExist()

        composeRule.onNodeWithText("Return to App").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(1, returnCalls)
    }

    @Test
    fun deleteAccount_requiresRecentLogin_skipsCloudWipeUntilReauthenticated() {
        val fakeAuth =
            FakeAccountAuthRepository(
                initialAccount =
                    AccountState.SignedIn(
                        uid = "uid-42",
                        displayName = "Vivian Maier",
                        email = "vivian@silvergrain.app",
                        provider = AuthProvider.EMAIL_FIREBASE,
                    ),
                capabilities = playAuthCapabilities(),
                requireRecentLoginBeforeDelete = true,
            )
        val fakeSync = FakeCloudSyncRepository()
        val container =
            AppContainer(
                context = RuntimeEnvironment.getApplication(),
                entitlementRepositoryOverride = FakeEntitlementRepository(),
                accountAuthRepositoryOverride = fakeAuth,
                cloudSyncRepositoryOverride = fakeSync,
            )
        runBlocking { container.repository.ensureSeeded() }
        val rollsBefore = runBlocking { container.repository.filmRollDao.countRolls() }
        assertTrue(rollsBefore >= 1)

        composeRule.setContent {
            AppRoot(
                initialRoute = MainActivity.ROUTE_SETTINGS,
                containerOverride = container,
            )
        }
        composeRule.waitForIdle()

        composeRule.mainClock.autoAdvance = false
        composeRule.mainClock.advanceTimeBy(200)
        composeRule.onNodeWithTag("btn_delete_account").performScrollTo().performClick()
        composeRule.mainClock.advanceTimeBy(200)
        composeRule.onNodeWithText("Delete Cloud Account?").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_delete_step_one").performClick()
        composeRule.mainClock.advanceTimeBy(200)
        composeRule.onNodeWithText("Confirm Permanent Deletion").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_delete_confirm_final").performClick()

        repeat(15) {
            composeRule.mainClock.advanceTimeBy(100)
            if (composeRule.onAllNodesWithTag("input_reauth_password").fetchSemanticsNodes().isNotEmpty()) {
                return@repeat
            }
        }
        assertTrue(
            composeRule.onAllNodesWithTag("input_reauth_password").fetchSemanticsNodes().isNotEmpty(),
        )
        assertTrue(fakeSync.deletedCloudUids.isEmpty())
        assertEquals(0, fakeAuth.beforeAuthDeleteInvocations)
        assertEquals(0, fakeAuth.signOutCalls)

        composeRule.onNodeWithTag("input_reauth_password").performTextInput("darkroom-pw")
        composeRule.mainClock.advanceTimeBy(100)
        composeRule.onNodeWithTag("btn_reauth_password").performClick()

        repeat(20) {
            composeRule.mainClock.advanceTimeBy(100)
            if (fakeAuth.accountState.value == AccountState.SignedOut &&
                composeRule
                    .onAllNodesWithText("Cloud account deleted. Local film rolls remain safe.")
                    .fetchSemanticsNodes()
                    .isNotEmpty()
            ) {
                return@repeat
            }
        }
        assertEquals(AccountState.SignedOut, fakeAuth.accountState.value)
        assertEquals(listOf("darkroom-pw"), fakeAuth.reauthEmailPasswords)
        assertEquals(listOf("uid-42"), fakeSync.deletedCloudUids)
        assertTrue(fakeSync.resetLocalSyncMetadataCalls >= 1)
        assertTrue(fakeAuth.signOutCalls >= 1)
        assertEquals(rollsBefore, runBlocking { container.repository.filmRollDao.countRolls() })
    }

    @Test
    fun logoutConfirmDialog_preservesLocalRollsAndSignsOut() {
        val fakeAuth =
            FakeAccountAuthRepository(
                initialAccount =
                    AccountState.SignedIn(
                        uid = "uid-99",
                        displayName = "Robert Frank",
                        email = "robert@silvergrain.app",
                        provider = AuthProvider.GOOGLE_FIREBASE,
                    ),
                capabilities = playAuthCapabilities(),
            )
        val fakeSync = FakeCloudSyncRepository()
        val container =
            AppContainer(
                context = RuntimeEnvironment.getApplication(),
                entitlementRepositoryOverride = FakeEntitlementRepository(),
                accountAuthRepositoryOverride = fakeAuth,
                cloudSyncRepositoryOverride = fakeSync,
            )
        runBlocking { container.repository.ensureSeeded() }
        val rollsBefore = runBlocking { container.repository.filmRollDao.countRolls() }
        assertTrue(rollsBefore >= 1)

        composeRule.setContent {
            AppRoot(
                initialRoute = MainActivity.ROUTE_SETTINGS,
                containerOverride = container,
            )
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("btn_logout").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Log Out of Cloud Sync?").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_confirm_logout").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            fakeAuth.accountState.value == AccountState.SignedOut &&
                composeRule
                    .onAllNodesWithText("Logged out. Your local film rolls remain safe.")
                    .fetchSemanticsNodes()
                    .isNotEmpty()
        }
        assertEquals(1, fakeAuth.signOutCalls)
        assertTrue(fakeSync.resetLocalSyncMetadataCalls >= 1)
        composeRule.onNodeWithTag("btn_account_signin").performScrollTo().assertIsDisplayed()
        assertEquals(rollsBefore, runBlocking { container.repository.filmRollDao.countRolls() })
    }

    @Test
    fun subscriptionScreen_comparisonPlansActivationRestoreLinksAndNoDevStrings() {
        var currentTier by mutableStateOf(AppTier.FREE)
        var billingLive by mutableStateOf(false)
        var selectedPlan by mutableStateOf(BillingPlanOption.YEARLY)
        var isFossMode by mutableStateOf(false)
        var restoreCalls = 0
        var privacyCalls = 0
        var termsCalls = 0
        var backCalls = 0
        val messages = mutableListOf<String>()

        composeRule.setContent {
            SilverGrainTheme {
                SubscriptionScreen(
                    tier = currentTier,
                    isBillingLive = billingLive,
                    selectedPlan = selectedPlan,
                    billingCatalog =
                        BillingCatalogState(
                            isConnected = billingLive,
                            offers =
                                mapOf(
                                    BillingPlanOption.MONTHLY to
                                        BillingProductOffer(BillingPlanOption.MONTHLY, "$2.99"),
                                    BillingPlanOption.YEARLY to
                                        BillingProductOffer(BillingPlanOption.YEARLY, "$19.99"),
                                    BillingPlanOption.LIFETIME to
                                        BillingProductOffer(BillingPlanOption.LIFETIME, "$39.99"),
                                ),
                        ),
                    isFossBuild = isFossMode,
                    onSelectPlan = { selectedPlan = it },
                    onActivatePro = { plan, _ ->
                        currentTier = AppTier.PRO
                        messages.add("SilverGrain Pro (${plan.id})")
                    },
                    onSwitchToFree = { currentTier = AppTier.FREE },
                    onRestorePurchases = { restoreCalls++ },
                    onOpenPrivacyPolicy = { privacyCalls++ },
                    onOpenTermsOfService = { termsCalls++ },
                    onShowMessage = { messages.add(it) },
                    onBack = { backCalls++ },
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onAllNodesWithText("BILLING_ENABLED", substring = true).assertCountEquals(0)
        composeRule.onNodeWithText("Free vs Pro").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Coupled EV Light Meter & Dial").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Schwarzschild Reciprocity Timer").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hyperfocal DoF & Sunny-16 Lab").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("AI Darkroom & Exposure Advisor").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("btn_subscribe_pro").performScrollTo().assertTextContains("Explore Pro Features Free")

        billingLive = true
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("plan_card_monthly").performScrollTo().performClick()
        composeRule.onNodeWithTag("btn_subscribe_pro").performScrollTo().assertTextContains("Upgrade to Pro • $2.99")
        composeRule.onNodeWithTag("plan_card_lifetime").performScrollTo().performClick()
        composeRule.onNodeWithTag("btn_subscribe_pro").performScrollTo().assertTextContains("Upgrade to Pro • $39.99")
        composeRule.onNodeWithTag("plan_card_yearly").performScrollTo().performClick()
        composeRule.onNodeWithTag("btn_subscribe_pro").performScrollTo().assertTextContains("Upgrade to Pro • $19.99")

        composeRule.onNodeWithTag("btn_subscribe_pro").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(AppTier.PRO, currentTier)
        composeRule.onNodeWithText("SilverGrain Pro Active").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("btn_switch_free").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("btn_restore_purchases").performScrollTo().performClick()
        composeRule.onNodeWithText("Privacy Policy").performScrollTo().performClick()
        composeRule.onNodeWithText("Terms of Service").performScrollTo().performClick()
        composeRule.onNodeWithTag("btn_subscription_back").performScrollTo().performClick()
        composeRule.waitForIdle()

        assertEquals(1, restoreCalls)
        assertEquals(1, privacyCalls)
        assertEquals(1, termsCalls)
        assertEquals(1, backCalls)
        assertTrue(messages.any { it.contains("SilverGrain Pro") })
        assertEquals(1, composeRule.onAllNodesWithTag("btn_manage_subscription").fetchSemanticsNodes().size)

        isFossMode = true
        composeRule.waitForIdle()
        assertEquals(0, composeRule.onAllNodesWithTag("plan_card_monthly").fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithTag("btn_manage_subscription").fetchSemanticsNodes().size)
    }

    @Test
    @Config(qualifiers = "w411dp-h891dp", fontScale = 1.5f)
    fun subscriptionScreen_rendersCleanlyAt150PercentFontScale() {
        composeRule.setContent {
            SilverGrainTheme {
                SubscriptionScreen(
                    tier = AppTier.FREE,
                    isBillingLive = true,
                    isFossBuild = false,
                    onActivatePro = { _, _ -> },
                    onSwitchToFree = {},
                    onRestorePurchases = {},
                    onOpenPrivacyPolicy = {},
                    onOpenTermsOfService = {},
                    onShowMessage = {},
                    onBack = {},
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("plan_card_yearly").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("btn_subscribe_pro").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun settings_studioHubPrivacyAndDeleteAccountLinks_areDisplayedAndInteractive() {
        val fakeAuth =
            FakeAccountAuthRepository(
                initialAccount =
                    AccountState.SignedIn(
                        uid = "uid-links",
                        displayName = "Henri Cartier",
                        email = "henri@silvergrain.app",
                        provider = AuthProvider.EMAIL_FIREBASE,
                    ),
                capabilities = playAuthCapabilities(),
            )
        val container =
            AppContainer(
                context = RuntimeEnvironment.getApplication(),
                entitlementRepositoryOverride = FakeEntitlementRepository(),
                accountAuthRepositoryOverride = fakeAuth,
                cloudSyncRepositoryOverride = FakeCloudSyncRepository(),
            )

        composeRule.setContent {
            AppRoot(
                initialRoute = MainActivity.ROUTE_SETTINGS,
                containerOverride = container,
            )
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("btn_settings_privacy_web").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("btn_account_delete_web").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("btn_privacy_policy").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("btn_privacy_web_link").assertIsDisplayed().performClick()
        composeRule.onNodeWithText("Close").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("btn_delete_account").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("btn_delete_account_web_link").assertIsDisplayed().performClick()
    }

    @Test
    @Config(qualifiers = "w411dp-h891dp", fontScale = 1.5f)
    fun appRoot_rendersCleanlyAt150PercentFontScale() {
        composeRule.setContent {
            AppRoot()
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("exposure_dial").assertIsDisplayed()
        composeRule.onNodeWithTag("tab_settings").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Calibration & Settings").assertIsDisplayed()
    }

    private fun playAuthCapabilities(): AuthCapabilities =
        AuthCapabilities(
            isSignInSupported = true,
            isEmailAuthSupported = true,
            isCloudSyncSupported = true,
            isLiveFirebaseConfigured = true,
            providerLabel = "Google & Email Cloud Account",
        )
}
