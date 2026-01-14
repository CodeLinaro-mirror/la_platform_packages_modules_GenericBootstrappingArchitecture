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

import com.android.gbaservice.bootstrapping.wrappers.CNonce;
import com.android.gbaservice.bootstrapping.wrappers.Nc;
import com.android.gbaservice.bootstrapping.wrappers.Nonce;
import com.android.gbaservice.util.FastHex;
import com.android.gbaservice.util.GbaLog;
import com.android.gbaservice.util.LogTag;

import java.security.NoSuchAlgorithmException;
import java.util.Arrays;

/**
 * This class performs the AKA Digest calculation with the help of AKA parameters stored in
 * AkaDigestInfo Once calculation is done, the response is then used for final GBA authentication
 */
public class AkaDigestCalculatorImpl implements IAkaDigestCalculator {
    private static final String TAG = LogTag.getTag(AkaDigestCalculatorImpl.class);
    protected static final String SEPARATOR = ":";
    protected static final String QUOTE = "\"";

    public AkaDigestCalculatorImpl() {
        super();
    }

    /**
     * Calculates requestDigest based on the response from HTTP request
     *
     * @param akaDigestInfo AKA digest information
     * @return response, calculates using HTTP response data and HA1 String
     * @throws NoSuchAlgorithmException thrown if algorithm isn't present
     */
    public String calculate(AkaDigestInfo akaDigestInfo) throws NoSuchAlgorithmException {
        GbaLog.d(TAG, "akaDigestInfo : " + akaDigestInfo);

        final Qop qop = akaDigestInfo.getQop();

        final Algorithm algorithm = akaDigestInfo.getAlgorithm();
        final Username username = akaDigestInfo.getUsername();
        final String realm = akaDigestInfo.getRealm();
        final String password = akaDigestInfo.getPassword();
        final Nonce nonce = akaDigestInfo.getNonce();
        final CNonce cnonce = akaDigestInfo.getCNonce();
        final HttpMethod method = akaDigestInfo.getMethod();
        final String digestUri = akaDigestInfo.getDigestUri();
        final String entityBody = akaDigestInfo.getEntityBody();
        final Nc nc = akaDigestInfo.getNc();

        final String ha1 = calculateHA1(algorithm, username, realm, password, nonce, cnonce);

        final String data =
                (qop.isAuth() || qop.isAuthInt())
                        ? trimQuotes(nonce.getValueStr()) + SEPARATOR + nc.getValue() + SEPARATOR
                                + trimQuotes(cnonce.getValue()) + SEPARATOR
                                + trimQuotes(qop.getName()) + SEPARATOR
                                + calculateHA2(qop, method, digestUri, entityBody)
                        : trimQuotes(nonce.getValueStr()) + SEPARATOR
                                + calculateHA2(qop, method, digestUri, entityBody);

        return calculateKd(ha1, data);
    }

    /**
     * Calculates HA1 string, which is used to calculate RequestDigest
     *
     * @return A1 response calculated with the help of parameters passed
     * @throws NoSuchAlgorithmException thrown if algorithm isn't present
     */
    public String calculateHA1(Algorithm algorithm, Username username, String realm,
            String password, Nonce nonce, CNonce cnonce) throws NoSuchAlgorithmException {
        GbaLog.d(TAG, "calculateHA1()   algorithm = " + algorithm.getName() + " username = "
                + username.getValue() + " realm = " + realm + " password = " + password + " nonce = "
                + nonce.getValueStr() + " cnonce = " + cnonce.getValue());

        if (algorithm.isMd5Sess()) {
            return calculateH(calculateH(trimQuotes(username.getValue()) + SEPARATOR
                    + trimQuotes(realm) + SEPARATOR + password) + SEPARATOR
                    + trimQuotes(nonce.getValueStr()) + SEPARATOR
                    + trimQuotes(cnonce.getValue()));
        }

        final String firstPart =
                trimQuotes(username.getValue()) + SEPARATOR + trimQuotes(realm) + SEPARATOR;
        final String firstPartHex = FastHex.toStrLo(firstPart.getBytes());
        final String hexRes = firstPartHex + password;

        return calculateH(FastHex.toBytes(hexRes));
    }

