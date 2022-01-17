package com.android.gbaservice.time;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class UtcTimeFormatUtil {
    public final static String sTIME_FORMAT_PATTERN =
            "^\\d{4}(-\\d{2}(-\\d{2}(T\\d{2}:\\d{2}(:\\d{2}(\\.\\d{1,4})?)?Z)?)?)?$";

    private static Pattern mPattern = Pattern.compile(sTIME_FORMAT_PATTERN);

    /**
     * It returns true if current string represents time in UTC
     *
     * @param timeStr - string with time
     * @return true if current string represents time in UTC
     */
    public static boolean isUtcTimeFormat(final String timeStr) {
        if (timeStr == null || timeStr.length() == 0) {
            return false;
        }

        Matcher matcher = mPattern.matcher(timeStr);

        boolean res = matcher.find();

        // final boolean res = timeStr.matches(TIME_FORMAT_PATTERN);
        return res;
    }
}
