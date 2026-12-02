# Keep line numbers so Play Console / Crashlytics stack traces can be deobfuscated with the mapping file.
-keepattributes SourceFile,LineNumberTable,Signature,*Annotation*,InnerClasses,EnclosingMethod
-renamesourcefileattribute SourceFile

# Firestore maps documents to these classes by reflection (toObject / set). Renaming their fields
# or removing their no-arg constructors would silently break reads and writes in release builds.
-keep class com.pterodactylstfw.gymbuddy.data.dto.** { *; }
