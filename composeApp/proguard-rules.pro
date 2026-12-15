# kotlinx.serialization: keep the generated serializers of the DTOs and the navigation routes.
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.**
-keepclassmembers class com.drivetheory.app.data.dto.** {
    *** Companion;
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.drivetheory.app.data.dto.**$$serializer { *; }
-keepclassmembers class com.drivetheory.app.ui.navigation.** {
    *** Companion;
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.drivetheory.app.ui.navigation.**$$serializer { *; }
