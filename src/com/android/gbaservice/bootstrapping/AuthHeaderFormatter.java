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

/**
 * This class returns the formatted authorization header
 */
public class AuthHeaderFormatter {
    private static final String TAG = LogTag.getTag(AuthHeaderFormatter.class);

    private final AuthHeader mAuthHeader;

    public AuthHeaderFormatter(AuthHeader authHeader) {
        this.mAuthHeader = authHeader;
    }

    /**
     * @return Formatted String Authorization header value
     */
    public String getHeaderValue() {
        if (mAuthHeader == null) {
            throw new IllegalStateException("The authorizationHeader must be not null.");
        }

        String value = null;
        if (mAuthHeader.getResponse() == null || mAuthHeader.getResponse().length() == 0) {
            value = formatInitial();
        } else {
            value = formatWithResponse();
        }

        return value;
    }

    /**
     * @return formatted String for initial request
     */
    private String formatInitial() {
        final String username = getNotNullString(mAuthHeader.getUsername());
        final String realm = getNotNullString(mAuthHeader.getRealm());
        final String nonce = getNotNullString(mAuthHeader.getNonce());
        final String uri = getNotNullString(mAuthHeader.getUri());
        final String response = getNotNullString(mAuthHeader.getResponse());

        String res = getHeaderValueFormatInitial(username, realm, nonce, uri, response);
        return res;
    }

    /**
     * @return formatted String for final request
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

        GbaLog.d(TAG, "formatWithResponse() auts = " + auts + " response = " + response);

        String res;
        if (auts.length() > 0) {
            res = getHeaderValueFormatWithAuts(username, realm, nonce, uri, qop, nc, cnonce,
                    response, opaque, algorithm, auts);
        } else {
            res = getHeaderValueFormatWithResponse(username, realm, nonce, uri, qop, nc, cnonce,
                    response, opaque, algorithm);
        }

        return res;
    }

    /**
     * @param input original string
     * @return not null string
     */
    private String getNotNullString(String input) {
        if (input == null) {
            return "";
        }
        return input;
    }

    /**
     * This method is used to return formatted header value.
     * @return formatted string
     */
    private String getHeaderValueFormatInitial(String username, String realm, String nonce,
            String uri, String response) {
        return String.format("Digest username=\"%s\", realm=\"%s\", nonce=\"%s\", uri=\"%s\""
                + ", response=\"%s\"", username, realm, nonce, uri, response);
    }

    /**
     * This method is used to return formatted header value with response.
     * @return formatted string
     */
    private String getHeaderValueFormatWithResponse(String username, String realm, String nonce,
            String uri, String qop, String nc, String cnonce, String response, String opaque,
            String algorithm) {
        return String.format("Digest username=\"%s\", realm=\"%s\", nonce=\"%s\", uri=\"%s\", "
                + "qop=%s, nc=%s, cnonce=\"%s\", response=\"%s\", opaque=\"%s\", algorithm=%s",
                username, realm, nonce, uri, qop, nc, cnonce, response, opaque, algorithm);
    }

    /**
     * This method is used to return formatted header value with Auts.
     * @return formatted string
     */
    private String getHeaderValueFormatWithAuts(String username, String realm, String nonce,
            String uri, String qop, String nc, String cnonce, String response, String opaque,
            String algorithm, String auts) {
        return String.format("Digest username=\"%s\", realm=\"%s\", nonce=\"%s\", uri=\"%s\", "
                + "qop=%s, nc=%s, cnonce=\"%s\", response=\"%s\", opaque=\"%s\", algorithm=%s,"
                + " auts=\"%s\"", username, realm, nonce, uri, qop, nc, cnonce, response, opaque,
                algorithm, auts);
    }
}
