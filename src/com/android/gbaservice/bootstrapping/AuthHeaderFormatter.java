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

import com.android.gbaservice.util.GbaLog;
import com.android.gbaservice.util.LogTag;

public class AuthHeaderFormatter {
    private static final String TAG = LogTag.getTag(AuthHeaderFormatter.class);

    private static final String HEADER_VALUE_FORMAT_INITIAL = ""
            + "Digest username=\"%s\", realm=\"%s\", nonce=\"%s\", uri=\"%s\", response=\"%s\"";

    private static final String HEADER_VALUE_FORMAT_WITH_RESPONSE = ""
            + "Digest username=\"%s\", realm=\"%s\", nonce=\"%s\", uri=\"%s\", qop=%s, "
            + "nc=%s, cnonce=\"%s\", response=\"%s\", opaque=\"%s\", algorithm=%s";

    private static final String HEADER_VALUE_FORMAT_WITH_AUTS = ""
            + "Digest username=\"%s\", realm=\"%s\", nonce=\"%s\", uri=\"%s\", qop=%s, "
            + "nc=%s, cnonce=\"%s\", response=\"%s\", opaque=\"%s\", algorithm=%s, auts=\"%s\"";

    private final AuthHeader mAuthHeader;

    public AuthHeaderFormatter(AuthHeader authHeader) {
        this.mAuthHeader = authHeader;
    }

    /**
     * @return Authorization header value
     */
    public String getHeaderValue() {
        GbaLog.d(TAG, "getHeaderValue()#started authHeader=" + mAuthHeader);

        if (mAuthHeader == null) {
            throw new IllegalStateException("The authorizationHeader must be not null.");
        }

        String value = null;
        if (mAuthHeader.getResponse() == null || mAuthHeader.getResponse().length() == 0) {
            value = formatInitial();
        } else {
            value = formatWithResponse();
        }

        GbaLog.d(TAG, "getHeaderValue()#finished value=" + value);
        return value;
    }

    /**
     * @return formatted for initial request
     */
    private String formatInitial() {
        final String username = getNotNullString(mAuthHeader.getUsername());
        final String realm = getNotNullString(mAuthHeader.getRealm());
        final String nonce = getNotNullString(mAuthHeader.getNonce());
        final String uri = getNotNullString(mAuthHeader.getUri());
        final String response = getNotNullString(mAuthHeader.getResponse());

        String res = String.format(HEADER_VALUE_FORMAT_INITIAL, username, realm, nonce, uri,
                response);
        return res;
    }

    /**
     * @return formatted for final request
     */
    private String formatWithResponse() {
        final String username = getNotNullString(mAuthHeader.getUsername());
        final String realm = getNotNullString(mAuthHeader.getRealm());
        final String nonce = getNotNullString(mAuthHeader.getNonce());
        final String uri = getNotNullString(mAuthHeader.getUri());
        final String qop = getNotNullString(mAuthHeader.getQop());
        final String nc = getNotNullString(mAuthHeader.getNc());
        final String cnonce = getNotNullString(mAuthHeader.getCnonce());
        final String response = getNotNullString(mAuthHeader.getResponse());
        final String opaque = getNotNullString(mAuthHeader.getOpaque());
        final String algorithm = getNotNullString(mAuthHeader.getAlgorithm());
        final String auts = getNotNullString(mAuthHeader.getAuts());

        GbaLog.d(TAG, "formatWithResponse()#Entered   auts=" + auts + " response=" + response);

        String res;
        if (auts.length() > 0) {
            res = String.format(HEADER_VALUE_FORMAT_WITH_AUTS, username, realm, nonce, uri, qop,
                    nc, cnonce, response, opaque, algorithm, auts);
        } else {
            res = String.format(HEADER_VALUE_FORMAT_WITH_RESPONSE, username, realm, nonce, uri,
                    qop, nc, cnonce, response, opaque, algorithm);
        }

        return res;
    }

    /**
     * @param input - original string
     * @return not null string
     */
    private String getNotNullString(String input) {
        if (input == null) {
            return "";
        }
        return input;
    }
}
