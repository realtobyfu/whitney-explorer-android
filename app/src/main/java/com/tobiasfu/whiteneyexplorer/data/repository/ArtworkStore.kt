package com.tobiasfu.whiteneyexplorer.data.repository

import com.tobiasfu.whiteneyexplorer.data.model.Artwork

object ArtworkStore {
    private val cache = mutableMapOf<String, Artwork>()

    fun put(artwork: Artwork) {
        cache[artwork.id] = artwork
    }

    fun get(id: String): Artwork? {
        return cache[id]
    }
}
