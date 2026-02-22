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
 * It is used to parse the Authentication header received from HTTP response
 */
public class WwwAuthParser implements IWwwAuthHeaderParser {
    private static final String TAG = LogTag.getTag(WwwAuthParser.class);
    private String mRealm = null;
    private String mNonce = null;
    private String mQop = null;
    private String mOpaque = null;
    private String mAlgorithm = null;
    private String mStale = "false";

    /**
     *
     * @param wwwAuthenticateLine Authenticate Header received from HTTP response
     * @return parsed Authentication Header
     */
    public WwwAuthHeader parse(String wwwAuthenticateLine) {
        if (wwwAuthenticateLine == null) {
            GbaLog.d(TAG, "parse : wwwAuthenticateLine is null "
                    + "please check 401 message received contain "
                    + "Www-Authenticate header or not ");
            return null;
        }

        wwwAuthenticateLine = wwwAuthenticateLine.trim();
        String tempAuthLine = wwwAuthenticateLine;

        GbaLog.d(TAG, "parse : wwwAuthenticateLine <" + wwwAuthenticateLine + ">");

        // find first space index to remove Digest or Basic token from Line.
        int index = tempAuthLine.indexOf(' ');
        if (index != -1) {
            tempAuthLine = tempAuthLine.substring(index);
        }

        /*
            we can also use diff logic, to remove Digest (or) basic token from Line.
            please use below logic if Digest/Basic token is not at the beginning of Line.
            But as per spec it should be the first token in Www-AuthenticateLine

            tempAuthLine = tempAuthLine.replace("Digest","");  //works if auth scheme is Digest
            tempAuthLine = tempAuthLine.replace("Basic","");   //works if auth scheme is Basic

        */

        tempAuthLine = tempAuthLine.replaceAll("\\p{Space}", "");  // remove all in between spaces

        String[] authTokens = tempAuthLine.split(",");

        for (int i = 0; i < authTokens.length; i++) {
            GbaLog.d(TAG, "parse authToken[" + i + "] = <" + authTokens[i] + ">");

            String[] fdNameValue = authTokens[i].split("=");
             /* where fdNameValue is field name value
                      for example algorithm (field name )
                      and corresponding MD5 (value pf algorithm field)
             */

            if ("realm".equalsIgnoreCase(fdNameValue[0])) {
                // realm may not contain "=" symbol,but the below logic handles that scenario too.

                fdNameValue[1] = authTokens[i].replaceAll("(?i)realm=", "");
                mRealm = fdNameValue[1].replaceAll("\"", "");
            } else if ("nonce".equalsIgnoreCase(fdNameValue[0])) {
                // nonce may contain "=" symbol, so need to be handled.
                fdNameValue[1] = authTokens[i].replaceAll("(?i)nonce=", "");
                mNonce = fdNameValue[1].replaceAll("\"", "");
            } else if ("qop".equalsIgnoreCase(fdNameValue[0])) {
                // qop will not contain "="
                mQop = fdNameValue[1].replaceAll("\"", "");
            } else if ("opaque".equalsIgnoreCase(fdNameValue[0])) {
                // opaque may contain "="
                fdNameValue[1] = authTokens[i].replaceAll("(?i)opaque=", "");
                mOpaque = fdNameValue[1].replaceAll("\"", "");
            } else if ("algorithm".equalsIgnoreCase(fdNameValue[0])) {
                mAlgorithm = fdNameValue[1].replaceAll("\"", "");
            } else if ("stale".equalsIgnoreCase(fdNameValue[0])) {
                // Stale will not be received in case of gba.
                // Need to be removed after having discussion on it
                mStale = fdNameValue[1];
            }
        }

        WwwAuthHeader wwwAuthHead = new WwwAuthHeader();

        wwwAuthHead.setRealm(mRealm);
        wwwAuthHead.setNonce(mNonce);
        wwwAuthHead.setOpaque(mOpaque);
        if (mQop.equalsIgnoreCase("auth") || mQop.equalsIgnoreCase("auth-int")
                || mQop.equalsIgnoreCase("auth,auth-int")) {
            wwwAuthHead.setQop(mQop);
        } else {
            GbaLog.e(TAG, "parse unsupported QOP (" + mQop + ") .... from operator");
        }
        wwwAuthHead.setStale(mStale.equalsIgnoreCase("true"));

        // algorithm we have separate class and as a string we should not set.
        // so make proper enum from parsed algorithm and set to aInfo object
        // this dependency NEED to REMOVE in further refactoring

        if (mAlgorithm.equalsIgnoreCase("MD5")) {
            wwwAuthHead.setAlgorithm(AlgoMd5.MD5);
        } else if (mAlgorithm.equalsIgnoreCase("MD5Sess")) {
            wwwAuthHead.setAlgorithm(AlgoMd5.MD5Sess);
        } else if (mAlgorithm.equalsIgnoreCase("AKAv1-MD5")) {
            wwwAuthHead.setAlgorithm(AlgoMd5.AKAv1_MD5);
        } else {
            GbaLog.e(TAG, "parse unsupported algorithm (" + mAlgorithm
                    + ") .... from operator");

            wwwAuthHead.setAlgorithm(AlgoMd5.AKAv1_MD5);  // default algo akav1-md5
        }

        GbaLog.e(TAG, " WWW-Authenticate :  header parsed successfully!!!");

        return wwwAuthHead;
    }
}
