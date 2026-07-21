# Room rules
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keep class * extends androidx.room.Entity

# Jsoup rules - Keep only what is necessary
-keep class org.jsoup.nodes.** { *; }
-keep class org.jsoup.select.** { *; }
-keep class org.jsoup.Jsoup { *; }

# General attributes
-keepattributes Signature, AnnotationDefault, EnclosingMethod, InnerClasses, *Annotation*
-keepattributes SourceFile, LineNumberTable

# Keep data classes and entities for serialization/deserialization
-keep class com.example.newsfuse.datasource.data.** { *; }
-keep class com.example.newsfuse.datasource.local.db.entity.** { *; }
-keep class com.example.newsfuse.datasource.local.db.dao.** { *; }
