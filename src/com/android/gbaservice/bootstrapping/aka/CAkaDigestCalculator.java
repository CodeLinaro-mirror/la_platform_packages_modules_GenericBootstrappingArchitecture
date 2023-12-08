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
 * AkaDigestCalculationContext
 * Once calculation is done, the response is then used for final GBA authentication
 */
public class CAkaDigestCalculator implements IAkaDigestCalculator {
    private static final String TAG = LogTag.getTag(CAkaDigestCalculator.class);
    protected static final String SEPARATOR = ":";
    protected static final String QUOTE = "\"";

    public CAkaDigestCalculator() {
        super();
    }

    /**
     * Calculates requestDigest based on the response from HTTP request
     * @param requestContext AkaDigestCalculationContext
     * @return response, calculates using HTTP response data and HA1 String
     * @throws NoSuchAlgorithmException thrown if algorithm isn't present
     */
    public String calculateRequestDigest(AkaDigestCalculationContext requestContext)
            throws NoSuchAlgorithmException {
        GbaLog.d(TAG, "context = " + requestContext);

        final Qop qop = requestContext.getQop();
        final Algorithm algorithm = requestContext.getAlgorithm();
        final Username username = requestContext.getUsername();
        final String realm = requestContext.getRealm();
        final String passw = requestContext.getPassw();
        final Nonce nonce = requestContext.getNonce();
        final CNonce cnonce = requestContext.getCnonce();
        final HttpMethod method = requestContext.getMethod();
        final String digestUriValue = requestContext.getDigestUriValue();
        final String entityBody = requestContext.getEntityBody();
        final Nc nc = requestContext.getNc();


        GbaLog.d(TAG, "calculateRequestDigest()#----------------------------------------------");
        GbaLog.d(TAG, "calculateRequestDigest()#   qop=" + qop.getName());
        GbaLog.d(TAG, "calculateRequestDigest()#   algorithm="
                + algorithm.getAlgorithmFromResponse());
        GbaLog.d(TAG, "calculateRequestDigest()#   username=" + username.getValue());
        GbaLog.d(TAG, "calculateRequestDigest()#   realm=" + realm);
        GbaLog.d(TAG, "calculateRequestDigest()#   passw=" + passw);
        GbaLog.d(TAG, "calculateRequestDigest()#   nonce=" + nonce.getValueStr());
        GbaLog.d(TAG, "calculateRequestDigest()#   cnonce=" + cnonce.getValue());
        GbaLog.d(TAG, "calculateRequestDigest()#   method=" + method.getName());
        GbaLog.d(TAG, "calculateRequestDigest()#   digestUriValue=" + digestUriValue);
        GbaLog.d(TAG, "calculateRequestDigest()#   entityBody=" + entityBody);
        GbaLog.d(TAG, "calculateRequestDigest()#   nonceCount=" + nc.getValue());
        GbaLog.d(TAG, "calculateRequestDigest()#------------------------------------------------");

        String res = null;

        if (qop.isAuth() || qop.isAuthInt()) {
            final String secret = calculateHA1(algorithm, username, realm, passw, nonce, cnonce);

            final String data = remQuotes(nonce.getValueStr()) + SEPARATOR + nc.getValue()
                    + SEPARATOR + remQuotes(cnonce.getValue()) + SEPARATOR
                    + remQuotes(qop.getName()) + SEPARATOR
                    + calculateHA2(qop, method, digestUriValue, entityBody);

            res = calculateKd(secret, data);

            GbaLog.i(TAG, "request-digest = KD ( H(A1), remQuotes(nonce-value) \":\" nc-"
                    + "value \":\" remQuotes(cnonce-value) \":\" remQuotes(qop-value)"
                    + " \":\" H(A2) )");

        } else if (qop.isUnspecified()) {

            final String secret = calculateHA1(algorithm, username, realm, passw, nonce, cnonce);

            final String data = remQuotes(nonce.getValueStr()) + SEPARATOR
                    + calculateHA2(qop, method, digestUriValue, entityBody);

            res = calculateKd(secret, data);

            GbaLog.i(TAG, "request-digest = KD ( H(A1), remQuotes(nonce-value) \":\" H(A2) )");

        } else {
            GbaLog.e(TAG, "Unsupported qop value, qop=" + qop);
        }

        return res;
    }

