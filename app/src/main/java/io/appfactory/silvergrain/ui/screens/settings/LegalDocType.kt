package io.appfactory.silvergrain.ui.screens.settings

import androidx.annotation.StringRes
import io.appfactory.silvergrain.R

enum class LegalDocType(
    val title: String,
    val body: String,
) {
    PRIVACY(
        title = "SilverGrain Privacy Policy",
        body =
            "SilverGrain is built offline-first. Your light meter readings, film rolls, frame notes, " +
                "and camera gear stay stored locally on your device.\n\n" +
                "• FOSS Builds (F-Droid / GitHub): Zero telemetry, zero analytics, zero Google Play " +
                "Services, and zero network account dependencies.\n\n" +
                "• Google Play Builds: Account sign-in and Cloud Backup are 100% optional. When signed in, " +
                "your backup snapshot and meter preferences are transmitted over TLS and stored with " +
                "Google Cloud encryption at rest in SilverGrain's isolated database under your private user ID.\n\n" +
                "• Account Deletion: You may permanently delete your cloud account and synced cloud data " +
                "at any time from Settings -> Account -> Delete Account.",
    ),
    TERMS(
        title = "SilverGrain Terms of Service",
        body =
            "SilverGrain is provided under the Apache License 2.0.\n\n" +
                "• Optical & Darkroom Guidance: EV readings, Schwarzschild reciprocity estimates, " +
                "hyperfocal calculations, and darkroom recommendations are tools to assist your analog " +
                "photography workflow. Always bracket critical exposures.\n\n" +
                "• Subscriptions: Pro features unlock locally or via Google Play Billing when active. " +
                "Subscriptions may be managed or canceled anytime in Google Play Subscriptions.",
    ),
    LICENSES(
        title = "Open-Source Licenses",
        body =
            "SilverGrain is open-source software (Apache 2.0).\n\n" +
                "Bundled open-source components include:\n" +
                "• Kotlin & Jetpack Compose / Material 3 (Apache 2.0)\n" +
                "• AndroidX Room, DataStore & Glance (Apache 2.0)\n" +
                "• Syne, Instrument Sans & JetBrains Mono fonts (SIL Open Font License 1.1)",
    ),
    ;

    @get:StringRes
    val titleRes: Int
        get() =
            when (this) {
                PRIVACY -> R.string.legal_privacy_title
                TERMS -> R.string.legal_terms_title
                LICENSES -> R.string.legal_licenses_title
            }

    @get:StringRes
    val bodyRes: Int
        get() =
            when (this) {
                PRIVACY -> R.string.legal_privacy_body
                TERMS -> R.string.legal_terms_body
                LICENSES -> R.string.legal_licenses_body
            }
}
