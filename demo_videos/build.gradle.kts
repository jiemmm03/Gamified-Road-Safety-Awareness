// Play Asset Delivery pack holding the Simulation demonstration videos.
// install-time: Google Play installs it together with the app, and the app reads the files through
// AssetManager exactly as before (path "demonstrations/..."), so no runtime download code is needed.
// It keeps the large videos out of the base module's 200 MB download limit.
// Note: packs are only delivered from an app bundle (.aab) via Play or bundletool; a plain APK from
// assembleRelease does not contain them. Debug APKs include the videos directly (see app/build.gradle.kts).
plugins {
    alias(libs.plugins.android.asset.pack)
}

assetPack {
    packName.set("demo_videos")
    dynamicDelivery {
        deliveryType.set("install-time")
    }
}
