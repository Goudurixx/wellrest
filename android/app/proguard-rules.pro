# Manifest-declared components (activities, services, receiver) are kept automatically by R8.
# Nothing reflective in this app; keep line numbers for readable Play Console crash reports.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Shizuku: newProcess is called by reflection (ShizukuSetup.exec)
-keep class rikka.shizuku.Shizuku { *; }