    /**
     * Calculates HA1 string, which is used to calculate RequestDigest
     * @return A1 response calculated with the help of parameters passed
     * @throws NoSuchAlgorithmException thrown if algorithm isn't present
     */
    public String calculateHA1(Algorithm algorithm, Username username, String realm,
            String passw, Nonce nonce, CNonce cnonce) throws NoSuchAlgorithmException {
        GbaLog.d(TAG, "calculateHA1()   algorithm = " + algorithm.getName() + " username = "
                + username.getValue() + " realm = " + realm + " passw = " + passw + " nonce = "
                + nonce.getValueStr() + " cnonce = " + cnonce.getValue());

        String a1Res = null;

        if (algorithm.isUnspecified() || algorithm.isMd5()) {
            final String firstPart = remQuotes(username.getValue())
                    + SEPARATOR + remQuotes(realm) + SEPARATOR;
            final String firstPartHex = FastHex.toStrLo(firstPart.getBytes());
            final String hexRes = firstPartHex + passw;

            final byte[] bytes = FastHex.toBytes(hexRes);

            a1Res = calculateH(bytes);

            GbaLog.i(TAG, "A1 = unq(username-value) \":\" unq(realm-value) \":\" passwd");

        } else if (algorithm.isMd5Sess()) {
            a1Res = calculateH(remQuotes(username.getValue()) + SEPARATOR
                    + remQuotes(realm) + SEPARATOR + passw)
                    + SEPARATOR + remQuotes(nonce.getValueStr()) + SEPARATOR
                    + remQuotes(cnonce.getValue());

            a1Res = calculateH(a1Res);

            GbaLog.i(TAG, "A1 = H( unq(username-value) \":\" unq(realm-value)"
                    + " \":\" passwd ) \":\" unq(nonce-value) \":\" unq(cnonce-value)");

        } else {
            GbaLog.d(TAG, "Error unsupported algorithm value, algorithm=" + algorithm);
        }

        return a1Res;
    }

    /**
     * Removes surrounding quotes
     *
     * @param src original string
     * @return string without quotes
     */
    String remQuotes(final String src) {
        String unqRes = src;
        if (src.startsWith(QUOTE) && src.endsWith(QUOTE)) {
            unqRes = src.substring(1, src.length() - 1);
        }
        return unqRes;
    }

    /**
     *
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

        IMd5Calculator md5Calculator = getMd5Calc();

        final Md5Result md5Result = md5Calculator.calculate(dataStr);

        final String hexRes = md5Result.getHexRepresentation();
        return hexRes;
    }

    private IMd5Calculator getMd5Calc() throws NoSuchAlgorithmException {
        return new DefaultMd5Calculator();
    }

    /**
     *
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

        IMd5Calculator md5Calculator = getMd5Calc();

        final Md5Result md5Result = md5Calculator.calculate(data);

        final String hexRes = md5Result.getHexRepresentation();
        return hexRes;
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
     * @return HA2 response result
     * @throws NoSuchAlgorithmException thrown if algorithm isn't present
     */
    public String calculateA2(final Qop qop, final HttpMethod method, final String digestUriValue,
            final String entityBody) throws NoSuchAlgorithmException {
        GbaLog.d(TAG, "calculateA2()   qop = " + qop.getName() + " method = " + method.getName()
                + " digestUriValue = " + digestUriValue + " entityBody = " + entityBody);

        String a2Res = null;

        if (qop.isUnspecified() || qop.isAuth()) {
            a2Res = method.getName() + SEPARATOR + digestUriValue;

            GbaLog.d(TAG, "A2 = Method \":\" digest-uri-value");

        } else if (qop.isAuthInt()) {
            a2Res = method.getName() + SEPARATOR + digestUriValue + SEPARATOR
                    + calculateH(entityBody);

            GbaLog.d(TAG, "A2 = Method \":\" digest-uri-value \":\" H(entity-body)");

        } else {
            GbaLog.e(TAG, "Unsupported qop value, qop = " + qop);
        }

        return a2Res;
    }
}
