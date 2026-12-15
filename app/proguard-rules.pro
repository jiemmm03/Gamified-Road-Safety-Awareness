# RoadSafe AI release shrinking rules.
#
# Room, Firebase (Firestore/Auth), Media3 and AndroidX ship their own consumer keep rules.
# The app maps Firestore documents by hand (no toObject()/reflection) and persists JSON via
# org.json, so no model classes need to be kept from obfuscation.

# Keep line numbers so release crash stack traces stay readable; hide the original file names.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