    /**
     * Removes surrounding quotes
     *
     * @param src original string
     * @return string without quotes
     */
    String trimQuotes(final String src) {
        if (src.startsWith(QUOTE) && src.endsWith(QUOTE)) {
            return src.substring(1, src.length() - 1);
        }
        return src;
    }

    /**
     * @param hInputString string as input
     * @return MD5 Result of the hInputString
     * @throws NoSuchAlgorithmException thrown if algorithm isn't present
     */
    public String calculateH(final String hInputString) throws NoSuchAlgorithmException {
        final String hResultString = calculateMd5Hex(hInputString);
        GbaLog.d(TAG, "calculateH()   hInputString=" + hInputString + "   hResultString="
                + hResultString);

        return hResultString;
    }

    private String calculateMd5Hex(final String dataStr) throws NoSuchAlgorithmException {

        IAkaMd5Calculator md5Calculator = getMd5Calc();

        final AkaMd5Result akaMd5Result = md5Calculator.calculate(dataStr);

        return akaMd5Result.getHexRepresentation();
    }

    private IAkaMd5Calculator getMd5Calc() throws NoSuchAlgorithmException {
        return new AkaMd5CalculatorImpl();
    }

    /**
     * @param hInputData byte array as input
     * @return MD5 Result of the hInputString
     * @throws NoSuchAlgorithmException thrown if algorithm isn't present
     */
    public String calculateH(final byte[] hInputData) throws NoSuchAlgorithmException {
        final String hResultString = calculateMd5Hex(hInputData);

        GbaLog.d(TAG, "calculateH()   hInputData=" + Arrays.toString(hInputData)
                + "   hResultString=" + hResultString);

        return hResultString;
    }

    private String calculateMd5Hex(final byte[] data) throws NoSuchAlgorithmException {

        IAkaMd5Calculator md5Calculator = getMd5Calc();

        final AkaMd5Result akaMd5Result = md5Calculator.calculate(data);

        return akaMd5Result.getHexRepresentation();
    }

    private String calculateKd(final String secret, final String data)
            throws NoSuchAlgorithmException {
        final String concatenatedData = secret + SEPARATOR + data;

        final String kdResult = calculateH(concatenatedData);

        GbaLog.d(TAG, "calculateKd() secret = " + secret + "   data = " + data
                + "   concatenatedData = " + concatenatedData + "   kdResult = " + kdResult);

        return kdResult;
    }

    /**
     * Calculates HA2 based on the inputs provided
     *
     * @return HA2 Result String
     * @throws NoSuchAlgorithmException thrown if algorithm isn't present
     */
    public String calculateHA2(final Qop qop, final HttpMethod method, final String digestUriValue,
            final String entityBody) throws NoSuchAlgorithmException {
        final String a2 = calculateA2(qop, method, digestUriValue, entityBody);
        final String ha2Result = calculateH(a2);

        GbaLog.d(TAG, "calculateHA2()   ha2Result = " + ha2Result);

        return ha2Result;
    }

    /**
     * Calculates A2 based on the inputs provided
     *
     * @return HA2 response result
     * @throws NoSuchAlgorithmException thrown if algorithm isn't present
     */
    public String calculateA2(final Qop qop, final HttpMethod method, final String digestUri,
                final String entityBody) throws NoSuchAlgorithmException {
        GbaLog.d(TAG, "calculateA2()   qop = " + qop.getName() + " method = " + method.getName()
                + " digestUri = " + digestUri + " entityBody = " + entityBody);

        return qop.isAuthInt()
                ? method.getName() + SEPARATOR + digestUri + SEPARATOR + calculateH(entityBody)
                : method.getName() + SEPARATOR + digestUri;
    }
}
