# Preserve line numbers for Play Console crash symbolication
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Room SQLite Database & Entities
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keep @androidx.room.Dao interface *
-dontwarn androidx.room.paging.**

# Firestore & Firebase @Keep data models
-keep @androidx.annotation.Keep class * { *; }
-keep class com.example.data.** { *; }
-keep class com.google.firebase.firestore.** { *; }
-keepattributes Signature,*Annotation*,EnclosingMethod,InnerClasses

# Jetpack Credential Manager & Google Sign-In
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }
-dontwarn javax.annotation.**
