package org.danakapp.danak.core.time;

import java.util.Calendar;

/**
 * The DayHelper class provides utility methods for working with dates and times.
 */
public class DayHelper {
    /**
     * @return int 0-30
     * 0 - new moon(no moon visible)
     * 15 - full moon
     * 1-14, 16-30 part moon visible
     */
    public static int getCurrentMoonPhase() {
        Calendar calendar = Calendar.getInstance();
        int lp = 2551443; // full moon phase(from full to full) in seconds
        calendar.setTimeInMillis(System.currentTimeMillis());
        calendar.set(Calendar.HOUR_OF_DAY, 20);
        calendar.set(Calendar.MINUTE, 35);
        calendar.set(Calendar.SECOND, 0);
        long now = calendar.getTimeInMillis();

        calendar.set(Calendar.YEAR, 1970);
        calendar.set(Calendar.MONTH, Calendar.JANUARY);
        calendar.set(Calendar.DATE, 7);
        long new_moon = calendar.getTimeInMillis();
        long phase = ((now - new_moon) / 1000) % lp;
        return (int) (Math.floor(phase / (24 * 3600)) + 1);
    }

    /**
     * Gets current day of the week for the child menu.
     *
     * @return int 1-7 where 1 - Monday
     */
    public static int getCurrentDayOfWeek() {
        Calendar calendar = Calendar.getInstance();
        int day = calendar.get(Calendar.DAY_OF_WEEK);
        day--;
        if (day < 1)
            day = 7;
        return day;
    }

    /**
     * Checks if the current time is between the disallow hours.
     *
     * @param startDisallowHour The starting hour of the disallow period.
     * @param endDisallowHour   The ending hour of the disallow period.
     * @return true if the current time is between the disallow hours, false otherwise.
     */
    public static boolean isCurrentTimeBetweenDisallowHours(int startDisallowHour,
                                                            int endDisallowHour) {
        int currentTime = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        return currentTime >= startDisallowHour || currentTime < endDisallowHour;
    }

    /**
     * Gets the current day.
     *
     * @return The current day as a long value representing the number of days since January 1, 1970.
     */
    public static long getCurrentDay() {
        return (long) System.currentTimeMillis() / (1000 * 60 * 60 * 24);
    }
}
