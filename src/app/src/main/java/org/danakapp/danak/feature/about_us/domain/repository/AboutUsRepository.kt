package org.danakapp.danak.feature.about_us.domain.repository

interface AboutUsRepository {
    /**
     * Sets should show about us.
     *
     * @param shouldShow
     */
    fun setShouldShowAboutUs(shouldShow: Boolean)
}