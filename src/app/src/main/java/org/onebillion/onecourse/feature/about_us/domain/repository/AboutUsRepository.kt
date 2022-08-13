package org.onebillion.onecourse.feature.about_us.domain.repository

interface AboutUsRepository {
    /**
     * Returns true if about us should be shown
     *
     * @return
     */
    fun getShouldShowAboutUs(): Boolean

    /**
     * Sets should show about us.
     *
     * @param shouldShow
     */
    fun setShouldShowAboutUs(shouldShow: Boolean)
}