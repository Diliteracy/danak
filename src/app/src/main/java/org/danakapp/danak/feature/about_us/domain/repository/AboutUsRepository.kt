package org.danakapp.danak.feature.about_us.domain.repository

interface AboutUsRepository {
    /**
     * Returns true if about us should be shown
     *
     *  @return {@code true} if the "About Us" section should be shown, {@code false} otherwise.
     */
    fun getShouldShowAboutUs(): Boolean

    /**
     * Sets should show about us.
     *
     * @param shouldShow
     */
    fun setShouldShowAboutUs(shouldShow: Boolean)
}