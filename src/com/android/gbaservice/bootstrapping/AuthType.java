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

package com.android.gbaservice.bootstrapping;

import java.util.HashMap;
import java.util.Map;

public enum AuthType {
    DIGEST("Digest"),
    BASIC("basic"),
    AUTH("auth"),
    AUTH_INT("auth-int"),
    AKA("aka");

    private static final Map<String, AuthType> valuesMapping = new HashMap<>();

    static {
        for (AuthType authType : values()) {
            valuesMapping.put(authType.stringValue.toLowerCase(), authType);
        }
    }

    private final String stringValue;

    AuthType(final String stringValue) {
        this.stringValue = stringValue;
    }

    public static AuthType parse(String stringValue) {
        return valuesMapping.get(stringValue.toLowerCase());
    }
}
