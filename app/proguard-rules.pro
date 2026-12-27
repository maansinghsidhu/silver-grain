# R8 / ProGuard keep rules for SilverGrain (io.appfactory.silvergrain)
-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod, RuntimeVisibleAnnotations, AnnotationDefault
-dontwarn kotlin.annotations.jvm.**
-dontwarn kotlinx.coroutines.debug.**
-dontwarn org.slf4j.**
-dontwarn java.lang.invoke.StringConcatFactory

# kotlinx.serialization (FilmStock, ReciprocityModel, FilmFormat, FilmType, Firebase AI Logic JSON)
-dontwarn kotlinx.serialization.**
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class io.appfactory.silvergrain.domain.**$$serializer { *; }
-keepclassmembers class io.appfactory.silvergrain.domain.** {
    *** Companion;
}
-keepclasseswithmembers class io.appfactory.silvergrain.domain.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep @kotlinx.serialization.Serializable class io.appfactory.silvergrain.** { *; }
-keep,includedescriptorclasses class io.appfactory.silvergrain.data.**$$serializer { *; }
-keepclassmembers class io.appfactory.silvergrain.data.** {
    *** Companion;
}
-keepclasseswithmembers class io.appfactory.silvergrain.data.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-if @kotlinx.serialization.Serializable class **
-keepclassmembers class <1> {
    static <1>$Companion Companion;
}

# Room Database, Entities, DAOs & query projection classes
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao class * { *; }
-keep class io.appfactory.silvergrain.data.RollWithFrameCount { *; }

# Glance AppWidget & Quick Settings TileService
-keep class io.appfactory.silvergrain.platform.LoadedRollGlanceWidget { *; }
-keep class io.appfactory.silvergrain.platform.LoadedRollWidgetReceiver { *; }
-keep class io.appfactory.silvergrain.platform.InstantMeterTileService { *; }
-keep class * extends androidx.glance.appwidget.GlanceAppWidget { *; }
-keep class * extends androidx.glance.appwidget.GlanceAppWidgetReceiver { *; }

# Optical, Reciprocity & Darkroom Domain Engines
-keep class io.appfactory.silvergrain.domain.OpticalExposureEngine { *; }
-keep class io.appfactory.silvergrain.domain.ExposureFormatters { *; }
-keep class io.appfactory.silvergrain.domain.FilmStockCatalog { *; }
-keep class io.appfactory.silvergrain.domain.OfflineDarkroomHeuristicEngine { *; }

# Play-flavor Firebase AI Logic / Ktor / Credentials / Play Billing (no-op in FOSS flavor)
-dontwarn io.ktor.**
-dontwarn com.google.firebase.ai.**
-dontwarn com.android.billingclient.**
-dontwarn com.google.errorprone.annotations.**
-dontwarn javax.annotation.**
-keep class com.google.firebase.ai.** { *; }
