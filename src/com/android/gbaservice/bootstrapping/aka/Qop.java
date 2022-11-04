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

import java.util.StringTokenizer;

/**
 * This class is used to parse the QOP from Authentication Header received from HTTP response
 */
public class Qop {
    private static final String QOP_AUTH_NAME = "auth";
    private static final String QOP_AUTH_INT_NAME = "auth-int";
    private static final String QOP_DEFAULT = QOP_AUTH_INT_NAME;

    private enum QopValues {
        QOP_UNSPECIFIED(""),
        QOP_AUTH(QOP_AUTH_NAME),
        QOP_AUTH_INT(QOP_AUTH_INT_NAME),
        QOP_UNKNOWN_NOT_EMPTY("");

        private final String mName;

        QopValues(String name) {
            this.mName = name;
        }

        public String getName() {
            return mName;
        }
    }

    private final QopValues mValue;

    private Qop(QopValues value) {
        super();
        this.mValue = value;
    }

    /**
     * @return true if it is auth
     */
    public boolean isAuth() {
        boolean res = mValue == QopValues.QOP_AUTH;
        return res;
    }

    /**
     * @return true if it is auth-int
     */
    public boolean isAuthInt() {
        boolean res = mValue == QopValues.QOP_AUTH_INT;
        return res;
    }

    /**
     * @return true if it wasn't specified
     */
    public boolean isUnspecified() {
        boolean res = mValue == QopValues.QOP_UNSPECIFIED;
        return res;
    }

    /**
     * @return name
     */
    public String getName() {
        String res = mValue.getName();
        return res;
    }

    /**
     * It parses qop from string
     *
     * @param qopFromResponse original string
     * @return object representation
     */
    public static Qop parseServerQop(final String qopFromResponse) {
        Qop qopRes = null;
        if (qopFromResponse == null || qopFromResponse.length() == 0) {
            qopRes = new Qop(QopValues.QOP_UNSPECIFIED);

        } else if (qopFromResponse.equalsIgnoreCase(QopValues.QOP_AUTH.getName())) {
            qopRes = new Qop(QopValues.QOP_AUTH);

        } else if (qopFromResponse.equalsIgnoreCase(QopValues.QOP_AUTH_INT.getName())) {
            qopRes = new Qop(QopValues.QOP_AUTH_INT);

        } else if (qopFromResponse.contains(",")) {
            StringTokenizer tk = new StringTokenizer(qopFromResponse, ",");
            while (tk.hasMoreTokens()) {
                final String token = tk.nextToken().trim();
                if (token.equalsIgnoreCase(QOP_DEFAULT)) {
                    qopRes = new Qop(QopValues.QOP_AUTH_INT);
                    break;
                }
            }

        } else {
            qopRes = new Qop(QopValues.QOP_UNKNOWN_NOT_EMPTY);
        }
        return qopRes;
    }

    @Override
    public String toString() {
        return "Qop [value=" + mValue + "]";
    }
}
