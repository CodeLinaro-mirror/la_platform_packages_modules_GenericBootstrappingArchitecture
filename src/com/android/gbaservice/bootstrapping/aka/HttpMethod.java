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

package com.android.gbaservice.bootstrapping.aka;

public enum HttpMethod {
    NONE(""),
    GET("GET"),
    POST("POST"),
    UNKNOWN("UNKNOWN");

    private final String mNAME;

    HttpMethod(String name) {
        this.mNAME = name;
    }

    public String getName() {
        return mNAME;
    }

    /**
     * It parses string representation of HTTP method
     *
     * @param methodStr name of method
     * @return object representation of HTTP method
     */
    public static HttpMethod parse(final String methodStr) {
        if (methodStr == null || methodStr.length() == 0) {
            return NONE;
        }
        for (HttpMethod value : HttpMethod.values()) {
            if (value.getName().equalsIgnoreCase(methodStr)) {
                return value;
            }
        }
        return UNKNOWN;
    }
}
