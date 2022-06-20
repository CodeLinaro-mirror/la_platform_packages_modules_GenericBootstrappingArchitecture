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

import android.os.Build;
import android.util.Log;

public final class GbaLog {
    public static final String TAG = "GbaLog";
    private static boolean s_GBA_LOG = true;
    public static final boolean USER_MODE = android.os.Build.TYPE.equals("user");
    private static final int OPT_DEBUG_ON = 0x10000000;
    private static final int OPT_FILE_INFO = 0x00000400;
    private static final int OPTION = 0;

    public static void d(String tag, String log) {
        if (s_GBA_LOG && isDebuggable()) {
            Log.d(TAG, getMessage(log));
        }
    }

    public static void i(String tag, String log) {
        if (s_GBA_LOG) {
            Log.i(TAG, getMessage(log));
        }
    }

    public static void w(String tag, String log) {
        if (s_GBA_LOG) {
            Log.w(tag, getMessage(log));
        }
    }

    public static void e(String tag, String log) {
        if (s_GBA_LOG) {
            Log.e(tag, getMessage(log));
        }
    }

    public static void e(String tag, String log, Throwable ex) {
        if (s_GBA_LOG) {
            Log.e(tag, getMessage(log), ex);
        }
    }

    public static void init() {
        i(TAG, "init");

        String mode = Build.TYPE;

        if ("user".equalsIgnoreCase(mode)) {
            e(TAG, "log is disabled");
            s_GBA_LOG = false;
        } else {
            w(TAG, "log is enabled");
            s_GBA_LOG = true;
        }
    }

    public static boolean isDebuggable() {
        //return false;
        return !USER_MODE || isOptionEnabled(OPT_DEBUG_ON);
    }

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
