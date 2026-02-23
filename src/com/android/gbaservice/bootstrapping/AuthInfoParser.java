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

import java.util.Locale;

/**
 * This class is used to parse the Authentication Info Header received from HTTP response
 */
public class AuthInfoParser implements IAuthInfoHeaderParser {
    private static final String TAG = LogTag.getTag(AuthInfoParser.class);
    private String mRespAuth = null;
    private String mNextNonce = null;
    private String mQop = null;
    private String mNonceCount = null;
    private String mCnonce = null;

    /**
     * @param authInfoLine Auth Info received from HTTP response
     * @return parsed Authentication Header
     */
    public AuthInfoHeader parse(String authInfoLine) {
        if (authInfoLine == null) {
            GbaLog.i(TAG, "parse : authInfoLine is null check "
                    + "if any parameter present after Authentication-Info : header");
            return null;
        }

        authInfoLine = authInfoLine.trim();
        String tempAuthLine = authInfoLine;

        GbaLog.d(TAG, "parse : authInfoLine = <" + authInfoLine + ">\n\n");

        // find first space index to remove Digest or Basic token from Line.
        int index = tempAuthLine.indexOf(' ');
        if (index != -1 && isTokenPresent(tempAuthLine)) {
            tempAuthLine = tempAuthLine.substring(index);
        }
        tempAuthLine = tempAuthLine.replaceAll("\\p{Space}", "");  // remove all in between spaces
        String[] authInfoTokens = tempAuthLine.split(",");

        for (String authInfoToken : authInfoTokens) {
            String[] fdNameValue = authInfoToken.split("=");

            if ("rspauth".equalsIgnoreCase(fdNameValue[0])) {
                fdNameValue[1] = authInfoToken.replaceAll("(?i)rspauth=", "");
                mRespAuth = fdNameValue[1].replaceAll("\"", "");
            } else if ("nonce".equalsIgnoreCase(fdNameValue[0])
                    || "nextnonce".equalsIgnoreCase(fdNameValue[0])) {
                fdNameValue[1] = authInfoToken.replaceAll("(?i)nextnoNce=", "");
                fdNameValue[1] = fdNameValue[1].replaceAll("(?i)nonce=", "");
                mNextNonce = fdNameValue[1].replaceAll("\"", "");
            } else if ("cnonce".equalsIgnoreCase(fdNameValue[0])) {
                fdNameValue[1] = authInfoToken.replaceAll("(?i)cnonce=", "");
                mCnonce = fdNameValue[1].replaceAll("\"", "");
            } else if ("nc".equalsIgnoreCase(fdNameValue[0])) {
                mNonceCount = fdNameValue[1].replaceAll("\"", "");
            } else if ("qop".equalsIgnoreCase(fdNameValue[0])) {
                mQop = fdNameValue[1].replaceAll("\"", "");
            }
        }

        AuthInfoHeader authInfoHeader = new AuthInfoHeader();

        authInfoHeader.setRspauth(mRespAuth);
        authInfoHeader.setNonce(mNextNonce);
        authInfoHeader.setCnonce(mCnonce);
        authInfoHeader.setNonceCount(mNonceCount);
        if (mQop.equalsIgnoreCase("auth") || mQop.equalsIgnoreCase("auth-int")
                || mQop.equalsIgnoreCase("auth,auth-int")) {
            authInfoHeader.setQop(mQop);
        } else {
            GbaLog.e(TAG, "parse un supported QOP (" + mQop + ") .... infrom operator");
        }

        GbaLog.i(TAG, "Authentication-Info : header parsed successfully!!!");

        return authInfoHeader;

    }

    boolean isTokenPresent(String temp) {
        temp = temp.toLowerCase(Locale.US);
        return !(temp.startsWith("rspauth") || temp.startsWith("nonce")
                || temp.startsWith("cnonce") || temp.startsWith("nc")
                || temp.startsWith("qop"));
    }
}
