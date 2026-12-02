package com.pterodactylstfw.gymbuddy

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache

class GymBuddyApp : Application(), ImageLoaderFactory {
    // Pozele exercitiilor nu se schimba niciodata. raw.githubusercontent trimite max-age=300,
    // asa ca fara respectCacheHeaders(false) Coil reverifica pe retea dupa 5 minute si se vede incarcarea.
    override fun newImageLoader(): ImageLoader = ImageLoader.Builder(this)
        .respectCacheHeaders(false)
        .memoryCache { MemoryCache.Builder(this).maxSizePercent(0.25).build() }
        .diskCache {
            DiskCache.Builder()
                .directory(cacheDir.resolve("image_cache"))
                .maxSizeBytes(200L * 1024 * 1024) // toate cele ~1750 de poze (~70 KB fiecare) au ~125 MB
                .build()
        }
        .crossfade(true)
        .build()
}
