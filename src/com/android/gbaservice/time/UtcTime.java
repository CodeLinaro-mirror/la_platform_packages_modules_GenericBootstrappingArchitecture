package com.android.gbaservice.time;

import com.android.gbaservice.util.LogTag;
import com.android.gbaservice.util.GbaLog;

import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class UtcTime implements IUtcTimeStringRepresentation, Comparable<String> {
    private static final String TAG = LogTag.getTag(UtcTime.class);

    public static final String UTC_TIMEZONE_NAME = "UTC";

    private final Date date;

    private String dateUtc;

    /**
     * @param date - original local date
     */
    public UtcTime(final Date date) {
        super();
        this.date = date;
    }

    /**
     * @return date
     */
    public Date getDate() {
        return date;
    }

    public String getUtcString() {
        if (dateUtc == null) {
            final Calendar utcCalendar = getUtcCalendar();
            utcCalendar.setTime(date);

            int year = utcCalendar.get(Calendar.YEAR);
            int month = utcCalendar.get(Calendar.MONTH) + 1;
            int day = utcCalendar.get(Calendar.DAY_OF_MONTH);
            int hour = utcCalendar.get(Calendar.HOUR_OF_DAY);
            int min = utcCalendar.get(Calendar.MINUTE);
            int sec = utcCalendar.get(Calendar.SECOND);

            dateUtc = String.format(Locale.US, "%04d-%02d-%02dT%02d:%02d:%02dZ",
                    year, month, day, hour, min, sec);
        }

        return dateUtc;
    }

    /**
     * It adds some zeroes to the left
     */
    String fillLeftSideWithZerroes(int value, int estimatedLength) {
        String res = "";
        if (estimatedLength > 0) {
            res = "" + value;
            int delta = estimatedLength - res.length();
            if (delta > 0) {
                for (int i = 0; i < delta; i++) {
                    res = "0" + res;
                }
            }
        }
        return res;
    }

    /*
     * It compares UTC times
     * @see java.lang.Comparable#compareTo(java.lang.Object)
     */
    public int compareTo(final String another) {
        GbaLog.i(TAG, "compareTo()#started");

        boolean utcTimeFormat = UtcTimeFormatUtil.isUtcTimeFormat(another);
        if (utcTimeFormat == false) {
            throw new IllegalArgumentException("Wrong format of the parameter!");
        }

        final String utcString = getUtcString();
        if (utcString == null) {
            throw new IllegalArgumentException("Wrong format of the internal representation!");
        }

        final String upperCaseOfAnother = another.toUpperCase();

       GbaLog.d(TAG, "compareTo()#   utcStringThis=" + utcString + "   another="
               + upperCaseOfAnother);

        final int res = utcString.compareTo(upperCaseOfAnother);
        GbaLog.d(TAG, "compareTo()#finished   res=" + res);
        return res;
    }

    /**
     * @return current UtcTime
     */
    public static UtcTime getCurrent() {
        final Calendar utcCalendarCurrent = getUtcCalendar();

        final Date time = utcCalendarCurrent.getTime();
        final UtcTime utcTime = new UtcTime(time);

        return utcTime;
    }

    /**
     * @return an instance of Calendar in UTC timezone
     */
    public static Calendar getUtcCalendar() {
        final TimeZone utcTimezone = TimeZone.getTimeZone(UTC_TIMEZONE_NAME);
        final Calendar utcCalendarCurrent = Calendar.getInstance(utcTimezone);
        return utcCalendarCurrent;
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((date == null) ? 0 : date.hashCode());
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        UtcTime other = (UtcTime) obj;
        if (date == null) {
            if (other.date != null)
                return false;
        } else if (!date.equals(other.date))
            return false;
        return true;
    }

    @Override
    public String toString() {
        return "UtcTime [date=" + date + ", dateUtc=" + getUtcString() + "]";
    }
}
