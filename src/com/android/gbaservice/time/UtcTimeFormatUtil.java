/*
 * Copyright (C) 2021 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.gbaservice.time;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class UtcTimeFormatUtil {
    public static final String TIME_FORMAT_PATTERN =
            "^\\d{4}(-\\d{2}(-\\d{2}(T\\d{2}:\\d{2}(:\\d{2}(\\.\\d{1,4})?)?Z)?)?)?$";

    private static final Pattern PATTERN = Pattern.compile(TIME_FORMAT_PATTERN);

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

        Matcher matcher = PATTERN.matcher(timeStr);

        boolean res = matcher.find();

        // final boolean res = timeStr.matches(TIME_FORMAT_PATTERN);
        return res;
    }
}
