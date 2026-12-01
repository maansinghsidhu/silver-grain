package io.appfactory.silvergrain.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Matte Vulcanite & Darkroom Safelight (Dark)
val VulcaniteBlack = Color(0xFF111111)
val AnodizedPlate = Color(0xFF161616)
val RangefinderHousing = Color(0xFF1E1E1C)
val DialBezelDark = Color(0xFF282724)
val SilverEngraving = Color(0xFFF2EFE9)
val EtchedScaleDark = Color(0xFFACA69B)
val SafelightCrimsonDark = Color(0xFFFF666B)
val SafelightWellDark = Color(0xFF4C1114)
val SafelightOnWellDark = Color(0xFFFFDAD8)
val BrassGoldDark = Color(0xFFD4A11E)
val BrassWellDark = Color(0xFF3D2E05)
val BrassOnWellDark = Color(0xFFFBE094)
val EmulsionSageDark = Color(0xFF7FA89B)
val MachinedOutlineDark = Color(0xFF3D3B36)

// Baryta Photo Paper & Engraved Ink (Light)
val BarytaPaper = Color(0xFFF6F4EF)
val ContactSheetWhite = Color(0xFFFBF9F5)
val ArchivalSleeve = Color(0xFFEFECE4)
val LoupeRimLight = Color(0xFFE6E1D6)
val CarbonInk = Color(0xFF141413)
val PencilMarginLight = Color(0xFF57534B)
val SafelightCrimsonLight = Color(0xFFB91C1C)
val SafelightWellLight = Color(0xFFFEE2E2)
val SafelightOnWellLight = Color(0xFF450A0A)
val BrassGoldLight = Color(0xFF7D5200)
val BrassWellLight = Color(0xFFFEF0C7)
val BrassOnWellLight = Color(0xFF332100)
val StopBathTealLight = Color(0xFF2E6658)
val PaperOutlineLight = Color(0xFFCFC9BC)

val SilverGrainDarkColors =
    darkColorScheme(
        primary = SafelightCrimsonDark,
        onPrimary = Color(0xFF280003),
        primaryContainer = SafelightWellDark,
        onPrimaryContainer = SafelightOnWellDark,
        secondary = BrassGoldDark,
        onSecondary = Color(0xFF1D1500),
        secondaryContainer = BrassWellDark,
        onSecondaryContainer = BrassOnWellDark,
        tertiary = EmulsionSageDark,
        onTertiary = Color(0xFF0A241D),
        background = VulcaniteBlack,
        onBackground = SilverEngraving,
        surface = AnodizedPlate,
        onSurface = SilverEngraving,
        surfaceVariant = DialBezelDark,
        onSurfaceVariant = EtchedScaleDark,
        surfaceContainerLowest = VulcaniteBlack,
        surfaceContainerLow = AnodizedPlate,
        surfaceContainer = RangefinderHousing,
        surfaceContainerHigh = DialBezelDark,
        surfaceContainerHighest = Color(0xFF33312D),
        outline = MachinedOutlineDark,
        outlineVariant = Color(0xFF2B2A26),
        error = Color(0xFFFF6B6B),
        onError = Color(0xFF3A0606),
    )

val SilverGrainLightColors =
    lightColorScheme(
        primary = SafelightCrimsonLight,
        onPrimary = Color.White,
        primaryContainer = SafelightWellLight,
        onPrimaryContainer = SafelightOnWellLight,
        secondary = BrassGoldLight,
        onSecondary = Color.White,
        secondaryContainer = BrassWellLight,
        onSecondaryContainer = BrassOnWellLight,
        tertiary = StopBathTealLight,
        onTertiary = Color.White,
        background = BarytaPaper,
        onBackground = CarbonInk,
        surface = ContactSheetWhite,
        onSurface = CarbonInk,
        surfaceVariant = LoupeRimLight,
        onSurfaceVariant = PencilMarginLight,
        surfaceContainerLowest = Color.White,
        surfaceContainerLow = ContactSheetWhite,
        surfaceContainer = ArchivalSleeve,
        surfaceContainerHigh = LoupeRimLight,
        surfaceContainerHighest = Color(0xFFDDD7C9),
        outline = PaperOutlineLight,
        outlineVariant = Color(0xFFE2DDD1),
        error = Color(0xFFBA1A1A),
        onError = Color.White,
    )
