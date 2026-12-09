-keep class com.ecodala.core.data.remote.OverpassResponse { *; }
-keep class com.ecodala.core.data.remote.OverpassElement { *; }
-keep class com.ecodala.core.data.remote.OverpassCoordinates { *; }
-keep class com.ecodala.core.domain.model.** { *; }
-keep class kotlin.Metadata { *; }

-dontwarn org.osmdroid.**
-dontwarn okhttp3.**
-dontwarn okio.**
