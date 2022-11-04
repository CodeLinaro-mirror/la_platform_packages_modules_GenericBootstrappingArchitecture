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

/**
 * This class provides the prefix for the GBA logs
 */
public class LogTag {
    public static final String SERVICE = "GBA";

    /**
     * It is common prefix for all GBA service logs
     */
    public static final String LOGS_SERVICE_PREFIX = SERVICE + "     ";

    /**
     * It obtains logging TAG.
     *
     * @param classRef - a reference to a class
     * @return new TAG
     */
    public static String getTag(final Class<? extends Object> classRef) {
        String tag = LOGS_SERVICE_PREFIX;

        if (classRef != null) {
            final String fullClassName = classRef.getName();
            final String className = getClassName(fullClassName);
            tag += className;
        }

        return tag;
    }

    /**
     * It obtains class name from full path
     *
     * @param fullName - full class name
     * @return class name without path
     */
    private static String getClassName(final String fullName) {
        String className = "";
        if (fullName != null) {
            final int lastDotIndex = fullName.lastIndexOf('.');
            className = fullName.substring(lastDotIndex + 1);
        }
        return className;
    }
}
