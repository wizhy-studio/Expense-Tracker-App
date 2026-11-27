# Add project specific ProGuard rules here.
# Keep Room entities & database classes if needed
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**
