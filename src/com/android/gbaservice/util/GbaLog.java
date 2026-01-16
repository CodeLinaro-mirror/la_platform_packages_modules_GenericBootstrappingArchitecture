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

package com.android.gbaservice.util;

import android.util.Log;

/**
 * This class specifies the Log information to be displayed while debugging
 */
public final class GbaLog {
    public static final String TAG = "GbaLog";
    private static boolean sGbaLog = true;
    public static final boolean USER_MODE = android.os.Build.TYPE.equals("user");
    private static final int OPT_DEBUG_ON = 0x10000000;
    private static final int OPT_FILE_INFO = 0x00000400;
    private static final int OPTION = 0;

    /**
     * It is used to specify debug logs
     * @param tag tag
     * @param log log
     */
    public static void d(String tag, String log) {
        if (sGbaLog && isDebuggable()) {
            Log.d(TAG, getMessage(log));
        }
    }

    /**
     * It is used to specify info logs
     * @param tag tag
     * @param log log
     */
    public static void i(String tag, String log) {
        if (sGbaLog) {
            Log.i(TAG, getMessage(log));
        }
    }

    /**
     * It is used to specify warning logs
     * @param tag tag
     * @param log log
     */
    public static void w(String tag, String log) {
        if (sGbaLog) {
            Log.w(tag, getMessage(log));
        }
    }

    /**
     * It is used to specify error logs
     * @param tag tag
     * @param log log
     */
    public static void e(String tag, String log) {
        if (sGbaLog) {
            Log.e(tag, getMessage(log));
        }
    }

    /**
     * It is used to specify error logs with exception message
     * @param tag tag
     * @param log log
     * @param ex exception
     */
    public static void e(String tag, String log, Throwable ex) {
        if (sGbaLog) {
            Log.e(tag, getMessage(log), ex);
        }
    }

    /**
     * It specifies if debuggable is enabled or not
     * @return true=if enabled, or false
     */
    public static boolean isDebuggable() {
        //return false;
        return !USER_MODE || isOptionEnabled(OPT_DEBUG_ON);
    }

    /**
     * It specifies if the OPTION is enabled
     * @param option input integer value
     * @return true=if enable, false=if disabled
     */
    public static boolean isOptionEnabled(int option) {
        return (OPTION & option) != 0;
    }

    private static String getMessage(String log) {
        StackTraceElement[] elements = (new Throwable()).getStackTrace();
        StackTraceElement ste = elements[2];

        if (isOptionEnabled(OPT_FILE_INFO)) {
            return "[" + lastSubString(ste.getClassName(), ".") + "::" + ste.getMethodName() + "] "
                    + log + " --- " + ste.getFileName() + ":" + ste.getLineNumber();
        } else {
            return "[" + lastSubString(ste.getClassName(), ".") + "::" + ste.getMethodName()
                    + ":" + ste.getLineNumber() + "] " + log;
        }
    }

    /**
     * It returns the last substring from the input provided
     * @param s input string
     * @param delimiter delimiter string to indicate the substring to be returned
     * @return substring of the input string
     */
    public static String lastSubString(String s, String delimiter) {
        if (s == null) {
            return "(null)";
        } else if (s.isEmpty()) {
            return "(empty)";
        } else {
            int index = (delimiter == null) ? (-1) : s.lastIndexOf(delimiter);
            return (index < 0) ? s : s.substring(index + 1);
        }
    }
}
