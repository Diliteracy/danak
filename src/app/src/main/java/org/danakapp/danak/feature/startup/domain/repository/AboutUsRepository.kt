package org.danakapp.danak.feature.startup.domain.repository

interface AboutUsRepository {
    /**
     * Returns true if about us should be shown
     *
     *  @return {@code true} if the "About Us" section should be shown, {@code false} otherwise.
     */
    fun getShouldShowAboutUs(): Boolean
}